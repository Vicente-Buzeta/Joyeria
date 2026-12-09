package cl.duoc.orfebreria.controller;

import cl.duoc.orfebreria.dao.JoyaRepository;
import cl.duoc.orfebreria.dao.PersistenciaException;
import cl.duoc.orfebreria.model.Anillo;
import cl.duoc.orfebreria.model.Cliente;
import cl.duoc.orfebreria.model.Collar;
import cl.duoc.orfebreria.model.Joya;
import cl.duoc.orfebreria.model.Reloj;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.stream.IntStream;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cbMaterial;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<Integer> cbTalla;
    @FXML private ComboBox<String> cbEngaste;
    @FXML private TextField txtLargo;
    @FXML private ComboBox<String> cbCierre;
    @FXML private ComboBox<String> cbMaquinaria;
    @FXML private TextField txtResistencia;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblError;

    private JoyaRepository repositorio;
    private Joya joyaEnEdicion;
    private boolean guardado;
    private String mensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Anillo.TIPO, Collar.TIPO, Reloj.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());
        cbMaterial.setItems(FXCollections.observableArrayList(Joya.MATERIALES));
        cbTalla.setItems(FXCollections.observableArrayList(
                IntStream.rangeClosed(Anillo.TALLA_MINIMA, Anillo.TALLA_MAXIMA).boxed().toList()));
        cbEngaste.setItems(FXCollections.observableArrayList(Anillo.ENGASTES));
        cbCierre.setItems(FXCollections.observableArrayList(Collar.CIERRES));
        cbMaquinaria.setItems(FXCollections.observableArrayList(Reloj.MAQUINARIAS));
        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    public void iniciar(JoyaRepository repositorio, Joya joyaEnEdicion) {
        this.repositorio = repositorio;
        this.joyaEnEdicion = joyaEnEdicion;
        cbCliente.setItems(FXCollections.observableArrayList(repositorio.obtenerClientes()));
        if (joyaEnEdicion == null) {
            lblTitulo.setText("Registrar joya");
        } else {
            lblTitulo.setText("Editar joya " + joyaEnEdicion.getCodigo());
            cargarDatos(joyaEnEdicion);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensaje() {
        return mensaje;
    }

    @FXML
    private void onGuardar() {
        try {
            Joya joya = crearJoyaDesdeFormulario();
            if (joyaEnEdicion == null) {
                repositorio.registrar(joya);
                mensaje = "Joya " + joya.getCodigo() + " (" + joya.getTipo() + ") registrada correctamente.";
            } else {
                joya.setEstado(joyaEnEdicion.getEstado());
                repositorio.actualizar(joya);
                mensaje = "Joya " + joya.getCodigo() + " (" + joya.getTipo() + ") actualizada correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cargarDatos(Joya joya) {
        cbTipo.setValue(joya.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(joya.getCodigo());
        txtCodigo.setDisable(true);
        cbCliente.setValue(joya.getCliente());
        cbMaterial.setValue(joya.getMaterialBase());
        txtPeso.setText(String.valueOf(joya.getPesoGramos()));
        if (joya instanceof Anillo anillo) {
            cbTalla.setValue(anillo.getTalla());
            cbEngaste.setValue(anillo.getTipoEngaste());
        } else if (joya instanceof Collar collar) {
            txtLargo.setText(String.valueOf(collar.getLargoCm()));
            cbCierre.setValue(collar.getTipoCierre());
        } else if (joya instanceof Reloj reloj) {
            cbMaquinaria.setValue(reloj.getTipoMaquinaria());
            txtResistencia.setText(String.valueOf(reloj.getResistenciaAtm()));
        }
    }

    private Joya crearJoyaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de joya.");
        }
        Cliente cliente = obtenerClienteDesdeFormulario();
        String codigo = txtCodigo.getText();
        String material = cbMaterial.getValue();
        double peso = leerDecimal(txtPeso.getText(), "El peso debe ser un número en gramos (ej.: 12,5).");

        if (Anillo.TIPO.equals(tipo)) {
            Integer talla = cbTalla.getValue();
            if (talla == null) {
                throw new IllegalArgumentException("Selecciona la talla del anillo.");
            }
            return new Anillo(codigo, cliente, material, peso, talla, cbEngaste.getValue());
        }
        if (Collar.TIPO.equals(tipo)) {
            int largo = leerEntero(txtLargo.getText(), "El largo del collar debe ser un número entero de centímetros.");
            return new Collar(codigo, cliente, material, peso, largo, cbCierre.getValue());
        }
        int resistencia = leerEntero(txtResistencia.getText(), "La resistencia al agua debe ser un número entero de ATM.");
        return new Reloj(codigo, cliente, material, peso, cbMaquinaria.getValue(), resistencia);
    }

    private Cliente obtenerClienteDesdeFormulario() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente registrado o marca la opción de registrar un cliente nuevo.");
        }
        return cliente;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esAnillo = Anillo.TIPO.equals(cbTipo.getValue());
        boolean esCollar = Collar.TIPO.equals(cbTipo.getValue());
        boolean esReloj = Reloj.TIPO.equals(cbTipo.getValue());
        cbTalla.setDisable(!esAnillo);
        cbEngaste.setDisable(!esAnillo);
        txtLargo.setDisable(!esCollar);
        cbCierre.setDisable(!esCollar);
        cbMaquinaria.setDisable(!esReloj);
        txtResistencia.setDisable(!esReloj);
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
