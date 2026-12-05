package ar.rutas.web.vista;

import ar.rutas.web.aplicacion.PlanificacionService;
import ar.rutas.web.dominio.EstadoViaje;
import ar.rutas.web.dominio.ReglaDeViaje;
import ar.rutas.web.dominio.TipoVehiculo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/gestion")
public class GestionController {
    private final PlanificacionService planificacion;
    private final Clock reloj;

    public GestionController(PlanificacionService planificacion, Clock reloj) {
        this.planificacion = planificacion;
        this.reloj = reloj;
    }

    @GetMapping
    String viajes(@RequestParam(defaultValue = "") String buscar,
                  @RequestParam(defaultValue = "") String estado,
                  @RequestParam(defaultValue = "") String desde,
                  @RequestParam(defaultValue = "") String hasta, Model modelo) {
        String texto = buscar.strip();
        String consulta = texto.substring(0, Math.min(90, texto.length()));
        EstadoViaje filtro = Arrays.stream(EstadoViaje.values()).filter(valor -> valor.name().equals(estado))
            .findFirst().orElse(null);
        modelo.addAttribute("buscar", consulta);
        modelo.addAttribute("estados", EstadoViaje.values());
        modelo.addAttribute("filtro", filtro == null ? "" : filtro.name());
        modelo.addAttribute("desde", desde);
        modelo.addAttribute("hasta", hasta);
        modelo.addAttribute("ahora", LocalDateTime.now(reloj));
        try {
            LocalDate inicio = desde.isBlank() ? null : LocalDate.parse(desde);
            LocalDate fin = hasta.isBlank() ? null : LocalDate.parse(hasta);
            if (inicio != null && fin != null && fin.isBefore(inicio)) {
                modelo.addAttribute("errorFiltro", "La fecha «Hasta» tiene que ser igual o posterior a «Desde».");
                modelo.addAttribute("viajes", List.of());
            } else {
                modelo.addAttribute("viajes", planificacion.viajes(consulta, filtro).stream().filter(viaje -> {
                    LocalDate salida = viaje.horario().salida().toLocalDate();
                    return (inicio == null || !salida.isBefore(inicio)) && (fin == null || !salida.isAfter(fin));
                }).toList());
            }
        } catch (DateTimeParseException error) {
            modelo.addAttribute("errorFiltro", "Revisá las fechas de salida e intentá de nuevo.");
            modelo.addAttribute("viajes", List.of());
        }
        modelo.addAttribute("ciudades", planificacion.ciudades());
        modelo.addAttribute("choferes", planificacion.choferes());
        modelo.addAttribute("vehiculos", planificacion.vehiculos());
        return "gestion";
    }

    @GetMapping("/catalogos")
    String catalogos(Model modelo) {
        var choferes = planificacion.choferes();
        var habilitaciones = choferes.stream().collect(java.util.stream.Collectors.toMap(
            chofer -> chofer.id(), chofer -> planificacion.habilitaciones(chofer.id())));
        modelo.addAttribute("ciudades", planificacion.ciudades());
        modelo.addAttribute("vehiculos", planificacion.vehiculos());
        modelo.addAttribute("choferes", choferes);
        modelo.addAttribute("habilitaciones", habilitaciones);
        modelo.addAttribute("tipos", TipoVehiculo.values());
        return "catalogos";
    }

