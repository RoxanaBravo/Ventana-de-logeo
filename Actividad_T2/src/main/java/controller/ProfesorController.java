package controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import javafx.util.converter.DoubleStringConverter;
import model.GradeRow;
import model.Modulo;
import model.User;
import services.ProfesorService;

import java.util.List;

public class ProfesorController {

    @FXML private ComboBox<Modulo> cmbModulos;

    @FXML private TableView<GradeRow> tableNotas;
    @FXML private TableColumn<GradeRow, String> colModulo;
    @FXML private TableColumn<GradeRow, String> colAlumno;
    @FXML private TableColumn<GradeRow, Double> colNota;

    private final ProfesorService profesorService = new ProfesorService();
    private User user;

    @FXML
    public void initialize() {
        colModulo.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getModulo()));
        colAlumno.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getAlumno()));
        colNota.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNota()));

        tableNotas.setEditable(true);

        // ✅ TextFieldTableCell + DoubleStringConverter (IMPORTANTE)
        colNota.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colNota.setOnEditCommit(evt -> evt.getRowValue().setNota(evt.getNewValue()));
    }

    public void setUser(User user) {
        this.user = user;
        cargarModulos();
    }

    private void cargarModulos() {
        List<Modulo> mods = profesorService.modulosDeProfesor(user.id());
        System.out.println("PROF userId=" + user.id() + " mods=" + mods);
        cmbModulos.getItems().setAll(mods);
        if (!mods.isEmpty()) cmbModulos.getSelectionModel().selectFirst();
    }

    @FXML
    private void onCargarAlumnos() {
        Modulo m = cmbModulos.getValue();
        if (m == null) {
            alert(Alert.AlertType.WARNING, "Selecciona módulo", "Elige un módulo primero.");
            return;
        }
        List<GradeRow> filas = profesorService.alumnosYNotasDeModulo(m.getId());
        tableNotas.setItems(FXCollections.observableArrayList(filas));
    }

    @FXML
    private void onGuardarNotas() {
        Modulo m = cmbModulos.getValue();
        if (m == null) {
            alert(Alert.AlertType.WARNING, "Selecciona módulo", "Elige un módulo primero.");
            return;
        }
        try {
            profesorService.guardarNotas(m.getId(), tableNotas.getItems());
            alert(Alert.AlertType.INFORMATION, "OK", "Notas guardadas.");
            onCargarAlumnos();
        } catch (Exception e) {
            e.printStackTrace();
            alert(Alert.AlertType.ERROR, "Error", "No se pudieron guardar las notas.\n" + e.getMessage());
        }
    }

    @FXML
    private void onVolver() {
        try {
            Stage stage = (Stage) cmbModulos.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Ventana de inicio");
        } catch (Exception e) {
            e.printStackTrace();
            alert(Alert.AlertType.ERROR, "Error", "No se pudo volver al login.");
        }
    }

    @FXML
    private void onSalir() {
        System.exit(0);
    }

    private void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}