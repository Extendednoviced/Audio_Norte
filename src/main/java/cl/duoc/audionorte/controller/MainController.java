package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.dao.*;
import cl.duoc.audionorte.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.*;
import javafx.util.StringConverter;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    @FXML
    private TextField txtCodigo, txtDescripcion, txtSesiones, txtArtCodigo, txtArtNombre, txtArtCorreo, txtPistas, txtBuscar;
    @FXML
    private ComboBox<String> cmbEstado, cmbTipo, cmbFormato, cmbGenero, cmbEntrega;
    @FXML
    private ComboBox<Artista> cmbArtistas;
    @FXML
    private CheckBox chkNuevoArtista;
    @FXML
    private VBox boxNuevoArtista, boxGrabacion, boxMezcla;
    @FXML
    private TableView<OrdenAudio> tabla;
    @FXML
    private TableColumn<OrdenAudio, String> colCodigo, colTipo, colArtista, colDetalle, colEstado, colFinal;
    @FXML
    private Label lblEstado;

    private final AudioNorteDAO dao = new AudioNorteMySQLDAO();
    private List<OrdenAudio> todas = new ArrayList<>();

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Grabación", "Mezcla");
        cmbFormato.getItems().addAll("mono", "estéreo");
        cmbGenero.getItems().addAll("voz", "instrumental");
        cmbEntrega.getItems().addAll("digital", "masterizada");

        cmbArtistas.setConverter(new StringConverter<>() {
            @Override
            public String toString(Artista a) {
                return a == null ? "" : a.getCodigo() + " - " + a.getNombre();
            }

            @Override
            public Artista fromString(String s) {
                return null;
            }
        });

        colCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue() instanceof Grabacion ? "Grabación" : "Mezcla"));
        colArtista.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getArtista().getNombre()));
        colDetalle.setCellValueFactory(d -> {
            OrdenAudio o = d.getValue();
            String txt = (o instanceof Grabacion g)
                    ? g.getPista() + " pistas (" + g.getFormato() + ")"
                    : ((Mezcla) o).getGenero() + " (" + ((Mezcla) o).getEntrega() + ")";
            return new javafx.beans.property.SimpleStringProperty(txt);
        });
        colEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));
        colFinal.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty("$" + d.getValue().calcularValor()));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, act) -> {
            if (act != null) mostrar(act);
        });
        txtBuscar.textProperty().addListener((obs, ant, act) -> filtrar(act));

        limpiar();
        cargar();
    }

    @FXML
    private void cambiarTipo() {
        boolean esGrab = "Grabación".equals(cmbTipo.getValue());
        boxGrabacion.setVisible(esGrab);
        boxGrabacion.setManaged(esGrab);
        boxMezcla.setVisible(!esGrab);
        boxMezcla.setManaged(!esGrab);
    }

    @FXML
    private void cambiarArtista() {
        boolean nuevo = chkNuevoArtista.isSelected();
        cmbArtistas.setVisible(!nuevo);
        cmbArtistas.setManaged(!nuevo);
        boxNuevoArtista.setVisible(nuevo);
        boxNuevoArtista.setManaged(nuevo);
    }

    private OrdenAudio leerFormulario() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String descripcion = txtDescripcion.getText().trim();
        if (codigo.isEmpty() || descripcion.isEmpty() || txtSesiones.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Faltan campos por llenar");
        }
        if (!codigo.startsWith("AUD-")) codigo = "AUD-" + codigo;

        int sesiones = Integer.parseInt(txtSesiones.getText().trim());
        Artista artista;
        if (chkNuevoArtista.isSelected()) {
            String codArt = txtArtCodigo.getText().trim().toUpperCase();
            if (!codArt.startsWith("ENT-")) codArt = "ENT-" + codArt;
            artista = new Artista(codArt, txtArtNombre.getText().trim(), txtArtCorreo.getText().trim());
        } else {
            artista = cmbArtistas.getValue();
            if (artista == null) throw new IllegalArgumentException("Debes seleccionar un artista");
        }

        if ("Grabación".equals(cmbTipo.getValue())) {
            if (txtPistas.getText().trim().isEmpty()) throw new IllegalArgumentException("Falta poner las pistas");
            int pistas = Integer.parseInt(txtPistas.getText().trim());
            return new Grabacion(codigo, descripcion, sesiones, cmbEstado.getValue(), artista, pistas, cmbFormato.getValue());
        }
        return new Mezcla(codigo, descripcion, sesiones, cmbEstado.getValue(), artista, cmbGenero.getValue(), cmbEntrega.getValue());
    }

    private void mostrar(OrdenAudio v) {
        txtCodigo.setText(v.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(v.getDescripcion());
        txtSesiones.setText(String.valueOf(v.getCantidadSesiones()));

        cmbEstado.getItems().clear();
        if ("Pendiente".equals(v.getEstado())) {
            cmbEstado.getItems().addAll("Pendiente", "En proceso");
            cmbEstado.setDisable(false);
        } else if ("En proceso".equals(v.getEstado())) {
            cmbEstado.getItems().addAll("En proceso", "Finalizada");
            cmbEstado.setDisable(false);
        } else {
            cmbEstado.getItems().add("Finalizada");
            cmbEstado.setDisable(true);
        }
        cmbEstado.setValue(v.getEstado());

        chkNuevoArtista.setSelected(false);
        cambiarArtista();
        for (Artista a : cmbArtistas.getItems()) {
            if (a.getCodigo().equals(v.getArtista().getCodigo())) {
                cmbArtistas.setValue(a);
                break;
            }
        }

        cmbTipo.setDisable(true);
        if (v instanceof Grabacion g) {
            cmbTipo.setValue("Grabación");
            txtPistas.setText(String.valueOf(g.getPista()));
            cmbFormato.setValue(g.getFormato());
        } else if (v instanceof Mezcla m) {
            cmbTipo.setValue("Mezcla");
            cmbGenero.setValue(m.getGenero());
            cmbEntrega.setValue(m.getEntrega());
        }
        cambiarTipo();
    }

    @FXML
    private void guardar() {
        try {
            OrdenAudio orden = leerFormulario();
            if (dao.buscar(orden.getCodigo()) != null) {
                throw new IllegalArgumentException("El codigo " + orden.getCodigo() + " ya existe");
            }
            if (chkNuevoArtista.isSelected()) {
                if (dao.buscarArtista(orden.getArtista().getCodigo()) != null) {
                    throw new IllegalArgumentException("El artista " + orden.getArtista().getCodigo() + " ya existe");
                }
                dao.guardarArtista(orden.getArtista());
            }
            orden.setEstado("Pendiente");
            dao.guardar(orden);
            limpiar();
            cargar();
            lblEstado.setText("Orden guardada");
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void actualizar() {
        try {
            OrdenAudio sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) throw new IllegalArgumentException("Selecciona un registro de la tabla");
            if ("Finalizada".equals(sel.getEstado())) throw new IllegalArgumentException("No se puede editar si ya esta finalizada");
            dao.actualizar(leerFormulario());
            limpiar();
            cargar();
            lblEstado.setText("Orden actualizada");
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void avanzarEstado() {
        try {
            OrdenAudio v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Selecciona un registro de la tabla");
            if ("Pendiente".equals(v.getEstado())) v.setEstado("En proceso");
            else if ("En proceso".equals(v.getEstado())) v.setEstado("Finalizada");
            else throw new IllegalArgumentException("Esta orden ya esta finalizada");
            dao.actualizar(v);
            limpiar();
            cargar();
            lblEstado.setText("Estado cambiado a: " + v.getEstado());
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void eliminar() {
        try {
            OrdenAudio v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Selecciona un registro de la tabla");
            if ("Finalizada".equals(v.getEstado())) throw new IllegalArgumentException("No se puede borrar una orden finalizada");
            dao.eliminar(v.getCodigo());
            limpiar();
            cargar();
            lblEstado.setText("Orden eliminada");
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void limpiar() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtDescripcion.clear();
        txtSesiones.clear();
        cmbEstado.getItems().setAll("Pendiente");
        cmbEstado.getSelectionModel().selectFirst();
        cmbEstado.setDisable(true);
        chkNuevoArtista.setSelected(false);
        txtArtCodigo.clear();
        txtArtNombre.clear();
        txtArtCorreo.clear();
        cambiarArtista();
        cmbTipo.setDisable(false);
        cmbTipo.getSelectionModel().selectFirst();
        txtPistas.clear();
        cmbFormato.getSelectionModel().selectFirst();
        cmbGenero.getSelectionModel().selectFirst();
        cmbEntrega.getSelectionModel().selectFirst();
        cambiarTipo();
        tabla.getSelectionModel().clearSelection();
    }

    @FXML
    private void cargar() {
        try {
            todas = dao.listar();
            cmbArtistas.setItems(FXCollections.observableArrayList(dao.listarArtistas()));
            filtrar(txtBuscar.getText());
            int suma = 0;
            for (OrdenAudio o : todas) suma += o.calcularValor();
            lblEstado.setText("Persistencia: MySQL | Total: " + todas.size() + " | Suma: $" + suma);
        } catch (Exception e) {
            error(e);
        }
    }

    public void filtrar(String texto) {
        String f = texto == null ? "" : texto.toLowerCase();
        ObservableList<OrdenAudio> filtrada = FXCollections.observableArrayList();
        for (OrdenAudio o : todas) {
            if (f.isEmpty() || o.getCodigo().toLowerCase().contains(f)
                    || o.getArtista().getNombre().toLowerCase().contains(f)) {
                filtrada.add(o);
            }
        }
        tabla.setItems(filtrada);
    }

    public void filtrar(Artista artista) {
        ObservableList<OrdenAudio> filtrada = FXCollections.observableArrayList();
        for (OrdenAudio o : todas) {
            if (artista == null || o.getArtista().getCodigo().equals(artista.getCodigo())) {
                filtrada.add(o);
            }
        }
        tabla.setItems(filtrada);
    }

    private void error(Exception e) {
        lblEstado.setText("Error: " + e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}

