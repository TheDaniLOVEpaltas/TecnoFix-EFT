package cl.duoc.tecnofix.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

public abstract class OrdenServicio implements ICalculable {
    private static final Pattern PATRON_ID = Pattern.compile("^OS-\\d{8}-\\d{4}$");

    private String id;
    private LocalDate fechaSolicitud;
    private Cliente cliente;
    private String tipoMantenimiento;
    private double precioFinal;
    private EstadoOrden estado;

    protected OrdenServicio(String id, LocalDate fechaSolicitud, Cliente cliente, String tipoMantenimiento) {
        setId(id);
        setFechaSolicitud(fechaSolicitud);
        setCliente(cliente);
        this.tipoMantenimiento = tipoMantenimiento;
        this.estado = EstadoOrden.REGISTRADA;
    }

    public void actualizarPrecio() {
        this.precioFinal = calcularPrecio();
    }

    // Sobrecarga de método para aplicar descuento porcentual opcional (ej. 10% o promociones)
    public double calcularPrecio(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double base = calcularPrecio();
        return base * (1.0 - (porcentajeDescuento / 100.0));
    }

    public abstract String getDetalleTecnico();

    public String getId() {
        return id;
    }

    public final void setId(String id) {
        if (id == null || !PATRON_ID.matcher(id.trim()).matches()) {
            throw new IllegalArgumentException("Identificador inválido. Debe cumplir el formato OS-AAAAMMDD-NNNN (ej: OS-20261211-0001).");
        }
        this.id = id.trim().toUpperCase();
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public final void setFechaSolicitud(LocalDate fechaSolicitud) {
        if (fechaSolicitud == null) {
            throw new IllegalArgumentException("La fecha de solicitud es obligatoria.");
        }
        this.fechaSolicitud = fechaSolicitud;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente a la orden de servicio.");
        }
        this.cliente = cliente;
    }

    public String getTipoMantenimiento() {
        return tipoMantenimiento;
    }

    public void setTipoMantenimiento(String tipoMantenimiento) {
        this.tipoMantenimiento = tipoMantenimiento;
    }

    public double getPrecioFinal() {
        return precioFinal;
    }

    public void setPrecioFinal(double precioFinal) {
        this.precioFinal = precioFinal;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la orden no puede ser nulo.");
        }
        this.estado = estado;
    }
}
