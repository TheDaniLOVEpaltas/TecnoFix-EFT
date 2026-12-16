package cl.duoc.tecnofix.model;

import java.time.LocalDate;

public class MantenimientoComputador extends OrdenServicio {
    private String marcaProcesador;
    private String tipoComputador;

    public MantenimientoComputador(String id, LocalDate fechaSolicitud, Cliente cliente,
                                   String marcaProcesador, String tipoComputador) {
        super(id, fechaSolicitud, cliente, "COMPUTADOR");
        setMarcaProcesador(marcaProcesador);
        setTipoComputador(tipoComputador);
        actualizarPrecio();
    }

    @Override
    public double calcularPrecio() {
        double precioBase = "AMD".equalsIgnoreCase(marcaProcesador) ? 50000 : 55000;
        if ("Escritorio".equalsIgnoreCase(tipoComputador)) {
            return precioBase * 1.25;
        }
        return precioBase + 15000;
    }

    @Override
    public String getDetalleTecnico() {
        return "CPU " + marcaProcesador + " | " + tipoComputador;
    }

    public String getMarcaProcesador() {
        return marcaProcesador;
    }

    public final void setMarcaProcesador(String marcaProcesador) {
        if (marcaProcesador == null || (!marcaProcesador.equalsIgnoreCase("AMD")
                && !marcaProcesador.equalsIgnoreCase("Intel"))) {
            throw new IllegalArgumentException("Marca de procesador inválida. Seleccione AMD o Intel.");
        }
        this.marcaProcesador = marcaProcesador.equalsIgnoreCase("AMD") ? "AMD" : "Intel";
    }

    public String getTipoComputador() {
        return tipoComputador;
    }

    public final void setTipoComputador(String tipoComputador) {
        if (tipoComputador == null || (!tipoComputador.equalsIgnoreCase("Portátil")
                && !tipoComputador.equalsIgnoreCase("Portatil")
                && !tipoComputador.equalsIgnoreCase("Escritorio"))) {
            throw new IllegalArgumentException("Tipo de computador inválido. Seleccione Portátil o Escritorio.");
        }
        if (tipoComputador.equalsIgnoreCase("Escritorio")) {
            this.tipoComputador = "Escritorio";
        } else {
            this.tipoComputador = "Portátil";
        }
    }
}
