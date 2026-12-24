package ui;

import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.ContextMenuEvent;

public class MainViewController extends BaseController {

    @FXML
    private ListView<String> accountList;

    @Override
    protected void refresh() {
        accountList.setItems(FXCollections.observableArrayList(bank.getAllAccounts()));
    }

    @FXML
    private void createAccount() {

        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(stage);
        dialog.setTitle("Neues Konto");
        dialog.setHeaderText("Konto erstellen");
        dialog.setContentText("Kontoname:");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;
        try {
            String name = result.get().trim();
            if (name.isEmpty() || name.contains("/") || name.contains("\\")
                    || name.equals(".") || name.equals("..")) {
                throw new IllegalArgumentException("Bitte einen gültigen Kontonamen ohne Pfadtrenner eingeben.");
            }

            bank.createAccount(name);
            refresh();
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML
    private void openAccount() {
        String selected = accountList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError(new IllegalArgumentException("Bitte zuerst ein Konto auswählen."));
            return;
        }
        try {

            showView("accountview.fxml", selected);
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML
    private void deleteAccount() {
        String selected = accountList.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!confirmDeletion("Konto „" + selected + "“ und alle zugehörigen Transaktionen löschen?")) return;
        try {
            bank.deleteAccount(selected);
            refresh();
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML
    private void selectAccount(ContextMenuEvent event) {
        selectClickedItem(event, accountList);
    }
}
