package pt.educando.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Converter que extrai roles do Keycloak JWT para Spring Security GrantedAuthorities.
 *
 * <p>O JWT do Keycloak contém as roles em {@code realm_access.roles}.
 * Este converter transforma-as em authorities com prefixo ROLE_.</p>
 *
 * <p>Exemplo JWT:
 * <pre>
 * {
 *   "realm_access": {
 *     "roles": ["ORG_ADMIN", "TEACHER"]
 *   }
 * }
 * </pre>
 * → ROLE_ORG_ADMIN, ROLE_TEACHER</p>
 */
@Component
public class KeycloakRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    @SuppressWarnings("unchecked")
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");

        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return List.of();
        }

        List<String> roles = (List<String>) realmAccess.get("roles");

        return roles.stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
            .collect(Collectors.toList());
    }
}
