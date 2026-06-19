package pt.educando.modules.organization.dto;

import lombok.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * DTO de resposta para organização.
 * Expõe apenas os campos seguros (nunca expõe schema_name ou dados internos).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {

    private UUID id;
    private String slug;
    private String name;
    private String type;
    private String email;
    private String phone;
    private String country;
    private String timezone;
    private String locale;
    private Map<String, Object> address;
    private Map<String, Object> branding;
    private Map<String, Object> settings;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}
