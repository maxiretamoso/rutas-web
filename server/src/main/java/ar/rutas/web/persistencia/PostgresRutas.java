package ar.rutas.web.persistencia;

import ar.rutas.web.aplicacion.DatosRutas;
import ar.rutas.web.aplicacion.RepositorioRutas;
import ar.rutas.web.dominio.EstadoViaje;
import ar.rutas.web.dominio.Horario;
import ar.rutas.web.dominio.TipoVehiculo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.EnumMap;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresRutas implements RepositorioRutas {
    private static final String VISTA_VIAJE = """
        SELECT v.id, v.salida, v.llegada, v.estado, o.nombre origen, d.nombre destino,
               a.patente, a.tipo, c.nombre chofer
        FROM viaje v
        JOIN ciudad o ON o.id = v.origen_id
        JOIN ciudad d ON d.id = v.destino_id
        LEFT JOIN vehiculo a ON a.id = v.vehiculo_id
        LEFT JOIN chofer c ON c.id = v.chofer_id
        """;
    private final JdbcClient sql;
    private final Clock reloj;

    public PostgresRutas(JdbcClient sql, Clock reloj) {
        this.sql = sql;
        this.reloj = reloj;
    }

    @Override
    public List<DatosRutas.Viaje> viajes(String buscar, EstadoViaje estado) {
        return sql.sql(VISTA_VIAJE + """
            WHERE (:estado = '' OR v.estado = :estado)
              AND strpos(lower(o.nombre || ' ' || d.nombre), lower(:buscar)) > 0
            ORDER BY CASE WHEN v.salida >= :ahora THEN v.salida END,
                     v.salida DESC, v.id
            """).param("estado", estado == null ? "" : estado.name())
            .param("buscar", buscar).param("ahora", LocalDateTime.now(reloj))
            .query((fila, numero) -> vista(fila)).list();
    }

    @Override
    public List<DatosRutas.Ciudad> ciudades() {
        return sql.sql("SELECT id, nombre, provincia FROM ciudad ORDER BY nombre, provincia")
            .query(DatosRutas.Ciudad.class).list();
    }

    @Override
    public List<DatosRutas.Vehiculo> vehiculos() {
        return sql.sql("SELECT id, patente, tipo, capacidad FROM vehiculo ORDER BY tipo, patente")
            .query((fila, numero) -> vehiculo(fila)).list();
    }

    @Override
    public List<DatosRutas.Chofer> choferes() {
        return sql.sql("SELECT id, nombre, licencia FROM chofer ORDER BY nombre")
            .query(DatosRutas.Chofer.class).list();
    }

    @Override
    public List<DatosRutas.Viaje> salidasColectivos() {
        return sql.sql(VISTA_VIAJE + """
            WHERE a.tipo = 'COLECTIVO' AND v.estado = 'PROGRAMADO' AND v.salida >= ?
            ORDER BY v.salida, v.id
            """).param(LocalDateTime.now(reloj)).query((fila, numero) -> vista(fila)).list();
    }

    @Override
    public List<DatosRutas.ChoferInforme> viajesRealizados() {
        return sql.sql("""
            SELECT c.nombre, count(v.id) realizados
            FROM chofer c
            LEFT JOIN viaje v ON v.chofer_id = c.id AND v.estado = 'REALIZADO'
                AND EXISTS (SELECT 1 FROM vehiculo a WHERE a.id = v.vehiculo_id AND a.tipo = 'COLECTIVO')
            WHERE EXISTS (SELECT 1 FROM habilitacion h WHERE h.chofer_id = c.id AND h.tipo = 'COLECTIVO')
            GROUP BY c.id, c.nombre
            ORDER BY realizados DESC, c.nombre
            """).query(DatosRutas.ChoferInforme.class).list();
    }

    @Override
    public void crearCiudad(String nombre, String provincia) {
        sql.sql("INSERT INTO ciudad (nombre, provincia) VALUES (?, ?)").params(nombre, provincia).update();
    }

    @Override
    public void crearVehiculo(String patente, TipoVehiculo tipo, int capacidad) {
        sql.sql("INSERT INTO vehiculo (patente, tipo, capacidad) VALUES (?, ?, ?)")
            .params(patente, tipo.name(), capacidad).update();
    }

    @Override
    public long crearChofer(String nombre, String licencia) {
        return sql.sql("INSERT INTO chofer (nombre, licencia) VALUES (?, ?) RETURNING id")
            .params(nombre, licencia).query(Long.class).single();
    }

    @Override
    public void habilitar(long chofer, TipoVehiculo tipo, LocalDate vence) {
        sql.sql("""
            INSERT INTO habilitacion (chofer_id, tipo, vigente_hasta) VALUES (?, ?, ?)
            ON CONFLICT (chofer_id, tipo) DO UPDATE SET vigente_hasta = excluded.vigente_hasta
            """).params(chofer, tipo.name(), vence).update();
    }

    @Override
    public Map<TipoVehiculo, LocalDate> habilitaciones(long chofer) {
        Map<TipoVehiculo, LocalDate> fechas = new EnumMap<>(TipoVehiculo.class);
        sql.sql("SELECT tipo, vigente_hasta FROM habilitacion WHERE chofer_id = ?").param(chofer)
            .query(filas -> {
                while (filas.next()) {
                    fechas.put(TipoVehiculo.valueOf(filas.getString("tipo")), filas.getObject("vigente_hasta", LocalDate.class));
                }
                return fechas;
            });
        return fechas;
    }

    @Override
    public long crearViaje(long origen, long destino, Horario horario) {
        return sql.sql("""
            INSERT INTO viaje (origen_id, destino_id, salida, llegada, estado)
            VALUES (?, ?, ?, ?, 'PLANIFICADO') RETURNING id
            """).params(origen, destino, horario.salida(), horario.llegada()).query(Long.class).single();
    }

    @Override
    public Optional<DatosRutas.Viaje> bloquearViaje(long id) {
        return sql.sql(VISTA_VIAJE + " WHERE v.id = ? FOR UPDATE OF v").param(id)
            .query((fila, numero) -> vista(fila)).optional();
    }

    @Override
    public Optional<DatosRutas.Vehiculo> bloquearVehiculo(long id) {
        return sql.sql("SELECT id, patente, tipo, capacidad FROM vehiculo WHERE id = ? FOR UPDATE").param(id)
            .query((fila, numero) -> vehiculo(fila)).optional();
    }

    @Override
    public boolean bloquearChofer(long id) {
        return sql.sql("SELECT id FROM chofer WHERE id = ? FOR UPDATE").param(id).query(Long.class).optional().isPresent();
    }

    @Override
    public boolean vehiculoOcupado(long vehiculo, long viajeActual, Horario horario) {
        return ocupado("vehiculo_id", vehiculo, viajeActual, horario);
    }

    @Override
    public boolean choferOcupado(long chofer, long viajeActual, Horario horario) {
        return ocupado("chofer_id", chofer, viajeActual, horario);
    }

    private boolean ocupado(String columna, long recurso, long viajeActual, Horario horario) {
        return sql.sql("""
            SELECT EXISTS (SELECT 1 FROM viaje
                WHERE %s = ? AND id <> ? AND estado <> 'CANCELADO'
                  AND salida < ? AND llegada > ?)
            """.formatted(columna)).params(recurso, viajeActual, horario.llegada(), horario.salida())
            .query(Boolean.class).single();
    }

    @Override
    public void asignar(long viaje, long vehiculo, long chofer) {
        sql.sql("UPDATE viaje SET vehiculo_id = ?, chofer_id = ?, estado = 'PROGRAMADO' WHERE id = ?")
            .params(vehiculo, chofer, viaje).update();
    }

    @Override
    public void actualizarEstado(long viaje, EstadoViaje estado) {
        sql.sql("UPDATE viaje SET estado = ? WHERE id = ?").params(estado.name(), viaje).update();
    }

    private static DatosRutas.Viaje vista(ResultSet fila) throws SQLException {
        String tipo = fila.getString("tipo");
        return new DatosRutas.Viaje(fila.getLong("id"), fila.getString("origen"), fila.getString("destino"),
            new Horario(fila.getObject("salida", LocalDateTime.class), fila.getObject("llegada", LocalDateTime.class)),
            EstadoViaje.valueOf(fila.getString("estado")), fila.getString("patente"), fila.getString("chofer"),
            tipo == null ? null : TipoVehiculo.valueOf(tipo));
    }

    private static DatosRutas.Vehiculo vehiculo(ResultSet fila) throws SQLException {
        return new DatosRutas.Vehiculo(fila.getLong("id"), fila.getString("patente"),
            TipoVehiculo.valueOf(fila.getString("tipo")), fila.getInt("capacidad"));
    }
}
