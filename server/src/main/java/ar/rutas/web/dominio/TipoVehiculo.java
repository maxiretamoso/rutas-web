package ar.rutas.web.dominio;

public enum TipoVehiculo {
    COLECTIVO("Colectivo"), MINIBUS("Minibús");

    private final String etiqueta;

    TipoVehiculo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
