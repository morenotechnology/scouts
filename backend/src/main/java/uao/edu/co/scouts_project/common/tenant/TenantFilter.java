package uao.edu.co.scouts_project.common.tenant;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import uao.edu.co.scouts_project.web.controller.CurrentUser;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Filter que establece el tenant en la sesión de BD (Postgres) usando set_config.
 * Se crea sólo si existe un JdbcTemplate en el contexto para evitar fallos en tests WebMvcTest.
 */
@Component
@ConditionalOnBean(JdbcTemplate.class)
public class TenantFilter implements Filter {

    private final JdbcTemplate jdbc;

    public TenantFilter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        String tenantId = null;
        try {
            if (request instanceof HttpServletRequest req) {
                tenantId = req.getHeader("X-Tenant-Id");
                if (tenantId == null || tenantId.isBlank()) {
                    tenantId = CurrentUser.getCurrentTenantId();
                }
            }

            if (tenantId != null && !tenantId.isBlank()) {
                try {
                    // Escapar posibles comillas para evitar SQL injection básica en este simple caso
                    String safe = tenantId.replace("'", "''");
                    jdbc.execute("select set_config('app.tenant_id','" + safe + "', true)");
                } catch (Exception ex) {
                    // no bloqueamos la petición por fallo al setear la variable de sesión
                    System.err.println("TenantFilter: failed to set tenant: " + ex.getMessage());
                }
            }

            chain.doFilter(request, response);
        } finally {
            // intentar limpiar la variable de sesión para no contaminar conexiones del pool
            try {
                if (tenantId != null && !tenantId.isBlank()) {
                    jdbc.execute("select set_config('app.tenant_id','', true)");
                }
            } catch (Exception ignored) {
            }
        }
    }
}
