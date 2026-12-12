package ec.cat.bl.product.service.impl;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import ec.cat.bl.product.exception.InvalidProductException;
import ec.cat.bl.product.exception.ProductConflictException;
import ec.cat.bl.product.exception.ProductNotFoundException;
import ec.cat.bl.product.repository.ProductEntityRepository;
import ec.cat.bl.product.service.ProductService;
import ec.cat.bl.product.service.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductEntityRepository productEntityRepository;

    /**
     * Crear con el id que manda el BFF (sección 3.5). Un reintento puede llegar
     * después de que el primer intento sí se guardó, por eso:
     * - el id no existe              -> se crea         -> 201
     * - existe con los mismos datos  -> no se duplica   -> 200
     * - existe con datos distintos   -> conflicto       -> 409
     */
    @Override
    @Transactional
    public CreateResult create(Product product) {
        String id = requireValidId(product.getId());
        product.setPrecio(twoDecimals(product.getPrecio()));
        Optional<ProductEntity> existing = productEntityRepository.findById(id);

        if (existing.isEmpty()) {
            productEntityRepository.save(ProductMapper.INSTANCE.toEntity(product));
            log.info("POST id={} creado (201)", id);
            return CreateResult.CREATED;
        }
        if (sameData(existing.get(), product)) {
            log.info("POST id={} ya existía con los mismos datos: no se duplica (200)", id);
            return CreateResult.ALREADY_EXISTS_SAME;
        }
        log.info("POST id={} ya existía con datos distintos (409)", id);
        throw new ProductConflictException(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productEntityRepository.findAll().stream()
                .map(ProductMapper.INSTANCE::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(String id) {
        return productEntityRepository.findById(id)
                .map(ProductMapper.INSTANCE::toDomain)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    @Transactional
    public Product update(String id, Product product) {
        if (product.getId() != null && !product.getId().isBlank() && !product.getId().equals(id)) {
            throw new InvalidProductException("id: no coincide con el id de la ruta");
        }
        ProductEntity entity = productEntityRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setPrecio(twoDecimals(product.getPrecio()));
        ProductMapper.INSTANCE.updateEntity(product, entity);
        ProductEntity saved = productEntityRepository.save(entity);
        log.info("PUT id={} actualizado (200)", id);
        return ProductMapper.INSTANCE.toDomain(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!productEntityRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productEntityRepository.deleteById(id);
        log.info("DELETE id={} eliminado (204)", id);
    }

    private static String requireValidId(String id) {
        if (id == null || id.isBlank()) {
            throw new InvalidProductException("id: es obligatorio (lo genera el BFF)");
        }
        try {
            UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException("id: debe ser un UUID válido");
        }
        return id;
    }

    /** El precio siempre se guarda con 2 decimales. */
    private static BigDecimal twoDecimals(BigDecimal precio) {
        return precio.setScale(2, RoundingMode.HALF_UP);
    }

    private static boolean sameData(ProductEntity entity, Product product) {
        return Objects.equals(entity.getNombre(), product.getNombre())
                && Objects.equals(emptyToNull(entity.getDescripcion()), emptyToNull(product.getDescripcion()))
                && entity.getPrecio().compareTo(product.getPrecio()) == 0
                && Objects.equals(entity.getStock(), product.getStock());
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }
}
