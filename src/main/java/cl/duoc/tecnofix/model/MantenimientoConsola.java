package cl.duoc.tecnofix.model;

import java.time.LocalDate;

public class MantenimientoConsola extends OrdenServicio {
    private String marca;
    private int aniosLanzamiento;
    private boolean cambioSoftware;

    public MantenimientoConsola(String id, LocalDate fechaSolicitud, Cliente cliente,
                                String marca, int aniosLanzamiento, boolean cambioSoftware) {
        super(id, fechaSolicitud, cliente, "CONSOLA");
        setMarca(marca);
        setAniosLanzamiento(aniosLanzamiento);
        this.cambioSoftware = cambioSoftware;
        actualizarPrecio();
    }

    @Override
    public double calcularPrecio() {
        double subtotal;
        if ("Nintendo".equalsIgnoreCase(marca)) {
            subtotal = 50000;
        } else if ("Xbox".equalsIgnoreCase(marca)) {
            subtotal = 45000;
        } else {
            subtotal = 55000;
        }

        if (aniosLanzamiento > 7) {
            subtotal += 15000;
        }

        if (cambioSoftware) {
            subtotal *= 1.25;
        }

        return subtotal;
    }

    @Override
    public String getDetalleTecnico() {
        return marca + " (" + aniosLanzamiento + " años) | Cambio SW: " + (cambioSoftware ? "Sí" : "No");
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        if (marca == null || (!marca.equalsIgnoreCase("Nintendo")
                && !marca.equalsIgnoreCase("Xbox")
                && !marca.equalsIgnoreCase("PlayStation"))) {
            throw new IllegalArgumentException("Marca de consola inválida. Seleccione Nintendo, Xbox o PlayStation.");
        }
        if (marca.equalsIgnoreCase("Nintendo")) this.marca = "Nintendo";
        else if (marca.equalsIgnoreCase("Xbox")) this.marca = "Xbox";
        else this.marca = "PlayStation";
    }

    public int getAniosLanzamiento() {
        return aniosLanzamiento;
    }

    public final void setAniosLanzamiento(int aniosLanzamiento) {
        if (aniosLanzamiento < 0 || aniosLanzamiento > 40) {
            throw new IllegalArgumentException("Los años desde el lanzamiento deben ser un entero entre 0 y 40.");
        }
        this.aniosLanzamiento = aniosLanzamiento;
    }

    public boolean isCambioSoftware() {
        return cambioSoftware;
    }

    public void setCambioSoftware(boolean cambioSoftware) {
        this.cambioSoftware = cambioSoftware;
    }
}
