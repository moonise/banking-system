package ui;

import bank.IncomingTransfer;
import bank.OutgoingTransfer;
import bank.Payment;
import bank.Transaction;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.layout.GridPane;

public class AccountViewController extends BaseController {

    @FXML private Label accountName;

    @FXML private Label balanceLabel;

    @FXML private ListView<Transaction> transactionList;

    @FXML private ComboBox<String> displayMode;

    @FXML
    @Override
    protected void refresh() {
        if (bank == null) return;
        accountName.setText(account);

        balanceLabel.setText
                (String.format("Kontostand: %.2f €",
                        bank.getAccountBalance(account)));
        String mode = displayMode.getValue();
        List<Transaction> transactions;
        if ("Aufsteigend".equals(mode)) {
            transactions = bank.getTransactionsSorted(account, true);
        } else if ("Absteigend".equals(mode)) {
            transactions = bank.getTransactionsSorted(account, false);
        } else if ("Nur positive Beträge".equals(mode)) {
            transactions = bank.getTransactionsByType(account, true);
        } else if ("Nur negative Beträge".equals(mode)) {
            transactions = bank.getTransactionsByType(account, false);
        } else {
            transactions = bank.getTransactions(account);
        }

        transactionList.setItems(FXCollections.observableArrayList(transactions));
    }

    @FXML
    private void back() {
        try {
            showView("mainview.fxml", null);
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML
    private void deleteTransaction() {

        Transaction selected = transactionList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!confirmDeletion("Diese Transaktion wirklich löschen?\n\n" + selected)) return;
        try {
            bank.removeTransaction(account, selected);
            refresh();
        } catch (Exception e) {
            showError(e);
        }
    }

    @FXML
    private void selectTransaction(ContextMenuEvent event) {
        selectClickedItem(event, transactionList);
    }

    @FXML
    private void createTransaction() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Neue Transaktion");
        dialog.setHeaderText("Transaktion für „" + account + "“");

        dialog.getDialogPane().getButtonTypes().
                addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Payment", "Transfer"));
        type.setValue("Payment");
        TextField date = new TextField();
        date.setPromptText("TT.MM.JJJJ");
        TextField amount = new TextField();
        amount.setPromptText("z. B. 100 oder -50 bei Auszahlung");
        TextField description = new TextField();
        TextField incomingInterest = new TextField();
        incomingInterest.setPromptText("0 bis 1");
        TextField outgoingInterest = new TextField();
        outgoingInterest.setPromptText("0 bis 1");
        TextField sender = new TextField();
        TextField recipient = new TextField();
        sender.setDisable(true);
        recipient.setDisable(true);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.setPadding(new Insets(10));
        fields.addRow(0, new Label("Typ"), type);
        fields.addRow(1, new Label("Datum"), date);
        fields.addRow(2, new Label("Betrag"), amount);
        fields.addRow(3, new Label("Beschreibung"), description);
        fields.addRow(4, new Label("Einzahlungsgebühr"), incomingInterest);
        fields.addRow(5, new Label("Auszahlungsgebühr"), outgoingInterest);
        fields.addRow(6, new Label("Sender"), sender);
        fields.addRow(7, new Label("Empfänger"), recipient);
        dialog.getDialogPane().setContent(fields);

        type.setOnAction(event -> {
            boolean payment = "Payment".equals(type.getValue());
            incomingInterest.setDisable(!payment);
            outgoingInterest.setDisable(!payment);
            sender.setDisable(payment);
            recipient.setDisable(payment);
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            String dateText = required(date, "Datum");
            try {
                LocalDate.parse(dateText, DateTimeFormatter.ofPattern("dd.MM.uuuu")
                        .withResolverStyle(ResolverStyle.STRICT));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Bitte ein gültiges Datum im Format TT.MM.JJJJ eingeben.");
            }
            double value = number(amount, "Betrag");
            String text = required(description, "Beschreibung");
            Transaction transaction;
            if ("Payment".equals(type.getValue())) {
                transaction = new Payment(dateText, value, text,
                        number(incomingInterest, "Einzahlungsgebühr"),
                        number(outgoingInterest, "Auszahlungsgebühr"));
            } else {
                String from = required(sender, "Sender");
                String to = required(recipient, "Empfänger");
                if (from.equals(to) || (!from.equals(account) && !to.equals(account))) {
                    throw new IllegalArgumentException("Das aktuelle Konto muss entweder Sender oder Empfänger sein.");
                }

                if (from.equals(account)) {

                    transaction = new OutgoingTransfer(dateText, value, text, from, to);
                } else {
                    transaction = new IncomingTransfer(dateText, value, text, from, to);
                }
            }

            bank.addTransaction(account, transaction);
            refresh();
        } catch (Exception e) {
            showError(e);
        }
    }

    private String required(TextField field, String name) {
        String value = field.getText().trim();
        if (value.isEmpty()) throw new IllegalArgumentException(name + " muss angegeben werden.");

        return value;
    }

    private double number(TextField field, String name) {
        String value = required(field, name);
        try {
            double result = Double.parseDouble(value.replace(',', '.'));
            if (!Double.isFinite(result)) throw new NumberFormatException();
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " muss eine gültige, endliche Zahl sein.");
        }
    }
}
