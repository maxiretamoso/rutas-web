package ar.rutas.web.dominio;

import java.time.LocalDateTime;
import java.util.Objects;

public record Horario(LocalDateTime salida, LocalDateTime llegada) {
    public Horario {
        Objects.requireNonNull(salida);
        Objects.requireNonNull(llegada);
        if (!salida.isBefore(llegada)) {
            throw new ReglaDeViaje("La llegada debe ser posterior a la salida.");
        }
    }

}
