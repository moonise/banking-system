# Banking System — OOS Practicums

Java coursework for Objektorientierte Softwareentwicklung (OOS).
Each practicum is an independent snapshot and is compiled separately.

| Project | Contents |
| --- | --- |
| [Transaction basics](transaction-basics) | Payment and Transfer, constructors, accessors and console examples |
| [Transaction inheritance](transaction-inheritance) | Abstract Transaction, CalculateBill, inheritance, calculations, equals and toString |
| [Account management](account-management) | Bank interface, account management, exceptions, incoming/outgoing transfers and two balance implementations |
| [JSON persistence](json-persistence) | JSON persistence with Gson and JUnit 5 tests |
| [JavaFX banking app](javafx-banking-app) | JavaFX account and transaction management with FXML views |

Praktikum 4 and 5 are independent Maven projects based on the previous practicum.

## Run

Requires JDK 17 or later. Praktikum 1–3 have no external dependencies.
From the repository root, choose one practicum (example: Praktikum 3):

```sh
mkdir -p out/account-management
find account-management/src -name '*.java' > out/account-management/sources.txt
javac --release 17 -encoding UTF-8 -d out/account-management @out/account-management/sources.txt
java -cp out/account-management Main
```

Replace `account-management` with `transaction-basics` or `transaction-inheritance` to run another version.
Do not compile the different versions together: they contain classes with the same names.
In IntelliJ, open an individual practicum folder and mark `src` as its source root.

Praktikum 3 demonstrates balances of 930 and, after removing a withdrawal, 1150 for Adam,
and 475 for Eva. `Erwarteter Fehler` messages demonstrate deliberately triggered exceptions.
The alternative bank interprets transfer direction from the sender when calculating balances;
sorting and filtering use `calculate()` results as specified by the Bank interface.

For Praktikum 4 and 5, open the individual `pom.xml` as a Maven project.
Run the tests from the repository root:

```sh
mvn -f json-persistence/pom.xml test
mvn -f javafx-banking-app/pom.xml test
```

Start the JavaFX application from its project folder:

```sh
cd javafx-banking-app
mvn javafx:run
```

Account files are created locally in `accounts/` and are excluded from Git.

## Documentation

Praktikum 2 and 3 include UML diagrams (`UML.svg`) and editable PlantUML sources (`UML.puml`).
Praktikum 1–3 retain their existing source documentation. Praktikum 4 and 5 are
published without source comments or study notes. Generated documentation, compiled
classes and local IDE settings are excluded from Git.

Amounts use `double` as required by the coursework; small floating-point representation
artifacts can appear in console output.
