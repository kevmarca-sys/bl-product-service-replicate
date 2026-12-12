package ec.cat.bl.product.service.mapper;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/** Convierte entre el dominio (lo que viaja por la API) y la entidad (lo que se guarda en H2). */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    ProductEntity toEntity(Product product);

    Product toDomain(ProductEntity productEntity);

    /** Copia los datos del producto sobre una entidad existente (PUT). El id nunca cambia. */
    @Mapping(target = "id", ignore = true)
    void updateEntity(Product product, @MappingTarget ProductEntity productEntity);
}
