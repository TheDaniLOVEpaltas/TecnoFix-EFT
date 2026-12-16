package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class FormularioOrdenController {

    @FXML private TextField txtIdOrden;
    @FXML private DatePicker dpFechaSolicitud;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cmbTipoMantenimiento;

    @FXML private VBox paneConsola;
    @FXML private ComboBox<String> cmbMarcaConsola;
    @FXML private Spinner<Integer> spnAniosConsola;
    @FXML private CheckBox chkCambioSoftware;

    @FXML private VBox paneComputador;
    @FXML private ComboBox<String> cmbProcesador;
    @FXML private ComboBox<String> cmbTipoComputador;

    @FXML private Label lblPrecioCalculado;

    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private OrdenServicio ordenResultado;
    private boolean modoEdicion = false;
    private EstadoOrden estadoOriginal = EstadoOrden.REGISTRADA;

    @FXML
    public void initialize() {
        dpFechaSolicitud.setValue(LocalDate.now());
        cmbTipoMantenimiento.setItems(FXCollections.observableArrayList("CONSOLA", "COMPUTADOR"));
        cmbTipoMantenimiento.setValue("CONSOLA");

        cmbMarcaConsola.setItems(FXCollections.observableArrayList("Nintendo", "Xbox", "PlayStation"));
        cmbMarcaConsola.setValue("Nintendo");

        spnAniosConsola.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 40, 0));

        cmbProcesador.setItems(FXCollections.observableArrayList("AMD", "Intel"));
        cmbProcesador.setValue("AMD");

        cmbTipoComputador.setItems(FXCollections.observableArrayList("Portátil", "Escritorio"));
        cmbTipoComputador.setValue("Portátil");

        cmbTipoMantenimiento.setOnAction(e -> {
            actualizarCamposPorTipo();
            recalcularPrecio();
        });
        cmbMarcaConsola.setOnAction(e -> recalcularPrecio());
        spnAniosConsola.valueProperty().addListener((obs, oldV, newV) -> recalcularPrecio());
        chkCambioSoftware.setOnAction(e -> recalcularPrecio());
        cmbProcesador.setOnAction(e -> recalcularPrecio());
        cmbTipoComputador.setOnAction(e -> recalcularPrecio());

        actualizarCamposPorTipo();
        recalcularPrecio();
    }

    public void prepararNuevaOrden(String idGenerado) {
        this.modoEdicion = false;
        this.estadoOriginal = EstadoOrden.REGISTRADA;
        this.ordenResultado = null;
        txtIdOrden.setText(idGenerado);
        txtIdOrden.setEditable(false);
        dpFechaSolicitud.setValue(LocalDate.now());
        cmbTipoMantenimiento.setDisable(false);
    }

    public void cargarOrdenParaEdicion(OrdenServicio orden) {
        this.modoEdicion = true;
        this.estadoOriginal = orden.getEstado();
        this.ordenResultado = null;
        txtIdOrden.setText(orden.getId());
        txtIdOrden.setEditable(false); // RF4: Identificador no editable
        dpFechaSolicitud.setValue(orden.getFechaSolicitud());
        txtRut.setText(orden.getCliente().getRut());
        txtRut.setEditable(false);
        txtNombreCliente.setText(orden.getCliente().getNombreCompleto());
        txtTelefono.setText(orden.getCliente().getTelefono());

        cmbTipoMantenimiento.setValue(orden.getTipoMantenimiento());
        cmbTipoMantenimiento.setDisable(true);

        if (orden instanceof MantenimientoConsola consola) {
            cmbMarcaConsola.setValue(consola.getMarca());
            spnAniosConsola.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 40, consola.getAniosLanzamiento()));
            chkCambioSoftware.setSelected(consola.isCambioSoftware());
        } else if (orden instanceof MantenimientoComputador pc) {
            cmbProcesador.setValue(pc.getMarcaProcesador());
            cmbTipoComputador.setValue(pc.getTipoComputador());
        }

        actualizarCamposPorTipo();
        recalcularPrecio();
    }

    private void actualizarCamposPorTipo() {
        boolean esConsola = "CONSOLA".equals(cmbTipoMantenimiento.getValue());
        paneConsola.setDisable(!esConsola);
        paneConsola.setVisible(esConsola);
        paneConsola.setManaged(esConsola);

        paneComputador.setDisable(esConsola);
        paneComputador.setVisible(!esConsola);
        paneComputador.setManaged(!esConsola);
    }

    private void recalcularPrecio() {
        try {
            OrdenServicio temporal = construirOrden(true);
            lblPrecioCalculado.setText(formatoPesos.format(temporal.calcularPrecio()));
        } catch (Exception e) {
            lblPrecioCalculado.setText("$0");
        }
    }

    private OrdenServicio construirOrden(boolean esVistaPrevia) {
        String id = txtIdOrden.getText();
        LocalDate fecha = dpFechaSolicitud.getValue();
        Cliente cliente = esVistaPrevia
                ? new Cliente("1-9", "Vista Previa", "999999999")
                : new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());

        if ("CONSOLA".equals(cmbTipoMantenimiento.getValue())) {
            return new MantenimientoConsola(
                    id,
                    fecha,
                    cliente,
                    cmbMarcaConsola.getValue(),
                    spnAniosConsola.getValue(),
                    chkCambioSoftware.isSelected()
            );
        } else {
            return new MantenimientoComputador(
                    id,
                    fecha,
                    cliente,
                    cmbProcesador.getValue(),
                    cmbTipoComputador.getValue()
            );
        }
    }

    @FXML
    public void onGuardar() {
        try {
            OrdenServicio construida = construirOrden(false);
            if (modoEdicion) {
                construida.setEstado(estadoOriginal);
            }
            this.ordenResultado = construida;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Datos inválidos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    public void onCancelar() {
        this.ordenResultado = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtIdOrden.getScene().getWindow();
        stage.close();
    }

    public OrdenServicio getOrdenResultado() {
        return ordenResultado;
    }
}