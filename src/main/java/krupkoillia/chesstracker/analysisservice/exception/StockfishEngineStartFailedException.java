package krupkoillia.chesstracker.analysisservice.exception;

public class StockfishEngineStartFailedException extends StockfishException {

    public StockfishEngineStartFailedException(String message) {
        super(message);
    }

    public StockfishEngineStartFailedException(String message, Throwable e) {
        super(message, e);
    }
}
