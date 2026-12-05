package ar.rutas.web.aplicacion;

import ar.rutas.web.dominio.EstadoViaje;
import ar.rutas.web.dominio.Horario;
import ar.rutas.web.dominio.TipoVehiculo;

public final class DatosRutas {
    private DatosRutas() {}

    public record Ciudad(long id, String nombre, String provincia) {}
    public record Vehiculo(long id, String patente, TipoVehiculo tipo, int capacidad) {}
    public record Chofer(long id, String nombre, String licencia) {}
    public record Viaje(long id, String origen, String destino, Horario horario, EstadoViaje estado,
                        String patente, String nombreChofer, TipoVehiculo tipo) {}
    public record ChoferInforme(String nombre, long realizados) {}
}
