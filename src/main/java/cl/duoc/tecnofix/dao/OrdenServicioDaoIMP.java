package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrdenServicioDaoIMP implements OrdenServicioDAO {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public String generarNuevoId(LocalDate fecha) throws PersistenciaException {
        LocalDate fechaEfectiva = (fecha != null) ? fecha : LocalDate.now();
        String prefijo = "OS-" + fechaEfectiva.format(FMT_FECHA) + "-";
        String sql = "SELECT id_orden FROM ordenes_servicio WHERE id_orden LIKE ? ORDER BY id_orden DESC";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, prefijo + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    int siguiente = 1;
                    if (rs.next()) {
                        String ultimo = rs.getString("id_orden");
                        String[] partes = ultimo.split("-");
                        if (partes.length == 3) {
                            siguiente = Integer.parseInt(partes[2]) + 1;
                        }
                    }
                    return String.format("%s%04d", prefijo, siguiente);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            throw new PersistenciaException("Error al generar el identificador correlativo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void insertar(OrdenServicio orden) throws PersistenciaException {
        String sqlCliente = "INSERT INTO clientes (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";

        String sqlOrden = "INSERT INTO ordenes_servicio (" +
                "id_orden, fecha_solicitud, rut_cliente, tipo_mantenimiento, " +
                "marca_consola, anios_lanzamiento, cambio_software, " +
                "marca_procesador, tipo_computador, precio_final, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                psCli.setString(1, orden.getCliente().getRut());
                psCli.setString(2, orden.getCliente().getNombreCompleto());
                psCli.setString(3, orden.getCliente().getTelefono());
                psCli.executeUpdate();
            }

            try (PreparedStatement psOrd = conn.prepareStatement(sqlOrden)) {
                psOrd.setString(1, orden.getId());
                psOrd.setDate(2, Date.valueOf(orden.getFechaSolicitud()));
                psOrd.setString(3, orden.getCliente().getRut());
                psOrd.setString(4, orden.getTipoMantenimiento());

                if (orden instanceof MantenimientoConsola consola) {
                    psOrd.setString(5, consola.getMarca());
                    psOrd.setInt(6, consola.getAniosLanzamiento());
                    psOrd.setInt(7, consola.isCambioSoftware() ? 1 : 0);
                    psOrd.setNull(8, Types.VARCHAR);
                    psOrd.setNull(9, Types.VARCHAR);
                } else if (orden instanceof MantenimientoComputador pc) {
                    psOrd.setNull(5, Types.VARCHAR);
                    psOrd.setNull(6, Types.INTEGER);
                    psOrd.setNull(7, Types.TINYINT);
                    psOrd.setString(8, pc.getMarcaProcesador());
                    psOrd.setString(9, pc.getTipoComputador());
                }

                orden.actualizarPrecio();
                psOrd.setDouble(10, orden.getPrecioFinal());
                psOrd.setString(11, orden.getEstado().getEtiqueta());

                int filas = psOrd.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se insertó ninguna fila para la orden " + orden.getId());
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("Error al insertar orden en base de datos: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<OrdenServicio> buscarTodos() throws PersistenciaException {
        List<OrdenServicio> ordenes = new ArrayList<>();
        String sql = "SELECT o.*, c.nombre_completo, c.telefono " +
                "FROM ordenes_servicio o " +
                "INNER JOIN clientes c ON o.rut_cliente = c.rut " +
                "ORDER BY o.fecha_solicitud DESC, o.id_orden DESC";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Cliente cliente = new Cliente(
                            rs.getString("rut_cliente"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );

                    String id = rs.getString("id_orden");
                    LocalDate fecha = rs.getDate("fecha_solicitud").toLocalDate();
                    String tipo = rs.getString("tipo_mantenimiento");
                    EstadoOrden estado = EstadoOrden.fromEtiqueta(rs.getString("estado"));

                    OrdenServicio orden;
                    if ("CONSOLA".equalsIgnoreCase(tipo)) {
                        orden = new MantenimientoConsola(
                                id,
                                fecha,
                                cliente,
                                rs.getString("marca_consola"),
                                rs.getInt("anios_lanzamiento"),
                                rs.getInt("cambio_software") == 1
                        );
                    } else {
                        orden = new MantenimientoComputador(
                                id,
                                fecha,
                                cliente,
                                rs.getString("marca_procesador"),
                                rs.getString("tipo_computador")
                        );
                    }
                    orden.setPrecioFinal(rs.getDouble("precio_final"));
                    orden.setEstado(estado);
                    ordenes.add(orden);
                }
            }
            return ordenes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar órdenes de servicio: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(OrdenServicio orden) throws PersistenciaException {
        String sqlCliente = "UPDATE clientes SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        String sqlOrden = "UPDATE ordenes_servicio SET " +
                "fecha_solicitud = ?, tipo_mantenimiento = ?, " +
                "marca_consola = ?, anios_lanzamiento = ?, cambio_software = ?, " +
                "marca_procesador = ?, tipo_computador = ?, precio_final = ? " +
                "WHERE id_orden = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                psCli.setString(1, orden.getCliente().getNombreCompleto());
                psCli.setString(2, orden.getCliente().getTelefono());
                psCli.setString(3, orden.getCliente().getRut());
                psCli.executeUpdate();
            }

            try (PreparedStatement psOrd = conn.prepareStatement(sqlOrden)) {
                psOrd.setDate(1, Date.valueOf(orden.getFechaSolicitud()));
                psOrd.setString(2, orden.getTipoMantenimiento());

                if (orden instanceof MantenimientoConsola consola) {
                    psOrd.setString(3, consola.getMarca());
                    psOrd.setInt(4, consola.getAniosLanzamiento());
                    psOrd.setInt(5, consola.isCambioSoftware() ? 1 : 0);
                    psOrd.setNull(6, Types.VARCHAR);
                    psOrd.setNull(7, Types.VARCHAR);
                } else if (orden instanceof MantenimientoComputador pc) {
                    psOrd.setNull(3, Types.VARCHAR);
                    psOrd.setNull(4, Types.INTEGER);
                    psOrd.setNull(5, Types.TINYINT);
                    psOrd.setString(6, pc.getMarcaProcesador());
                    psOrd.setString(7, pc.getTipoComputador());
                }

                orden.actualizarPrecio();
                psOrd.setDouble(8, orden.getPrecioFinal());
                psOrd.setString(9, orden.getId());

                int filas = psOrd.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró la orden " + orden.getId() + " para actualizar.");
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("Error al actualizar la orden: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizarEstado(String idOrden, EstadoOrden nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE ordenes_servicio SET estado = ? WHERE id_orden = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nuevoEstado.getEtiqueta());
                ps.setString(2, idOrden);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró la orden " + idOrden);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado de la orden: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String idOrden) throws PersistenciaException {
        String sql = "DELETE FROM ordenes_servicio WHERE id_orden = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idOrden);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró la orden " + idOrden + " para eliminar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public int contarActivasPorCliente(String rutCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM ordenes_servicio WHERE rut_cliente = ? AND estado <> ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rutCliente.trim().toUpperCase());
                ps.setString(2, EstadoOrden.ENTREGADA.getEtiqueta());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar órdenes activas por cliente: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipoMantenimiento) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM ordenes_servicio WHERE tipo_mantenimiento = ? AND estado <> ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tipoMantenimiento.trim().toUpperCase());
                ps.setString(2, EstadoOrden.ENTREGADA.getEtiqueta());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar órdenes activas por tipo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }
}
