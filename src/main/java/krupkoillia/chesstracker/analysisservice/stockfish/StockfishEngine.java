package krupkoillia.chesstracker.analysisservice.stockfish;

import jakarta.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import krupkoillia.chesstracker.analysisservice.exception.StockfishEngineStartFailedException;
import krupkoillia.chesstracker.analysisservice.exception.StockfishReadingException;
import krupkoillia.chesstracker.analysisservice.exception.StockfishWritingException;
import krupkoillia.chesstracker.analysisservice.properties.StockfishProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StockfishEngine {

    private final Process process;

    private final BufferedWriter writer;

    private final BufferedReader reader;

    public StockfishEngine(StockfishProperties properties) {
        try {
            this.process = new ProcessBuilder(properties.path()).start();

            this.writer = createWriter();
            this.reader = createReader();

        } catch (IOException e) {
            log.error("Stockfish engine failed to start", e);

            throw new StockfishEngineStartFailedException(
                    "Stockfish engine failed to start, path=" + properties.path(), e
            );
        }
    }

    public synchronized String execute(String command, String readUntil) {
        try {
            this.writer.write(command);
            this.writer.newLine();
            this.writer.flush();
        } catch (IOException e) {
            log.warn("Error while writing command, command={}", command, e);

            throw new StockfishWritingException(
                    "Error while writing command, command: " + command);
        }

        StringBuilder stringBuilder = new StringBuilder();

        String line;

        try {
            while ((line = this.reader.readLine()) != null) {
                stringBuilder.append(line).append("\n");

                if (line.contains(readUntil)) {
                    return stringBuilder.toString();
                }
            }
        } catch (IOException e) {
            log.error("Failed to read all lines until '{}'. Read lines: '{}'",
                    readUntil,
                    stringBuilder,
                    e
            );

            throw new StockfishReadingException(
                    "Failed to read all lines until '" + readUntil + "'"
            );
        }

        throw new StockfishReadingException(
                "Stockfish process terminated unexpectedly"
        );

    }

    public synchronized boolean isRunning() {
        if (!this.process.isAlive()) {
            try {
                log.error(
                        "Stockfish process is not alive, process error logs: {}",
                        new String(
                                this.process.getErrorStream().readAllBytes(),
                                StandardCharsets.UTF_8
                        )
                );
            } catch (IOException e) {
                throw new StockfishReadingException(
                        "Failed to read stockfish process error stream"
                );
            }

            return false;
        }

        String uciOk = this.execute("uci", "uciok");

        if (!uciOk.contains("uciok")) {
            log.warn("Stockfish didn't return 'uciok', response: {}", uciOk);
            return false;
        }

        String readyOk = this.execute("isready", "readyok");

        if (!readyOk.contains("readyok")) {
            log.error("Stockfish didn't return 'readyok', response: {}", readyOk);
            return false;
        }

        return true;
    }

    public synchronized void close() {
        if (!this.process.isAlive()) {
            return;
        }

        try {
            this.writer.write("quit");
            this.writer.newLine();
            this.writer.flush();

            if (this.process.waitFor(1, TimeUnit.SECONDS)) {
                log.info("Stockfish process was killed gracefully");
            } else {
                this.forceClose();
            }
        } catch (IOException e) {
            this.forceClose();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.forceClose();
        }
    }

    public void forceClose() {
        if (!this.process.isAlive()) {
            return;
        }

        this.process.destroyForcibly();

        try {
            this.process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Stockfish process was killed forcibly");
    }

    private BufferedWriter createWriter() {
        return new BufferedWriter(
                new OutputStreamWriter(
                        this.process.getOutputStream(),
                        StandardCharsets.UTF_8
                )
        );
    }

    private BufferedReader createReader() {
        return new BufferedReader(
                new InputStreamReader(
                        this.process.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );
    }

    @PreDestroy
    private void preDestroy() {
        this.close();

        try {
            this.writer.close();
        } catch (IOException e) {
            log.warn("Failed to close buffered writer", e);
        }

        try {
            this.reader.close();
        } catch (IOException e) {
            log.warn("Failed to close buffered reader", e);
        }
    }

}
