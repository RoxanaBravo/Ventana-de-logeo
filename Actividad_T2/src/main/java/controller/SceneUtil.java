package controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Control;
import javafx.stage.Stage;

public class SceneUtil {
    public static void goToLogin(Control anyControlInScene) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) anyControlInScene.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Ventana de inicio");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
