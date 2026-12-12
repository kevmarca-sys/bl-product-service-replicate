package ec.cat.bl.product.exception;

/** Error de validación que no cubren las anotaciones (por ejemplo, el id): 400. */
public class InvalidProductException extends RuntimeException {

    public InvalidProductException(String message) {
        super(message);
    }
}
