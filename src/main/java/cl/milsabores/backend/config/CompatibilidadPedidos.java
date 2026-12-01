package cl.milsabores.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(-1)
public class CompatibilidadPedidos implements CommandLineRunner {
    private final JdbcTemplate jdbc;

    public CompatibilidadPedidos(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer obligatorio = jdbc.queryForObject(
            "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
            + "AND table_name = 'pedido' AND column_name = 'usuario_id' AND is_nullable = 'NO'", Integer.class);
        if (obligatorio != null && obligatorio > 0) {
            jdbc.execute("ALTER TABLE pedido MODIFY COLUMN usuario_id BIGINT NULL");
        }
        // Las bases antiguas conservan este campo del pago simulado.
        Integer columnas = jdbc.queryForObject(
            "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
            + "AND table_name = 'pedido' AND column_name = 'simulado' AND column_default IS NULL",
            Integer.class);
        if (columnas != null && columnas > 0) {
            jdbc.execute("ALTER TABLE pedido ALTER COLUMN simulado SET DEFAULT 0");
        }
    }
}
