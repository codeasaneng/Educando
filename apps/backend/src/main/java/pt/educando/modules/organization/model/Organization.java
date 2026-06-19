package pt.educando.modules.organization.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entidade que representa uma organização (tenant) na plataforma.
 *
 * <p>Cada organização tem o seu próprio schema PostgreSQL ({@code schema_name})
 * onde todos os dados são armazenados de forma isolada.</p>
 */
@Entity
@Table(name = "organizations", schema = "public")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 100)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false)
    private String email;

    private String phone;

    @Column(length = 2)
    private String country;

    @Column(length = 50)
    private String timezone;

    @Column(length = 10)
    private String locale;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> address;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> branding;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> settings;

    @Column(name = "schema_name", unique = true, nullable = false, length = 100)
    private String schemaName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrganizationStatus status = OrganizationStatus.TRIAL;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum OrganizationStatus {
        TRIAL, ACTIVE, SUSPENDED, CANCELLED
    }

    /**
     * Tipos de entidade suportados pela plataforma.
     */
    public enum OrganizationType {
        SCHOOL,           // Escola
        KINDERGARTEN,     // Creche / Jardim de Infância
        COLLEGE,          // Colégio
        STUDY_CENTER,     // Centro de Estudo / ATL
        ACADEMY,          // Academia
        MUSIC_SCHOOL,     // Escola de Música
        DANCE_SCHOOL,     // Escola de Dança
        SWIM_SCHOOL,      // Escola de Natação
        SPORTS_CLUB,      // Clube Desportivo
        TRAINING_CENTER,  // Centro de Formação
        OTHER
    }
}
