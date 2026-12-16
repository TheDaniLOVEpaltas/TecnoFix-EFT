package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.OrdenServicioDAO;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.EstadoOrden;
import cl.duoc.tecnofix.model.OrdenServicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdenServicioRepository {

    public static final int MAX_ORDENES_ACTIVAS_CLIENTE = 3;
    public static final int MAX_ORDENES_ACTIVAS_TIPO = 20;

    private final OrdenServicioDAO ordenDAO;
    private final List<OrdenServicio> cacheOrdenes;

    public OrdenServicioRepository(OrdenServicioDAO ordenDAO) {
        if (ordenDAO == null) {
            throw new IllegalArgumentException("La implementación de OrdenServicioDAO no puede ser nula.");
        }
        this.ordenDAO = ordenDAO;
        this.cacheOrdenes = new ArrayList<>();
    }

    public String generarIdCorrelativo(LocalDate fecha) throws PersistenciaException {
        return ordenDAO.generarNuevoId(fecha);
    }

    public List<OrdenServicio> obtenerTodas() throws PersistenciaException {
        cacheOrdenes.clear();
        cacheOrdenes.addAll(ordenDAO.buscarTodos());
        return new ArrayList<>(cacheOrdenes);
    }

    public void registrarOrden(OrdenServicio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("La orden de servicio no puede ser nula.");
        }

        // Regla R2: Máximo 3 órdenes activas simultáneamente por cliente
        int activasCliente = ordenDAO.contarActivasPorCliente(orden.getCliente().getRut());
        if (activasCliente >= MAX_ORDENES_ACTIVAS_CLIENTE) {
            throw new PersistenciaException(
                    "El cliente ya tiene " + activasCliente + " órdenes activas. Límite máximo permitido: "
                            + MAX_ORDENES_ACTIVAS_CLIENTE + " (R2)."
            );
        }

        // Regla R3: Máximo 20 órdenes activas simultáneamente por tipo de mantenimiento
        int activasTipo = ordenDAO.contarActivasPorTipo(orden.getTipoMantenimiento());
        if (activasTipo >= MAX_ORDENES_ACTIVAS_TIPO) {
            throw new PersistenciaException(
                    "Capacidad máxima alcanzada para " + orden.getTipoMantenimiento()
                            + " (" + activasTipo + "/" + MAX_ORDENES_ACTIVAS_TIPO + " activas) (R3)."
            );
        }

        ordenDAO.insertar(orden);
        cacheOrdenes.add(orden);
    }

    public void editarOrden(OrdenServicio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("La orden a editar no puede ser nula.");
        }
        if (orden.getEstado().esUltimoEstado()) {
            throw new PersistenciaException("No se puede editar una orden que ya se encuentra en estado Entregada.");
        }
        ordenDAO.actualizar(orden);
        obtenerTodas();
    }

    public void avanzarEstadoOrden(OrdenServicio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("Seleccione una orden válida.");
        }
        EstadoOrden siguiente = orden.getEstado().siguienteEstado();
        if (siguiente == null || !orden.getEstado().puedeAvanzarA(siguiente)) {
            throw new PersistenciaException("La orden ya se encuentra en su último estado (Entregada).");
        }
        ordenDAO.actualizarEstado(orden.getId(), siguiente);
        orden.setEstado(siguiente);
    }

    public void eliminarOrden(OrdenServicio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("Seleccione una orden para eliminar.");
        }
        if (orden.getEstado().esUltimoEstado()) {
            throw new PersistenciaException("No se puede eliminar una orden en estado Entregada.");
        }
        ordenDAO.eliminar(orden.getId());
        cacheOrdenes.removeIf(o -> o.getId().equals(orden.getId()));
    }

    public int contarActivasPorTipo(String tipo) throws PersistenciaException {
        return ordenDAO.contarActivasPorTipo(tipo);
    }
}
