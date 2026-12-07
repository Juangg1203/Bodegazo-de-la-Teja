package com.bodegazo.ferreteria.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.List;

/**
 * Cambios a la base de datos de producción (Neon) que se aplican SOLOS al
 * publicar, una única vez cada uno. Así nadie tiene que correr SQL a mano.
 *
 * Cada archivo de src/main/resources/db/migraciones se ejecuta completo en
 * una transacción (si algo falla, no cambia nada) y queda anotado en la
 * tabla bodegazo.migraciones_aplicadas para no repetirse nunca.
 * Para agregar uno nuevo: crear el archivo y sumarlo al final de MIGRACIONES.
 */
@Component
@Profile("prod")
public class MigracionesInicio implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigracionesInicio.class);

    private static final List<String> MIGRACIONES = List.of(
            "2026-12-01-pagos-wompi.sql",
            "2026-12-02-precios.sql",
            "2026-12-05-fotos-productos.sql",
            "2026-12-06-tienda-en-linea.sql",
            "2026-12-07-fotos-ronda2.sql",
            "2026-12-07-fotos-propias.sql",
            "2026-12-07-fotos-propias-v2.sql"
    );

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaccion;

    public MigracionesInicio(DataSource dataSource, TransactionTemplate transaccion) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
        this.transaccion = transaccion;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("CREATE TABLE IF NOT EXISTS bodegazo.migraciones_aplicadas ("
                + "nombre VARCHAR(100) PRIMARY KEY, fecha TIMESTAMPTZ NOT NULL DEFAULT now())");

        for (String nombre : MIGRACIONES) {
            Integer hecha = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM bodegazo.migraciones_aplicadas WHERE nombre = ?", Integer.class, nombre);
            if (hecha != null && hecha > 0) {
                continue;
            }
            transaccion.executeWithoutResult(estado -> {
                Connection conexion = DataSourceUtils.getConnection(dataSource);
                ScriptUtils.executeSqlScript(conexion,
                        new EncodedResource(new ClassPathResource("db/migraciones/" + nombre), StandardCharsets.UTF_8));
                jdbc.update("INSERT INTO bodegazo.migraciones_aplicadas (nombre) VALUES (?)", nombre);
            });
            log.info("Migración aplicada: {}", nombre);
        }
    }
}
