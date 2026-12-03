# Banking System — OOS Practicums

Java coursework for Objektorientierte Softwareentwicklung (OOS).
Each practicum is an independent snapshot and is compiled separately.

| Project | Contents |
| --- | --- |
| [Praktikum 1](praktikum-1) | Payment and Transfer, constructors, accessors and console examples |
| [Praktikum 2](praktikum-2) | Abstract Transaction, CalculateBill, inheritance, calculations, equals and toString |
| [Praktikum 3](praktikum-3) | Bank interface, account management, exceptions, incoming/outgoing transfers and two balance implementations |

Praktikum 4 (JSON persistence with Gson and JUnit 5 tests) is planned and has not been implemented yet.

## Run

Requires JDK 17 or later. These three projects have no external dependencies.
From the repository root, choose one practicum (example: Praktikum 3):

```sh
mkdir -p out/praktikum-3
find praktikum-3/src -name '*.java' > out/praktikum-3/sources.txt
javac --release 17 -encoding UTF-8 -d out/praktikum-3 @out/praktikum-3/sources.txt
java -cp out/praktikum-3 Main
```

Replace `praktikum-3` with `praktikum-1` or `praktikum-2` to run another version.
Do not compile the three versions together: they contain classes with the same names.
In IntelliJ, open an individual practicum folder and mark `src` as its source root.

Praktikum 3 demonstrates balances of 930 and, after removing a withdrawal, 1150 for Adam,
and 475 for Eva. `Erwarteter Fehler` messages demonstrate deliberately triggered exceptions.
The alternative bank interprets transfer direction from the sender when calculating balances;
sorting and filtering use `calculate()` results as specified by the Bank interface.

## Documentation

Praktikum 2 and 3 include UML diagrams (`UML.svg`) and editable PlantUML sources (`UML.puml`).
The source files include Javadoc and study notes. Generated documentation, compiled classes
and local IDE settings are excluded from Git.

Amounts use `double` as required by the coursework; small floating-point representation
artifacts can appear in console output.
