package ui;

import bank.PrivateBank;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.ContextMenuEvent;
import javafx.stage.Stage;

public abstract class BaseController {

    protected PrivateBank bank;

    protected Stage stage;

    protected String account;

    public void setContext(PrivateBank bank, Stage stage, String account) {
        this.bank = bank;
        this.stage = stage;
        this.account = account;
        refresh();
    }

    protected abstract void refresh();

    protected void showView(String view, String selectedAccount) throws IOException {

        FXMLLoader loader =
                new FXMLLoader(BaseController.class.getResource(view));

        Parent root = loader.load();
        BaseController controller = loader.getController();

        controller.setContext(bank, stage, selectedAccount);

        stage.setScene(new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight()));
    }

    protected void showError(Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle("Fehler");
        alert.setHeaderText("Die Aktion konnte nicht ausgeführt werden.");
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

    protected boolean confirmDeletion(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.initOwner(stage);
        alert.setTitle("Löschen bestätigen");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    protected void selectClickedItem(ContextMenuEvent event, ListView<?> list) {
        Node node = (Node) event.getTarget();
        while (node != null && !(node instanceof ListCell)) {
            node = node.getParent();
        }
        if (node instanceof ListCell<?> cell && !cell.isEmpty()) {
            list.getSelectionModel().select(cell.getIndex());
        } else {
            list.getSelectionModel().clearSelection();
            event.consume();
        }
    }
}
