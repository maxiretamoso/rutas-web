package ar.rutas.web.vista;

import ar.rutas.web.aplicacion.PlanificacionService;
import ar.rutas.web.dominio.EstadoViaje;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CarteleraController {
    private final PlanificacionService planificacion;
    private final JdbcClient jdbc;

    public CarteleraController(PlanificacionService planificacion, JdbcClient jdbc) {
        this.planificacion = planificacion;
        this.jdbc = jdbc;
    }

    @GetMapping("/")
    String cartelera(@RequestParam(defaultValue = "") String buscar,
                     @RequestParam(defaultValue = "") String estado, Model modelo) {
        String consulta = normalizar(buscar);
        EstadoViaje filtro = estadoValido(estado);
        modelo.addAttribute("buscar", consulta);
        modelo.addAttribute("filtro", filtro == null ? "" : filtro.name());
        modelo.addAttribute("estados", EstadoViaje.values());
        modelo.addAttribute("viajes", planificacion.viajes(consulta, filtro));
        return "cartelera";
    }

    @GetMapping("/api/v1/viajes")
    @ResponseBody
    List<ViajePublico> viajes(@RequestParam(defaultValue = "") String buscar,
                            @RequestParam(defaultValue = "") String estado) {
        return planificacion.viajes(normalizar(buscar), estadoValido(estado)).stream()
            .map(viaje -> new ViajePublico(viaje.id(), viaje.origen(), viaje.destino(),
                viaje.horario().salida().toString(), viaje.horario().llegada().toString(), viaje.estado().name(),
                viaje.estado().getEtiqueta(), viaje.tipo() == null ? "Por definir" : viaje.tipo().getEtiqueta()))
            .toList();
    }

    private String normalizar(String buscar) {
        String consulta = buscar.strip();
        if (consulta.length() > 90) {
            consulta = consulta.substring(0, 90);
        }
        return consulta;
    }

    private EstadoViaje estadoValido(String estado) {
        return Arrays.stream(EstadoViaje.values()).filter(e -> e.name().equals(estado)).findFirst().orElse(null);
    }

    public record ViajePublico(long id, String origen, String destino, String salida,
                               String llegada, String estado, String etiqueta, String servicio) {}

    @GetMapping("/informes")
    String informes(Model modelo) {
        modelo.addAttribute("salidas", planificacion.salidasColectivos());
        modelo.addAttribute("realizados", planificacion.viajesRealizados());
        return "informes";
    }

    @GetMapping("/acceso")
    String acceso(Principal operador) {
        return operador == null ? "acceso" : "redirect:/gestion";
    }

    @GetMapping("/salud")
    @ResponseBody
    ResponseEntity<Map<String, String>> salud() {
        try {
            jdbc.sql("SELECT 1").query(Integer.class).single();
            return ResponseEntity.ok(Map.of("estado", "disponible"));
        } catch (org.springframework.dao.DataAccessException error) {
            return ResponseEntity.status(503).body(Map.of("estado", "temporalmente no disponible"));
        }
    }
}
