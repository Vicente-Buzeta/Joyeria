package cl.duoc.orfebreria.controller;

import cl.duoc.orfebreria.dao.JoyaRepository;
import cl.duoc.orfebreria.dao.PersistenciaException;
import cl.duoc.orfebreria.model.ICertificable;
import cl.duoc.orfebreria.model.Joya;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String VISTA_FORMULARIO = "/cl/duoc/orfebreria/view/formulario-view.fxml";

    private final JoyaRepository repositorio;
    private final ObservableList<Joya> datos = FXCollections.observableArrayList();
    private final FilteredList<Joya> filtradas = new FilteredList<>(datos, j -> true);

    @FXML private TextField txtBuscar;
    @FXML private TableView<Joya> tabla;
    @FXML private TableColumn<Joya, String> colCodigo;
    @FXML private TableColumn<Joya, String> colTipo;
    @FXML private TableColumn<Joya, String> colCliente;
    @FXML private TableColumn<Joya, String> colDetalle;
    @FXML private TableColumn<Joya, String> colEstado;
    @FXML private TableColumn<Joya, String> colCosto;
    @FXML private Label lblMensaje;

    public MainController(JoyaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoEstimado())));
        tabla.setPlaceholder(new Label("No hay joyas registradas en el taller."));

        SortedList<Joya> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);

        txtBuscar.textProperty().addListener((obs, anterior, actual) ->
                filtradas.setPredicate(joya -> joya.coincideCon(actual)));

        try {
            repositorio.cargar();
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        refrescarTabla();
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Joya seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una joya de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        Joya seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una joya de la tabla para avanzar su estado.");
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionada);
            refrescarTabla();
            mostrarExito("La joya " + seleccionada.getCodigo() + " ahora está en estado: " + seleccionada.getEstado() + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCertificado() {
        Joya seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una joya de la tabla para generar su certificado.");
            return;
        }
        if (seleccionada instanceof ICertificable certificable) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION,
                    certificable.generarCertificadoAutenticidad(), ButtonType.OK);
            alerta.setTitle("Certificado de autenticidad");
            alerta.setHeaderText(seleccionada.getCodigo());
            alerta.showAndWait();
        } else {
            mostrarError("Los relojes no emiten certificado de autenticidad.");
        }
    }

    @FXML
    private void onEliminar() {
        Joya seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una joya de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la joya " + seleccionada.getCodigo() + " de " + seleccionada.getCliente().getNombreCompleto() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            repositorio.eliminar(seleccionada);
            refrescarTabla();
            mostrarExito("Joya " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Joya joya) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource(VISTA_FORMULARIO));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.iniciar(repositorio, joya);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle(joya == null ? "Registrar joya" : "Editar joya");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarExito(formulario.getMensaje());
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
        }
    }

    private void refrescarTabla() {
        datos.setAll(repositorio.obtenerJoyas());
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().setAll("mensaje", estilo);
        lblMensaje.setText(mensaje);
    }
}
