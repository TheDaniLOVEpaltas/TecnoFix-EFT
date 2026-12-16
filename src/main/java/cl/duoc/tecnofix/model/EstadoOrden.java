package cl.duoc.tecnofix.model;

public enum EstadoOrden {
    REGISTRADA(1, "Registrada"),
    EN_DIAGNOSTICO(2, "En diagnóstico"),
    EN_REPARACION(3, "En reparación"),
    FINALIZADA(4, "Finalizada"),
    ENTREGADA(5, "Entregada");

    private final int orden;
    private final String etiqueta;

    EstadoOrden(int orden, String etiqueta) {
        this.orden = orden;
        this.etiqueta = etiqueta;
    }

    public int getOrden() {
        return orden;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean puedeAvanzarA(EstadoOrden siguiente) {
        return siguiente != null && siguiente.orden == this.orden + 1;
    }

    public EstadoOrden siguienteEstado() {
        EstadoOrden[] valores = values();
        int idx = this.ordinal();
        return (idx + 1 < valores.length) ? valores[idx + 1] : null;
    }

    public boolean esUltimoEstado() {
        return this == ENTREGADA;
    }

    public boolean esActiva() {
        return this != ENTREGADA;
    }

    public static EstadoOrden fromEtiqueta(String texto) {
        if (texto != null) {
            for (EstadoOrden e : values()) {
                if (e.etiqueta.equalsIgnoreCase(texto.trim()) || e.name().equalsIgnoreCase(texto.trim())) {
                    return e;
                }
            }
        }
        throw new IllegalArgumentException("Estado de orden no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
