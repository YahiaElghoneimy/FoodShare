/** Thrown when a recipient asks for more food than is available. */
public class OutOfStockException extends Exception {
    public OutOfStockException(String message) {
        super(message);
    }
}
