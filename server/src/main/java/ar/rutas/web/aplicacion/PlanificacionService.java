package ar.rutas.web.aplicacion;

import ar.rutas.web.dominio.EstadoViaje;
import ar.rutas.web.dominio.Horario;
import ar.rutas.web.dominio.PoliticaDeAsignacion;
import ar.rutas.web.dominio.ReglaDeViaje;
import ar.rutas.web.dominio.TipoVehiculo;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanificacionService {
    private final RepositorioRutas datos;
    private final Clock reloj;

    public PlanificacionService(RepositorioRutas datos, Clock reloj) {
        this.datos = datos;
        this.reloj = reloj;
    }

    public List<DatosRutas.Viaje> viajes(String buscar, EstadoViaje estado) {
        return datos.viajes(buscar == null ? "" : buscar.strip(), estado);
    }

    public List<DatosRutas.Ciudad> ciudades() { return datos.ciudades(); }
    public List<DatosRutas.Vehiculo> vehiculos() { return datos.vehiculos(); }
    public List<DatosRutas.Chofer> choferes() { return datos.choferes(); }
    public List<DatosRutas.Viaje> salidasColectivos() { return datos.salidasColectivos(); }
    public List<DatosRutas.ChoferInforme> viajesRealizados() { return datos.viajesRealizados(); }
    public Map<TipoVehiculo, LocalDate> habilitaciones(long chofer) { return datos.habilitaciones(chofer); }

    public void registrarCiudad(String nombre, String provincia) {
        try {
            datos.crearCiudad(nombre.strip(), provincia.strip());
        } catch (DataIntegrityViolationException error) {
            throw new ReglaDeViaje("Ya existe una ciudad con ese nombre y provincia.");
        }
    }

    public void registrarVehiculo(String patente, TipoVehiculo tipo, int capacidad) {
        String matricula = patente.replace(" ", "").toUpperCase(Locale.ROOT);
        if (!matricula.matches("[A-Z0-9]{5,10}")) {
            throw new ReglaDeViaje("Ingresá una patente de 5 a 10 letras y números.");
        }
        try {
            datos.crearVehiculo(matricula, tipo, capacidad);
        } catch (DataIntegrityViolationException error) {
            throw new ReglaDeViaje("Ya hay un vehículo registrado con esa patente.");
        }
    }

    @Transactional
    public void registrarChofer(String nombre, String licencia, TipoVehiculo tipo, LocalDate vence) {
        confirmarVigencia(vence);
        try {
            long id = datos.crearChofer(nombre.strip(), licencia.strip().toUpperCase(Locale.ROOT));
            datos.habilitar(id, tipo, vence);
        } catch (DataIntegrityViolationException error) {
            throw new ReglaDeViaje("Ya hay un chofer registrado con esa licencia.");
        }
    }

    @Transactional
    public void actualizarHabilitacion(long chofer, TipoVehiculo tipo, LocalDate vence) {
        confirmarVigencia(vence);
        if (!datos.bloquearChofer(chofer)) {
            throw new ReglaDeViaje("El chofer seleccionado no está registrado.");
        }
        LocalDate anterior = datos.habilitaciones(chofer).get(tipo);
        if (anterior != null && vence.isBefore(anterior)) {
            throw new ReglaDeViaje("La renovación debe mantener o extender el vencimiento actual.");
        }
        datos.habilitar(chofer, tipo, vence);
    }

    public long planificar(long origen, long destino, LocalDateTime salida, LocalDateTime llegada) {
        Horario horario = new Horario(salida, llegada);
        if (origen == destino) {
            throw new ReglaDeViaje("Elegí ciudades distintas para el origen y el destino.");
        }
        if (salida.isBefore(LocalDateTime.now(reloj))) {
            throw new ReglaDeViaje("Elegí una fecha de salida futura.");
        }
        try {
            return datos.crearViaje(origen, destino, horario);
        } catch (DataIntegrityViolationException error) {
            throw new ReglaDeViaje("Seleccioná un origen y un destino registrados.");
        }
    }

    @Transactional
    public void asignar(long id, long vehiculo, long chofer) {
        DatosRutas.Viaje viaje = tomarViaje(id);
        if (viaje.estado() == EstadoViaje.REALIZADO || viaje.estado() == EstadoViaje.CANCELADO
            || viaje.horario().salida().isBefore(LocalDateTime.now(reloj))) {
            throw new ReglaDeViaje("La asignación está disponible para viajes próximos que siguen abiertos.");
        }

        DatosRutas.Vehiculo ficha = datos.bloquearVehiculo(vehiculo)
            .orElseThrow(() -> new ReglaDeViaje("El vehículo seleccionado no está registrado."));
        if (!datos.bloquearChofer(chofer)) {
            throw new ReglaDeViaje("El chofer seleccionado no está registrado.");
        }
        PoliticaDeAsignacion.validar(ficha.tipo(), datos.habilitaciones(chofer).get(ficha.tipo()), viaje.horario(),
            datos.vehiculoOcupado(vehiculo, id, viaje.horario()),
            datos.choferOcupado(chofer, id, viaje.horario()));
        datos.asignar(id, vehiculo, chofer);
    }

    @Transactional
    public void cerrar(long id, EstadoViaje destino) {
        DatosRutas.Viaje viaje = tomarViaje(id);
        if (destino == EstadoViaje.REALIZADO) {
            if (viaje.estado() != EstadoViaje.PROGRAMADO || viaje.horario().llegada().isAfter(LocalDateTime.now(reloj))) {
                throw new ReglaDeViaje("El viaje debe tener una asignación y haber llegado antes de marcarlo como realizado.");
            }
        } else if (destino == EstadoViaje.CANCELADO) {
            if (viaje.estado() != EstadoViaje.PLANIFICADO && viaje.estado() != EstadoViaje.PROGRAMADO) {
                throw new ReglaDeViaje("Solo se pueden cancelar viajes abiertos.");
            }
        } else {
            throw new ReglaDeViaje("Seleccioná un estado de cierre válido.");
        }
        datos.actualizarEstado(id, destino);
    }

    private DatosRutas.Viaje tomarViaje(long id) {
        return datos.bloquearViaje(id).orElseThrow(() -> new ReglaDeViaje("El viaje ya no está disponible."));
    }

    private void confirmarVigencia(LocalDate fecha) {
        if (fecha.isBefore(LocalDate.now(reloj))) {
            throw new ReglaDeViaje("Ingresá una fecha de vencimiento vigente.");
        }
    }
}
