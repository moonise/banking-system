Praktikum 3 - Java 17

IntelliJ: src/Main.java ausführen. P2 liegt weiterhin separat in OOS_Praktikum2 2.

Aufgabe 1:
- Das vorgegebene Interface Bank bleibt unverändert.
- PrivateBank und PrivateBankAlt implementieren Bank mit den vier geforderten Attributen.
- Die Map wird bei der Attributdefinition erzeugt.
- Copy-Konstruktoren kopieren nur Name und die beiden Gebührensätze, keine Konten.
- equals vergleicht alle Attribute einschließlich Konten und Transaktionen.
- Payments erhalten beim Hinzufügen die Gebührensätze der Bank.
- Gleiche Transaktionen werden über List.contains / equals erkannt, auch nach Übernahme der Bankgebühren.
- PrivateBank summiert calculate(); für Transfers IncomingTransfer und OutgoingTransfer verwenden.
- PrivateBankAlt verwendet instanceof und einen Cast auf Transfer; der Absender entscheidet über das Vorzeichen.
- Sortierung und Filter beziehen sich gemäß Bank.java auf calculate(). Ein normaler Transfer liefert auch
  in PrivateBankAlt einen positiven calculate-Wert; sein kontobezogenes Vorzeichen wird dort nur im Saldo bestimmt.
- Bei Abfragen zu unbekannten Konten werden 0, false oder leere Listen zurückgegeben.
  Hinzufügen/Entfernen verwendet die im Interface festgelegten Exceptions.
- Ungültige Transferbeträge und Payment-Gebühren werfen TransactionAttributeException.
  Diese Exception ist unchecked (RuntimeException); die vier Konto-/Transaktions-Exceptions sind checked.
- addToList ist eine private Hilfsmethode, damit beide Hinzufügewege dieselben Prüfungen verwenden.
- Keine zusätzlichen Attribute, kein überschriebenes hashCode und keine zusätzlichen Bibliotheken im Projekt.

Aufgabe 2:
Javadoc im Quellcode und generierte Dokumentation in doc/index.html.
Die unveränderte Kursdatei Bank.java enthält bei containsTransaction keinen @return-Tag;
dadurch entsteht bei der Dokumentation eine Warnung.
Vorhandene Lernkommentare aus P2 bleiben erhalten.

Aufgabe 3:
Main testet die Bankoperationen direkt, ohne zusätzliche Test-Hilfsmethode.
Die P2-Tests bleiben im separaten P2-Projekt.
PrivateBank: Saldo Adam 930, nach Entfernen der Auszahlung 1150; Saldo Eva 475.
PrivateBankAlt: derselbe Saldo 1150 ohne die bereits entfernte Auszahlung.
Beide Varianten zeigen Hinzufügen, Abfragen, Sortieren, Filtern und Entfernen.
Die abschließenden try-catch-Blöcke demonstrieren alle fünf Exception-Typen.
"Erwarteter Fehler" bedeutet, dass der absichtliche Fehler abgefangen wurde.

Aufgabe 4:
UML.svg zeigt die erweiterten Klassenbeziehungen und Attribute/Methoden.
UML.puml ist die bearbeitbare PlantUML-Quelle.
