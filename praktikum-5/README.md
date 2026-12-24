# OOS Praktikum 5

JavaFX-Oberfläche auf Grundlage des letzten P4-Stands. P4 bleibt separat erhalten.

## Start in IntelliJ

1. Diesen Ordner oder seine `pom.xml` als Maven-Projekt öffnen.
2. Projekt-JDK 17 verwenden und Maven-Abhängigkeiten laden lassen.
3. Im Maven-Fenster unter **Plugins → javafx → javafx:run** starten.
   Alternativ im Projektordner: `mvn javafx:run`.

Der JavaFX-Einstiegspunkt ist `ui.FxApplication`, wie in der vorgegebenen P5-POM.
Die bisherige Konsolenklasse Main startet die grafische Oberfläche nicht.

## Aufgaben und Dateien

- `bank/Bank.java`: die zwei geforderten Methoden `deleteAccount` und `getAllAccounts`.
- `bank/PrivateBank.java`: Implementierung dieser Methoden. Löschen entfernt zuerst
  die Kontodatei und danach den Map-Eintrag.
- `ui/FxApplication.java`: lädt eine einzige PrivateBank mit dem relativen Ordner
  `accounts` und öffnet die Mainview.
- `ui/BaseController.java`: gemeinsame Bank, bestehendes Fenster, Datenaustausch,
  Fehler-Alerts, Löschbestätigung und Auswahl des rechts angeklickten Listenelements.
- `ui/MainViewController.java`: Konto erstellen, auswählen und nach Bestätigung löschen.
- `ui/AccountViewController.java`: Kontoname und Saldo, Transaktionsliste,
  Sortierung/Filter, Hinzufügen und Löschen mit Bestätigung.
- `src/main/resources/ui/mainview.fxml`: deklarative Kontenansicht mit ListView und Kontextmenü.
- `src/main/resources/ui/accountview.fxml`: deklarative Detailansicht mit ListView,
  Auswahl der vier Sortier-/Filteroptionen und Rücknavigation.

Die beiden Scenes verwenden dasselbe Fenster und dieselbe Bankinstanz.
Dialoge werden wie im Aufgabenblatt erlaubt ohne zusätzliche FXML-Datei erzeugt.
Benutzereingaben und Bank-/Dateifehler werden mit JavaFX-Alerts gemeldet.
Fehlende oder ungültige Eingaben werden verworfen.

## Bedienung

- **Neues Konto**: Name im modalen Dialog eingeben.
- Rechtsklick auf ein Konto: **Auswählen** oder **Löschen**.
- In der Accountview: **Neue Transaktion**, Anzeige auswählen, **Zurück**.
- Bei Payment: Datum, Betrag, Beschreibung und beide Gebühren angeben.
  Die bestehende Bankregel aus P3 übernimmt beim Hinzufügen die Bankgebühren.
- Bei Transfer: Datum, positiver Betrag, Beschreibung, Sender und Empfänger angeben.
  Das aktuelle Konto muss Sender oder Empfänger sein; die Richtung bestimmt der Code.
- Rechtsklick auf eine Transaktion: **Löschen**, danach bestätigen.

Die ListView zeigt die vorhandene toString-Darstellung der Transaktionen.
Saldo und Liste werden nach Änderungen neu geladen. JSON-Speicherung aus P4 bleibt aktiv.
Es werden keine Demo-Konten automatisch angelegt.

## Prüfung

`mvn test` führt die übernommenen P4-Tests sowie zwei kurze Tests der neuen
Bankmethoden aus. Die JavaFX-Bedienung wird zusätzlich direkt im Fenster geprüft.
