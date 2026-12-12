package ec.cat.bl.product.repository;

import ec.cat.bl.product.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductEntityRepository extends JpaRepository<ProductEntity, String> {
}
