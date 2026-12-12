package ec.cat.bl.product.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String id) {
        super("No existe el producto con id " + id);
    }
}
