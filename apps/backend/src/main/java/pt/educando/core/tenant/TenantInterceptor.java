package pt.educando.core.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor que resolve o tenant activo a partir do request HTTP.
 *
 * <p>Estratégia de resolução (por ordem de prioridade):
 * <ol>
 *   <li>Header {@code X-Tenant-Slug} — útil para chamadas server-to-server</li>
 *   <li>Claim {@code organization_slug} no JWT do Keycloak — o mais comum</li>
 *   <li>Path variable {@code /org/{slug}/...} — alternativa path-based</li>
 * </ol>
 *
 * <p>Super Admins podem impersonate qualquer tenant via header.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-Slug";
    private static final String JWT_ORG_CLAIM = "organization_slug";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) {

        String tenantSlug = resolveTenantSlug(request);

        if (tenantSlug != null) {
            TenantContext.setCurrentTenant(tenantSlug);
            log.debug("Tenant resolvido: {} para {}", tenantSlug, request.getRequestURI());
        }

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex) {
        // CRÍTICO: limpar o contexto para evitar vazamento entre requests
        TenantContext.clear();
    }

    private String resolveTenantSlug(HttpServletRequest request) {
        // 1. Header explícito (prioridade máxima — usado por Super Admins)
        String headerSlug = request.getHeader(TENANT_HEADER);
        if (headerSlug != null && !headerSlug.isBlank()) {
            return headerSlug.toLowerCase().trim();
        }

        // 2. Claim no JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() instanceof Jwt jwt) {
            String jwtSlug = jwt.getClaimAsString(JWT_ORG_CLAIM);
            if (jwtSlug != null && !jwtSlug.isBlank()) {
                return jwtSlug.toLowerCase().trim();
            }
        }

        // 3. Path: /api/v1/org/{slug}/...
        String path = request.getRequestURI();
        if (path.contains("/org/")) {
            String[] parts = path.split("/org/");
            if (parts.length > 1) {
                String slug = parts[1].split("/")[0];
                if (!slug.isBlank()) {
                    return slug.toLowerCase().trim();
                }
            }
        }

        return null;
    }
}
