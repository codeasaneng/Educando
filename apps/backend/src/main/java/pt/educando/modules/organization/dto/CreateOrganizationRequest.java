package pt.educando.modules.organization.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Map;

/**
 * DTO para criação de uma nova organização.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationRequest {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(min = 2, max = 255, message = "O nome deve ter entre 2 e 255 caracteres.")
    private String name;

    @NotBlank(message = "O tipo de entidade é obrigatório.")
    private String type;

    @NotBlank(message = "O email é obrigatório.")
    @Email(message = "O email deve ser válido.")
    private String email;

    private String phone;

    @Size(max = 2, message = "O país deve ter 2 caracteres (ISO 3166-1 alpha-2).")
    @Builder.Default
    private String country = "PT";

    @Builder.Default
    private String timezone = "Europe/Lisbon";

    @Builder.Default
    private String locale = "pt";

    private Map<String, Object> address;
    private Map<String, Object> branding;
    private Map<String, Object> settings;
}
