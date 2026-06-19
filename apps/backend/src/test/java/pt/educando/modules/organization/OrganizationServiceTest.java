package pt.educando.modules.organization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import pt.educando.core.exception.BusinessException;
import pt.educando.core.exception.ResourceNotFoundException;
import pt.educando.modules.organization.dto.CreateOrganizationRequest;
import pt.educando.modules.organization.dto.OrganizationResponse;
import pt.educando.modules.organization.mapper.OrganizationMapper;
import pt.educando.modules.organization.model.Organization;
import pt.educando.modules.organization.repository.OrganizationRepository;
import pt.educando.modules.organization.service.OrganizationService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para OrganizationService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrganizationService")
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMapper organizationMapper;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private OrganizationService organizationService;

    private CreateOrganizationRequest validRequest;
    private Organization savedOrganization;
    private OrganizationResponse organizationResponse;

    @BeforeEach
    void setUp() {
        validRequest = CreateOrganizationRequest.builder()
            .name("Escola Básica ABC")
            .type("SCHOOL")
            .email("admin@escola-abc.pt")
            .country("PT")
            .timezone("Europe/Lisbon")
            .locale("pt")
            .build();

        savedOrganization = Organization.builder()
            .id(UUID.randomUUID())
            .slug("escola-basica-abc")
            .name("Escola Básica ABC")
            .type("SCHOOL")
            .email("admin@escola-abc.pt")
            .schemaName("tenant_escola_basica_abc")
            .status(Organization.OrganizationStatus.TRIAL)
            .build();

        organizationResponse = OrganizationResponse.builder()
            .id(savedOrganization.getId())
            .slug("escola-basica-abc")
            .name("Escola Básica ABC")
            .status("TRIAL")
            .build();
    }

    @Test
    @DisplayName("Deve criar organização com slug gerado a partir do nome")
    void shouldCreateOrganizationWithGeneratedSlug() {
        when(organizationRepository.existsBySlug(anyString())).thenReturn(false);
        when(organizationRepository.existsByEmail(anyString())).thenReturn(false);
        when(organizationMapper.toEntity(any())).thenReturn(savedOrganization);
        when(organizationRepository.save(any())).thenReturn(savedOrganization);
        when(organizationMapper.toResponse(any())).thenReturn(organizationResponse);

        OrganizationResponse result = organizationService.create(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.getSlug()).isEqualTo("escola-basica-abc");
        verify(organizationRepository).save(any(Organization.class));
        verify(jdbcTemplate).execute(contains("create_tenant_schema"));
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando email já existe")
    void shouldThrowWhenEmailAlreadyExists() {
        when(organizationRepository.existsByEmail("admin@escola-abc.pt")).thenReturn(true);

        assertThatThrownBy(() -> organizationService.create(validRequest))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("email");
    }

    @Test
    @DisplayName("Deve gerar slug único adicionando sufixo quando já existe")
    void shouldGenerateUniqueSlugWithSuffix() {
        when(organizationRepository.existsBySlug("escola-basica-abc")).thenReturn(true);
        when(organizationRepository.existsBySlug("escola-basica-abc-2")).thenReturn(false);
        when(organizationRepository.existsByEmail(anyString())).thenReturn(false);
        when(organizationMapper.toEntity(any())).thenReturn(savedOrganization);
        when(organizationRepository.save(any())).thenReturn(savedOrganization);
        when(organizationMapper.toResponse(any())).thenReturn(organizationResponse);

        organizationService.create(validRequest);

        // Verifica que o slug com sufixo foi testado
        verify(organizationRepository).existsBySlug("escola-basica-abc-2");
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando organização não existe")
    void shouldThrowWhenOrganizationNotFound() {
        UUID id = UUID.randomUUID();
        when(organizationRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> organizationService.findById(id))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Deve listar organizações com paginação")
    void shouldListOrganizationsWithPagination() {
        Page<Organization> page = new PageImpl<>(List.of(savedOrganization));
        when(organizationRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(organizationMapper.toResponse(any())).thenReturn(organizationResponse);

        Page<OrganizationResponse> result = organizationService.findAll(null, PageRequest.of(0, 20));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSlug()).isEqualTo("escola-basica-abc");
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando falha o provisionamento do schema")
    void shouldThrowWhenSchemaProvisioningFails() {
        when(organizationRepository.existsBySlug(anyString())).thenReturn(false);
        when(organizationRepository.existsByEmail(anyString())).thenReturn(false);
        when(organizationMapper.toEntity(any())).thenReturn(savedOrganization);
        when(organizationRepository.save(any())).thenReturn(savedOrganization);
        when(jdbcTemplate.execute(anyString())).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> organizationService.create(validRequest))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("schema");
    }
}
