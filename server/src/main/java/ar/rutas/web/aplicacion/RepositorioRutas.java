package ar.rutas.web.aplicacion;

import ar.rutas.web.dominio.EstadoViaje;
import ar.rutas.web.dominio.Horario;
import ar.rutas.web.dominio.TipoVehiculo;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RepositorioRutas {
    List<DatosRutas.Viaje> viajes(String buscar, EstadoViaje estado);
    List<DatosRutas.Ciudad> ciudades();
    List<DatosRutas.Vehiculo> vehiculos();
    List<DatosRutas.Chofer> choferes();
    List<DatosRutas.Viaje> salidasColectivos();
    List<DatosRutas.ChoferInforme> viajesRealizados();
    void crearCiudad(String nombre, String provincia);
    void crearVehiculo(String patente, TipoVehiculo tipo, int capacidad);
    long crearChofer(String nombre, String licencia);
    void habilitar(long chofer, TipoVehiculo tipo, LocalDate vence);
    Map<TipoVehiculo, LocalDate> habilitaciones(long chofer);
    long crearViaje(long origen, long destino, Horario horario);
    Optional<DatosRutas.Viaje> bloquearViaje(long id);
    Optional<DatosRutas.Vehiculo> bloquearVehiculo(long id);
    boolean bloquearChofer(long id);
    boolean vehiculoOcupado(long vehiculo, long viajeActual, Horario horario);
    boolean choferOcupado(long chofer, long viajeActual, Horario horario);
    void asignar(long viaje, long vehiculo, long chofer);
    void actualizarEstado(long viaje, EstadoViaje estado);
}
