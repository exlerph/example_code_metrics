# Petri-Netz-Simulator

Eine kleine Java-Anwendung, die Petri-Netze nebenläufig simuliert und das Markenspiel auf der Konsole und in einem Swing-Fenster anzeigt.

## Petri-Netze

Ein Petri-Netz ist hier ein gerichteter Graph aus Stellen (engl. *places*) und Transitionen (engl. *transitions*). Jede Stelle enthält eine beliebige, nicht negative Anzahl von Marken (*tokens*). Eine Transition kann schalten (feuern), wenn jede ihrer eingehenden Stellen mindestens eine Marke enthält. Beim Schalten entfernt sie aus jeder eingehenden Stelle eine Marke und legt in jede ausgehende Stelle eine Marke.

Konkurrieren zwei Transitionen um dieselben Marken, kann nur eine von ihnen schalten. Welche das ist, legt das Petri-Netz nicht fest.

Im Simulator läuft jede Transition in einem eigenen Thread. Sie wartet, bis alle eingehenden Stellen belegt sind, sperrt diese Stellen und schaltet dann. Stellen und Transitionen melden Zustandsänderungen über das Observer-Muster an Konsole und GUI.

## Aufbau

| Paket | Inhalt |
|---|---|
| `ase.petrinet` | `Main`: erzeugt ein Beispielnetz und startet die Simulation |
| `ase.petrinet.model` | Modell: `PetriNet`, `Place`, `Transition` |
| `ase.petrinet.model.events` | Ereignisse, die Stellen und Transitionen versenden |
| `ase.petrinet.gui` | Swing-Oberfläche |
| `ase.petrinet.xml` | Laden von Petri-Netzen aus XML-Dateien (Schema in `src/main/resources/ase/petrinet/xml/petri.xsd`) |

## Bauen und Starten

Voraussetzungen: JDK 21 oder neuer und Maven.

```sh
mvn package
java -jar target/petrinet-1.0-SNAPSHOT.jar
```

Die Simulation läuft, bis das Fenster geschlossen wird. Ohne grafische Oberfläche (z. B. in einem Container ohne Display) startet das Programm nicht.
