package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.EstadoOrden;
import cl.duoc.tecnofix.model.OrdenServicio;

import java.time.LocalDate;
import java.util.List;

public interface OrdenServicioDAO {
    String generarNuevoId(LocalDate fecha) throws PersistenciaException;
    void insertar(OrdenServicio orden) throws PersistenciaException;
    List<OrdenServicio> buscarTodos() throws PersistenciaException;
    void actualizar(OrdenServicio orden) throws PersistenciaException;
    void actualizarEstado(String idOrden, EstadoOrden nuevoEstado) throws PersistenciaException;
    void eliminar(String idOrden) throws PersistenciaException;
    int contarActivasPorCliente(String rutCliente) throws PersistenciaException;
    int contarActivasPorTipo(String tipoMantenimiento) throws PersistenciaException;
}
