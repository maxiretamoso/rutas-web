package ar.rutas.web.dominio;

public enum EstadoViaje {
    PLANIFICADO("Por asignar"), PROGRAMADO("Programado"), REALIZADO("Realizado"), CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoViaje(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
