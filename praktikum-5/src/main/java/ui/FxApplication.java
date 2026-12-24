package ui;

import bank.PrivateBank;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class FxApplication extends Application {

    @Override
    public void start(Stage stage) {
        try {
            PrivateBank bank = new PrivateBank("Meine Bank", 0.05, 0.10, "accounts");
            FXMLLoader loader = new FXMLLoader(FxApplication.class.getResource("mainview.fxml"));
            Parent root = loader.load();

            MainViewController controller = loader.getController();
            controller.setContext(bank, stage, null);
            stage.setTitle("Bankverwaltung · Praktikum 5");
            stage.setScene(new Scene(root, 920, 600));
            stage.setMinWidth(700);
            stage.setMinHeight(450);
            stage.show();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setHeaderText("Die Bank konnte nicht gestartet werden.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
