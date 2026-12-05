package ar.rutas.web.dominio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class PoliticaDeAsignacionTest {
    private final LocalDate salida = LocalDate.of(2027, 3, 1);
    private final Horario horario = new Horario(salida.atTime(9, 0), salida.atTime(11, 0));

    @Test
    void laHabilitacionSigueVigenteDuranteSuDiaDeVencimiento() {
        assertDoesNotThrow(() -> PoliticaDeAsignacion.validar(TipoVehiculo.COLECTIVO, salida, horario, false, false));
    }

    @Test
    void rechazaLaHabilitacionQueVencioAntesDeLaSalida() {
        var error = assertThrows(ReglaDeViaje.class, () ->
            PoliticaDeAsignacion.validar(TipoVehiculo.COLECTIVO, salida.minusDays(1), horario, false, false));
        assertTrue(error.getMessage().contains("vigente"));
    }

    @Test
    void rechazaAlChoferQueNoTieneHabilitacionParaEseTipo() {
        assertThrows(ReglaDeViaje.class, () ->
            PoliticaDeAsignacion.validar(TipoVehiculo.MINIBUS, null, horario, false, false));
    }

    @Test
    void explicaSiElRecursoOcupadoEsElVehiculoOElChofer() {
        var vehiculo = assertThrows(ReglaDeViaje.class, () ->
            PoliticaDeAsignacion.validar(TipoVehiculo.COLECTIVO, salida, horario, true, false));
        var chofer = assertThrows(ReglaDeViaje.class, () ->
            PoliticaDeAsignacion.validar(TipoVehiculo.COLECTIVO, salida, horario, false, true));
        assertTrue(vehiculo.getMessage().contains("vehículo"));
        assertTrue(chofer.getMessage().contains("chofer"));
    }

    @Test
    void laLlegadaDebeSerPosteriorALaSalida() {
        LocalDateTime hora = salida.atStartOfDay();
        assertThrows(ReglaDeViaje.class, () -> new Horario(hora, hora));
        assertThrows(ReglaDeViaje.class, () -> new Horario(hora, hora.minusMinutes(1)));
    }
}