    @PostMapping("/viajes")
    String planificar(@Valid @ModelAttribute FormularioViaje form, BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "", "Viaje planificado.",
            () -> planificacion.planificar(form.origen(), form.destino(), form.salida(), form.llegada()));
    }

    @PostMapping("/viajes/{id}/asignar")
    String asignar(@PathVariable long id, @Valid @ModelAttribute FormularioAsignacion form,
                   BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "#viaje-" + id, "Asignación guardada.",
            () -> planificacion.asignar(id, form.vehiculo(), form.chofer()));
    }

    @PostMapping("/viajes/{id}/cerrar")
    String cerrar(@PathVariable long id, @Valid @ModelAttribute FormularioCierre form,
                  BindingResult errores, RedirectAttributes aviso) {
        String exito = form.estado() == EstadoViaje.CANCELADO ? "El viaje se canceló." : "El viaje se marcó como realizado.";
        return ejecutar(errores, aviso, "#viaje-" + id, exito,
            () -> planificacion.cerrar(id, form.estado()));
    }

    @PostMapping("/ciudades")
    String ciudad(@Valid @ModelAttribute FormularioCiudad form, BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "/catalogos#ciudades", "Ciudad registrada.",
            () -> planificacion.registrarCiudad(form.nombre(), form.provincia()));
    }

    @PostMapping("/vehiculos")
    String vehiculo(@Valid @ModelAttribute FormularioVehiculo form, BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "/catalogos#vehiculos", "Vehículo registrado.",
            () -> planificacion.registrarVehiculo(form.patente(), form.tipo(), form.capacidad()));
    }

    @PostMapping("/choferes")
    String chofer(@Valid @ModelAttribute FormularioChofer form, BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "/catalogos#choferes", "Chofer registrado.",
            () -> planificacion.registrarChofer(form.nombre(), form.licencia(), form.tipo(), form.vence()));
    }

    @PostMapping("/choferes/{id}/habilitaciones")
    String habilitacion(@PathVariable long id, @Valid @ModelAttribute FormularioHabilitacion form,
                        BindingResult errores, RedirectAttributes aviso) {
        return ejecutar(errores, aviso, "/catalogos#choferes", "Habilitación guardada.",
            () -> planificacion.actualizarHabilitacion(id, form.tipo(), form.vence()));
    }

    private String ejecutar(BindingResult errores, RedirectAttributes aviso, String destino, String exito, Runnable accion) {
        if (errores.hasErrors()) {
            String campo = errores.getFieldError() == null ? "" : errores.getFieldError().getField();
            aviso.addFlashAttribute("error", switch (campo) {
                case "origen" -> "Elegí una ciudad de origen.";
                case "destino" -> "Elegí una ciudad de destino.";
                case "salida" -> "Ingresá una fecha y hora de salida válidas.";
                case "llegada" -> "Ingresá una fecha y hora de llegada válidas.";
                case "vehiculo" -> "Elegí un vehículo para el viaje.";
                case "chofer" -> "Elegí un chofer para el viaje.";
                case "vence" -> "Ingresá una fecha de vencimiento válida.";
                case "capacidad" -> "Ingresá una capacidad entre 1 y 150 pasajeros.";
                default -> "Revisá los campos obligatorios y el formato de los datos.";
            });
        } else {
            try {
                accion.run();
                aviso.addFlashAttribute("confirmacion", exito);
            } catch (ReglaDeViaje regla) {
                aviso.addFlashAttribute("error", regla.getMessage());
            }
        }
        return "redirect:/gestion" + destino;
    }

    public record FormularioViaje(
        @NotNull @Positive Long origen, @NotNull @Positive Long destino,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime salida,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime llegada) {}
    public record FormularioAsignacion(@NotNull @Positive Long vehiculo, @NotNull @Positive Long chofer) {}
    public record FormularioCierre(@NotNull EstadoViaje estado) {}
    public record FormularioCiudad(@NotBlank @Size(max = 90) String nombre, @NotBlank @Size(max = 90) String provincia) {}
    public record FormularioVehiculo(@NotBlank @Size(max = 18) String patente, @NotNull TipoVehiculo tipo,
                                     @NotNull @Min(1) @Max(150) Integer capacidad) {}
    public record FormularioChofer(@NotBlank @Size(max = 140) String nombre, @NotBlank @Size(max = 32) String licencia,
                                   @NotNull TipoVehiculo tipo, @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vence) {}
    public record FormularioHabilitacion(@NotNull TipoVehiculo tipo, @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vence) {}
}
