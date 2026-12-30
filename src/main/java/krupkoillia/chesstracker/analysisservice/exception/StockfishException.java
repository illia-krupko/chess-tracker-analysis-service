package krupkoillia.chesstracker.analysisservice.exception;

public class StockfishException extends RuntimeException {

    public StockfishException(String message) {
        super(message);
    }

    public StockfishException(String message, Throwable e) {
        super(message, e);
    }
}
