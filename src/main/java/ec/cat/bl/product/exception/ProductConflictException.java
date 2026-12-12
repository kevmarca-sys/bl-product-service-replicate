package ec.cat.bl.product.exception;

/** El id ya existe con datos distintos (sección 3.5): 409. */
public class ProductConflictException extends RuntimeException {

    public ProductConflictException(String id) {
        super("Ya existe un producto con id " + id + " y datos distintos");
    }
}
