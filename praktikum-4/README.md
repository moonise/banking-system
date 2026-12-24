# OOS Praktikum 4

Java 17 und Maven; Weiterführung des letzten P3-Stands.

## In IntelliJ öffnen

1. `pom.xml` als Projekt öffnen (Open as Project).
2. Projekt-JDK 17 verwenden und Maven-Abhängigkeiten laden lassen.
3. Unter `src/test/java/bank` die drei Testklassen auswählen und ausführen.
4. Für Coverage dieselben Testklassen mit **Run with Coverage** ausführen.

Alternativ im Projektordner: `mvn test`.
Mit `mvn verify` werden Tests und der JaCoCo-Bericht aus der bereitgestellten
VS-Code-POM ausgeführt. Bericht: `target/site/jacoco/index.html`.

## Dateien und Aufgaben

- `pom.xml`: bereitgestellte Gson-/JUnit-Abhängigkeiten und Coverage-Plugin.
- `src/main/java/bank/PrivateBank.java`: neuer konfigurierbarer Speicherordner
  `directoryName`; `readAccounts()` beim Erzeugen der Bank; `writeAccount()` nach
  Kontoerstellung sowie Hinzufügen/Entfernen einer Transaktion.
- `src/main/java/bank/TransactionAdapter.java`: die geforderten Interfaces
  `JsonSerializer<Transaction>` und `JsonDeserializer<Transaction>`; Format
  `CLASSNAME` / `INSTANCE` für Payment, IncomingTransfer und OutgoingTransfer.
- `src/main/java/bank/Bank.java`: IOException bei den schreibenden Operationen.
- `src/test/java/bank/PaymentTest.java`: die geforderten Payment-Tests.
- `src/test/java/bank/TransferTest.java`: die geforderten Transfer-Tests;
  IncomingTransfer/OutgoingTransfer werden hier nur bei calculate geprüft.
- `src/test/java/bank/PrivateBankTest.java`: Bankmethoden, Fehlerfälle und Persistierung.
  Jeder Test erhält in `@BeforeEach` einen eigenen temporären Ordner.
  `@AfterEach` entfernt die Dateien und den Ordner wieder.
- `src/test/resources/PersistenceSample.json`: unveränderte Aufgaben-Vorlage als Testdaten.

Die Testklassen verwenden `@BeforeEach`, passende parametrisierte Tests mit
`@ValueSource` sowie `assertThrows` und `assertDoesNotThrow` mit Lambdas.
PaymentTest und TransferTest erzeugen keine Dateien; Dateiaufräumen ist deshalb
nur in PrivateBankTest erforderlich.

## Speicherung

Jedes Konto erhält eine Datei `<Kontoname>.json` im angegebenen Ordner.
Eine neue Bank mit demselben Ordner lädt diese Konten automatisch.
Beim Lesen bleiben gespeicherte Payment-Gebühren erhalten.
Der Bank-Copy-Konstruktor übernimmt den Speicherordner und lädt dessen Konten.
`equals` und `toString` berücksichtigen auch `directoryName`.

Beim Schreiben wird erst eine temporäre Datei vollständig erstellt und dann die
Kontodatei ersetzt. Bei einer IOException während einer Kontoänderung wird die
Map auf den vorherigen Stand zurückgesetzt, damit kein ungespeicherter Stand
zurückbleibt.

`Main` lädt den relativen Ordner `accounts` und zeigt die Bank sowie Adams
Transaktionen und Saldo. Ohne gespeicherte Konten ist die Liste leer und der
Saldo 0; die Funktionstests werden mit JUnit ausgeführt, nicht mit Main.

PrivateBankAlt gehört zur zweiten Variante von P3 und wird in P4 nicht weitergeführt.
P3 bleibt als separater Projektstand erhalten.
