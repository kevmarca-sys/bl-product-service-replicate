package ec.cat.bl.product.service;

import ec.cat.bl.product.domain.Product;

import java.util.List;

public interface ProductService {

    /** Resultado de crear un producto con el id que manda el BFF (sección 3.5). */
    enum CreateResult {
        /** El id no existía: se creó (201). */
        CREATED,
        /** El id ya existía con los mismos datos: no se duplica (200). */
        ALREADY_EXISTS_SAME
    }

    CreateResult create(Product product);

    List<Product> findAll();

    Product findById(String id);

    Product update(String id, Product product);

    void delete(String id);
}
