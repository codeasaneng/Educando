package pt.educando.modules.organization.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import pt.educando.core.exception.BusinessException;
import pt.educando.core.exception.ResourceNotFoundException;
import pt.educando.modules.organization.dto.CreateOrganizationRequest;
import pt.educando.modules.organization.dto.OrganizationResponse;
import pt.educando.modules.organization.mapper.OrganizationMapper;
import pt.educando.modules.organization.model.Organization;
import pt.educando.modules.organization.repository.OrganizationRepository;

import java.text.Normalizer;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Serviço de gestão de organizações.
 *
 * <p>Responsável por criar, actualizar e gerir organizações (tenants).
 * Ao criar uma organização, provisiona automaticamente o schema PostgreSQL
 * chamando a função {@code create_tenant_schema}.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria uma nova organização e provisiona o seu schema de base de dados.
     *
     * @param request dados da nova organização
     * @return DTO da organização criada
     * @throws BusinessException se o slug ou email já existirem
     */
    @Transactional
    public OrganizationResponse create(CreateOrganizationRequest request) {
        // Gerar slug único a partir do nome
        String slug = generateSlug(request.getName());
        slug = ensureUniqueSlug(slug);

        // Verificar email único
        if (organizationRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(
                "Já existe uma organização com o email: " + request.getEmail(),
                "DUPLICATE_EMAIL"
            );
        }

        // Nome do schema PostgreSQL
        String schemaName = "tenant_" + slug.replace("-", "_");

        // Criar a entidade
        Organization organization = organizationMapper.toEntity(request);
        organization.setSlug(slug);
        organization.setSchemaName(schemaName);
        organization.setStatus(Organization.OrganizationStatus.TRIAL);

        Organization saved = organizationRepository.save(organization);

        // Provisionar o schema PostgreSQL para o novo tenant
        provisionTenantSchema(schemaName);

        log.info("Organização criada: {} (schema: {})", saved.getSlug(), schemaName);
        return organizationMapper.toResponse(saved);
    }

    /**
     * Busca uma organização pelo ID.
     */
    public OrganizationResponse findById(UUID id) {
        return organizationRepository.findById(id)
            .map(organizationMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
    }

    /**
     * Busca uma organização pelo slug.
     */
    public OrganizationResponse findBySlug(String slug) {
        return organizationRepository.findBySlug(slug)
            .map(organizationMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Organização com slug '" + slug + "' não encontrada."));
    }

    /**
     * Lista organizações com paginação e pesquisa opcional.
     */
    public Page<OrganizationResponse> findAll(String search, Pageable pageable) {
        Page<Organization> page = (search != null && !search.isBlank())
            ? organizationRepository.search(search.trim(), pageable)
            : organizationRepository.findAll(pageable);

        return page.map(organizationMapper::toResponse);
    }

    // ============================================
    // Métodos privados
    // ============================================

    /**
     * Gera um slug URL-safe a partir de um nome.
     * Ex: "Escola Básica ABC" → "escola-basica-abc"
     */
    private String generateSlug(String name) {
        // Normalizar unicode (remover acentos)
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String slug = pattern.matcher(normalized).replaceAll("");

        return slug.toLowerCase()
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-")
            .replaceAll("^-|-$", "");
    }

    /**
     * Garante que o slug é único, adicionando sufixo numérico se necessário.
     * Ex: "escola-abc" → "escola-abc-2" → "escola-abc-3"
     */
    private String ensureUniqueSlug(String baseSlug) {
        String slug = baseSlug;
        int suffix = 2;

        while (organizationRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + suffix++;
        }

        return slug;
    }

    /**
     * Chama a função PostgreSQL que cria o schema do tenant.
     */
    private void provisionTenantSchema(String schemaName) {
        try {
            jdbcTemplate.execute("SELECT create_tenant_schema('" + schemaName + "')");
            log.info("Schema {} provisionado com sucesso.", schemaName);
        } catch (Exception e) {
            log.error("Erro ao provisionar schema {}: {}", schemaName, e.getMessage(), e);
            throw new BusinessException(
                "Erro ao criar o espaço de dados da organização. Contacta o suporte.",
                "SCHEMA_PROVISION_FAILED"
            );
        }
    }
}
