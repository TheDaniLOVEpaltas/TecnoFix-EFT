package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.dao.OrdenServicioDaoIMP;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.OrdenServicio;
import cl.duoc.tecnofix.repository.OrdenServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblSumaValores;
    @FXML private Label lblCapacidadConsolas;
    @FXML private Label lblCapacidadComputadores;

    @FXML private TableView<OrdenServicio> tblOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colId;
    @FXML private TableColumn<OrdenServicio, String> colFecha;
    @FXML private TableColumn<OrdenServicio, String> colTipo;
    @FXML private TableColumn<OrdenServicio, String> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colDetalle;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, String> colValor;

    private final OrdenServicioRepository repository = new OrdenServicioRepository(new OrdenServicioDaoIMP());
    private final ObservableList<OrdenServicio> listaObservable = FXCollections.observableArrayList();
    private FilteredList<OrdenServicio> listaFiltrada;
    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "CONSOLA", "COMPUTADOR"));
        cmbFiltroTipo.setValue("Todos");

        configurarColumnas();
        configurarEstilosFilasPorEstado();
        configurarFiltrosEnTiempoReal();
        refrescarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaSolicitud().toString()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMantenimiento()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleTecnico()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatoPesos.format(c.getValue().getPrecioFinal())));

        listaFiltrada = new FilteredList<>(listaObservable, p -> true);
        tblOrdenes.setItems(listaFiltrada);
    }

    private void configurarEstilosFilasPorEstado() {
        tblOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenServicio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "fila-registrada",
                        "fila-diagnostico",
                        "fila-reparacion",
                        "fila-finalizada",
                        "fila-entregada"
                );
                if (item != null && !empty && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case REGISTRADA -> getStyleClass().add("fila-registrada");
                        case EN_DIAGNOSTICO -> getStyleClass().add("fila-diagnostico");
                        case EN_REPARACION -> getStyleClass().add("fila-reparacion");
                        case FINALIZADA -> getStyleClass().add("fila-finalizada");
                        case ENTREGADA -> getStyleClass().add("fila-entregada");
                    }
                }
            }
        });
    }

    private void configurarFiltrosEnTiempoReal() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(orden -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || "Todos".equalsIgnoreCase(tipoSeleccionado)
                    || tipoSeleccionado.equalsIgnoreCase(orden.getTipoMantenimiento());

            if (!coincideTipo) {
                return false;
            }

            if (texto.isEmpty()) {
                return true;
            }

            boolean coincideId = orden.getId().toLowerCase().contains(texto);
            boolean coincideCliente = orden.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || orden.getCliente().getRut().toLowerCase().contains(texto);
            return coincideId || coincideCliente;
        });
    }

    @FXML
    public void onNuevaOrden() {
        try {
            String nuevoId = repository.generarIdCorrelativo(LocalDate.now());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnofix/view/formulario-orden-view.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Nueva Orden de Servicio - TecnoFix");
            Scene scene = new Scene(loader.load(), 460, 580);
            agregarHojaEstilos(scene);
            dialog.setScene(scene);

            FormularioOrdenController formController = loader.getController();
            formController.prepararNuevaOrden(nuevoId);

            dialog.showAndWait();

            OrdenServicio nuevaOrden = formController.getOrdenResultado();
            if (nuevaOrden != null) {
                repository.registrarOrden(nuevaOrden);
                refrescarDatos();
                mostrarInfo("Orden registrada", "Orden " + nuevaOrden.getId() + " guardada correctamente.");
            }
        } catch (IOException | PersistenciaException e) {
            mostrarError("Error al registrar orden", e.getMessage());
        }
    }

    @FXML
    public void onEditarOrden() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Seleccione una orden", "Debe seleccionar una orden en la tabla para editarla.");
            return;
        }
        if (seleccionada.getEstado().esUltimoEstado()) {
            mostrarAdvertencia("Orden entregada", "No es posible editar una orden en estado Entregada.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnofix/view/formulario-orden-view.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Editar Orden de Servicio - " + seleccionada.getId());
            Scene scene = new Scene(loader.load(), 460, 580);
            agregarHojaEstilos(scene);
            dialog.setScene(scene);

            FormularioOrdenController formController = loader.getController();
            formController.cargarOrdenParaEdicion(seleccionada);

            dialog.showAndWait();

            OrdenServicio editada = formController.getOrdenResultado();
            if (editada != null) {
                repository.editarOrden(editada);
                refrescarDatos();
                mostrarInfo("Orden actualizada", "Los cambios de " + editada.getId() + " se guardaron.");
            }
        } catch (IOException | PersistenciaException e) {
            mostrarError("Error al editar orden", e.getMessage());
        }
    }

    @FXML
    public void onAvanzarEstado() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Seleccione una orden", "Seleccione una orden para avanzar su estado.");
            return;
        }

        try {
            repository.avanzarEstadoOrden(seleccionada);
            refrescarDatos();
        } catch (PersistenciaException e) {
            mostrarAdvertencia("Transición no permitida", e.getMessage());
        }
    }

    @FXML
    public void onEliminarOrden() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Seleccione una orden", "Seleccione una orden en la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar la orden " + seleccionada.getId() + "?");
        confirm.setContentText("Cliente: " + seleccionada.getCliente().toString());

        Optional<ButtonType> respuesta = confirm.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada);
                refrescarDatos();
                mostrarInfo("Orden eliminada", "La orden " + seleccionada.getId() + " fue eliminada.");
            } catch (PersistenciaException e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void refrescarDatos() {
        try {
            listaObservable.setAll(repository.obtenerTodas());
            int activasConsola = repository.contarActivasPorTipo("CONSOLA");
            int activasPc = repository.contarActivasPorTipo("COMPUTADOR");

            double sumaTotal = 0;
            for (OrdenServicio o : listaObservable) {
                sumaTotal += o.getPrecioFinal();
            }

            lblTotalOrdenes.setText("Órdenes registradas: " + listaObservable.size());
            lblSumaValores.setText("Total acumulado: " + formatoPesos.format(sumaTotal));
            lblCapacidadConsolas.setText("Consolas activas: " + activasConsola + " / " + OrdenServicioRepository.MAX_ORDENES_ACTIVAS_TIPO);
            lblCapacidadComputadores.setText("Computadores activos: " + activasPc + " / " + OrdenServicioRepository.MAX_ORDENES_ACTIVAS_TIPO);
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    private void agregarHojaEstilos(Scene scene) {
        URL cssUrl = getClass().getResource("/cl/duoc/tecnofix/styles/tecnofix.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
