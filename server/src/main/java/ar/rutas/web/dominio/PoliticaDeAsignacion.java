package ar.rutas.web.dominio;

import java.time.LocalDate;

public final class PoliticaDeAsignacion {
    private PoliticaDeAsignacion() {}

    public static void validar(TipoVehiculo tipo, LocalDate vence, Horario horario,
                               boolean ocupadoVehiculo, boolean ocupadoChofer) {
        if (vence == null || vence.isBefore(horario.salida().toLocalDate())) {
            throw new ReglaDeViaje("El chofer necesita habilitación vigente para " + tipo.getEtiqueta().toLowerCase(java.util.Locale.ROOT) + " en la fecha de salida.");
        }
        if (ocupadoVehiculo) {
            throw new ReglaDeViaje("El vehículo está asignado a otro viaje durante ese horario.");
        }
        if (ocupadoChofer) {
            throw new ReglaDeViaje("El chofer está asignado a otro viaje durante ese horario.");
        }
    }
}
