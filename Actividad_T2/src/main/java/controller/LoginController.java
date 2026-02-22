package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import services.AuthService;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbCargo;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        cmbCargo.getItems().setAll("PROFESOR", "ALUMNO");
        cmbCargo.getSelectionModel().selectFirst();
    }

    @FXML
    private void onSalir() {
        System.exit(0);
    }

    @FXML
    private void onLimpiar() {
        txtUsuario.clear();
        txtPassword.clear();
        cmbCargo.getSelectionModel().selectFirst();
        txtUsuario.requestFocus();
    }

    @FXML
    private void onEntrar() {
        String user = txtUsuario.getText().trim();
        String pass = txtPassword.getText();
        String role = cmbCargo.getValue();

        if (user.isEmpty() || pass.isEmpty()) {
            alert(Alert.AlertType.WARNING, "Faltan datos", "Introduce usuario y contraseña.");
            return;
        }

        User logged = authService.login(user, pass, role);

        if (logged != null) {
            alert(Alert.AlertType.INFORMATION, "Bienvenido", "Bienvenido/a " + logged.username());
            openNextWindow(logged);
        } else {
            alert(Alert.AlertType.ERROR, "Datos incorrectos", "Usuario/contraseña/cargo incorrectos.");
        }
    }

    private void openNextWindow(User logged) {
        try {
            Stage stage = (Stage) txtUsuario.getScene().getWindow();

            if ("PROFESOR".equalsIgnoreCase(logged.role())) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginProfesor.fxml"));
                Scene scene = new Scene(loader.load());

                ProfesorController c = loader.getController();
                c.setUser(logged);

                stage.setScene(scene);
                stage.setTitle("Ventana de profesor");
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginAlumno.fxml"));
                Scene scene = new Scene(loader.load());

                AlumnoController c = loader.getController();
                c.setUser(logged);

                stage.setScene(scene);
                stage.setTitle("Ventana de alumno");
            }
        } catch (Exception e) {
            e.printStackTrace();
            alert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana siguiente.");
        }
    }

    private void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}