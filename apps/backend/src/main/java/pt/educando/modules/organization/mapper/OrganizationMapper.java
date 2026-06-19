package pt.educando.modules.organization.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pt.educando.modules.organization.dto.CreateOrganizationRequest;
import pt.educando.modules.organization.dto.OrganizationResponse;
import pt.educando.modules.organization.model.Organization;

/**
 * MapStruct mapper para conversão entre Organization entity e DTOs.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrganizationMapper {

    /**
     * Converte request DTO → entidade.
     * slug e schemaName são definidos pelo service.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "schemaName", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Organization toEntity(CreateOrganizationRequest request);

    /**
     * Converte entidade → response DTO.
     * schemaName nunca é exposto.
     */
    @Mapping(target = "status", expression = "java(organization.getStatus().name())")
    OrganizationResponse toResponse(Organization organization);
}
