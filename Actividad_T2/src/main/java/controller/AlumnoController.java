package controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.GradeRow;
import model.Modulo;
import model.User;
import services.AlumnoService;

import java.util.List;

public class AlumnoController {

    @FXML private ComboBox<Modulo> cmbModulos;

    @FXML private TableView<GradeRow> tableNotas;
    @FXML private TableColumn<GradeRow, String> colModulo;
    @FXML private TableColumn<GradeRow, Double> colNota;

    private final AlumnoService alumnoService = new AlumnoService();
    private User user;

    @FXML
    public void initialize() {
        colModulo.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getModulo()));
        colNota.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNota()));
    }

    public void setUser(User user) {
        this.user = user;
        cargarModulos();
    }

    private void cargarModulos() {
        List<Modulo> mods = alumnoService.modulosDeAlumno(user.id());
        System.out.println("ALUM userId=" + user.id() + " mods=" + mods);

        cmbModulos.getItems().setAll(mods);
        if (!mods.isEmpty()) {
            cmbModulos.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void onCargarNotas() {
        Modulo m = cmbModulos.getValue();
        if (m == null) {
            alert(Alert.AlertType.WARNING, "Selecciona módulo", "Elige un módulo primero.");
            return;
        }
        List<GradeRow> filas = alumnoService.notasDeAlumnoEnModulo(user.id(), m.getId());
        tableNotas.setItems(FXCollections.observableArrayList(filas));
    }

    @FXML
    private void onVerTodos() {
        List<GradeRow> filas = alumnoService.todasLasNotasDeAlumno(user.id());
        tableNotas.setItems(FXCollections.observableArrayList(filas));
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