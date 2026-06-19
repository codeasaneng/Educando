package pt.educando.core.tenant;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Resolve o schema PostgreSQL a usar para o tenant corrente.
 *
 * <p>Hibernate usa este resolver para fazer SET search_path = tenant_{slug}
 * antes de cada query JPA, garantindo isolamento total por tenant.</p>
 *
 * <p>Schema convention: {@code tenant_{slug}} ex: {@code tenant_escola_abc}</p>
 */
@Slf4j
@Component
public class TenantSchemaResolver implements CurrentTenantIdentifierResolver<String> {

    private static final String DEFAULT_SCHEMA = "public";
    private static final String TENANT_SCHEMA_PREFIX = "tenant_";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantSlug = TenantContext.getCurrentTenant();

        if (tenantSlug == null || tenantSlug.isBlank()) {
            return DEFAULT_SCHEMA;
        }

        // Normalizar: remover hífens e converter para underscore
        // "escola-abc" → "tenant_escola_abc"
        String schemaName = TENANT_SCHEMA_PREFIX + tenantSlug.replace("-", "_");
        log.trace("Schema resolvido: {}", schemaName);
        return schemaName;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
