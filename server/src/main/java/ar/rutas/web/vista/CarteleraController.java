package ar.rutas.web.vista;

import ar.rutas.web.aplicacion.PlanificacionService;
import ar.rutas.web.dominio.EstadoViaje;
import java.security.Principal;
import java.util.Arrays;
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
        String consulta = buscar.strip();
        if (consulta.length() > 90) {
            consulta = consulta.substring(0, 90);
        }
        EstadoViaje filtro = Arrays.stream(EstadoViaje.values()).filter(e -> e.name().equals(estado)).findFirst().orElse(null);
        modelo.addAttribute("buscar", consulta);
        modelo.addAttribute("filtro", filtro == null ? "" : filtro.name());
        modelo.addAttribute("estados", EstadoViaje.values());
        modelo.addAttribute("viajes", planificacion.viajes(consulta, filtro));
        return "cartelera";
    }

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
