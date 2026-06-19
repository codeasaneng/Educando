package pt.educando.core.tenant;

/**
 * ThreadLocal holder para o contexto do tenant corrente.
 *
 * <p>Cada request HTTP popula este contexto via {@link TenantInterceptor}.
 * Todos os repositórios e queries JPA usam o schema do tenant activo.</p>
 *
 * <p><strong>IMPORTANTE:</strong> O contexto deve ser limpo no fim de cada request
 * para evitar vazamento entre threads no pool de threads.</p>
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new InheritableThreadLocal<>();

    private TenantContext() {
        // Utility class — não instanciar
    }

    /**
     * Define o tenant activo para o thread corrente.
     *
     * @param tenantSlug slug único da organização (ex: "escola-abc")
     */
    public static void setCurrentTenant(String tenantSlug) {
        CURRENT_TENANT.set(tenantSlug);
    }

    /**
     * Retorna o slug do tenant activo.
     *
     * @return slug do tenant, ou null se não definido
     */
    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    /**
     * Limpa o contexto do tenant.
     * Deve ser chamado no finally de cada request.
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }

    /**
     * Verifica se existe um tenant activo.
     */
    public static boolean hasTenant() {
        return CURRENT_TENANT.get() != null;
    }
}
