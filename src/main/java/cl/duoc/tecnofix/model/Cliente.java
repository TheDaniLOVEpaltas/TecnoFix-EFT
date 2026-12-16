package cl.duoc.tecnofix.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente() {
        this.rut = "";
        this.nombreCompleto = "";
        this.telefono = "";
    }

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public final void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio y no puede quedar vacío.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public final void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono de contacto es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
