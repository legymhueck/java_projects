# Minesweeper

Dieses Projekt ist ein einfaches Minesweeper-Spiel, das als Schulprojekt mit Java und JavaFX umgesetzt wurde. Beim Start können Spielfeldgröße und Bombenanteil festgelegt werden. Anschließend wird ein zufälliges Minenfeld erzeugt, das wie im klassischen Minesweeper per linker und rechter Maustaste gespielt wird.

![Logo](../assets/logo.png)

## Projektidee

Ziel des Projekts ist es, die Grundlagen von Java, objektorientierter Programmierung, Ereignisverarbeitung und grafischen Benutzeroberflächen mit JavaFX praktisch anzuwenden.

Das Programm besteht aus zwei Teilen:

- einem Startfenster für die Spieleinstellungen
- dem eigentlichen Spielfeld mit anklickbaren Feldern

## Funktionen

- Eingabe der Spielfeldbreite in Pixeln
- Eingabe der Spielfeldhöhe in Pixeln
- Eingabe des Bombenanteils in Prozent
- Zufällige Generierung eines neuen Spielfelds
- Linksklick zum Öffnen eines Feldes
- Rechtsklick zum Setzen oder Entfernen einer Flagge
- Automatisches Öffnen benachbarter Felder bei leeren Feldern
- Meldung bei Sieg oder Niederlage
- Auswahl zwischen neuem Spiel und Beenden nach Spielende

## Spielregeln

Minesweeper ist ein Logikspiel, bei dem versteckte Minen auf einem Spielfeld verteilt sind.

- Jedes Feld kann entweder leer sein oder eine Mine enthalten.
- Mit der linken Maustaste wird ein Feld geöffnet.
- Wird eine Mine geöffnet, ist das Spiel verloren.
- Wird ein leeres Feld geöffnet, zeigt das Feld an, wie viele Minen sich in den acht Nachbarfeldern befinden.
- Hat ein Feld keine benachbarten Minen, werden angrenzende Felder automatisch mit geöffnet.
- Mit der rechten Maustaste kann ein Feld als vermutete Mine markiert werden.
- Das Spiel ist gewonnen, wenn alle Felder ohne Mine geöffnet wurden.

## Bedienung

Nach dem Start des Programms erscheint zuerst ein Einstellungsfenster.

- Bombenanteil: Wert zwischen 0 und 100
- Breite: Breite des Spielfelds in Pixeln
- Höhe: Höhe des Spielfelds in Pixeln

Hinweis:
Breite und Höhe müssen jeweils mindestens 40 Pixel groß und ein Vielfaches von 40 sein, da ein Feld im Spiel 40 x 40 Pixel misst.

## Technische Umsetzung

- Programmiersprache: Java
- GUI-Framework: JavaFX
- Oberfläche des Startfensters: FXML
- Aufbau des Projekts: einfache Klassenstruktur ohne Build-Tool wie Maven oder Gradle

Wichtige Klassen im Projekt:

- `de.micleh.minesweeper.MinesweeperApp`: Startet die JavaFX-Anwendung und lädt die FXML-Oberfläche.
- `de.micleh.minesweeper.Controller`: Liest die Eingaben aus dem Startfenster und startet das Spiel.
- `de.micleh.minesweeper.Minesweeper`: Verwaltet Spielfeld, Minenverteilung und Spielablauf.
- `de.micleh.minesweeper.Tile`: Repräsentiert ein einzelnes Feld auf dem Spielfeld.

## Projektstruktur

- `src/de/micleh/minesweeper`: Java-Quellcode
- `src/Scene.fxml`: Oberfläche des Startfensters
- `src/images`: Bilder für Mine und Flagge
- `bin`: kompilierte Klassen und kopierte Ressourcen
- `.vscode`: Konfiguration für Visual Studio Code

## Voraussetzungen

Zum Ausführen des Projekts wird eine funktionierende Java- und JavaFX-Umgebung benötigt.

Empfohlen:

- JDK 21 oder neuer
- aktuelle JavaFX-Version
- Visual Studio Code mit Java-Erweiterungen

Für neuere Java-Versionen kann beim Start ein Hinweis zu nativen Zugriffen von JavaFX erscheinen. In diesem Projekt ist dafür bereits eine VS-Code-Startkonfiguration vorbereitet.

## Projekt starten

### In Visual Studio Code

Das Projekt kann direkt in Visual Studio Code gestartet werden, zum Beispiel über die Konfiguration `Launch MinesweeperApp`.

### Manuell kompilieren und starten

Beispiel für das Kompilieren der Java-Dateien:

```powershell
javac -d bin src\de\micleh\minesweeper\*.java
Copy-Item src\Scene.fxml bin\Scene.fxml -Force
```

Danach kann die Anwendung mit der Hauptklasse `de.micleh.minesweeper.MinesweeperApp` gestartet werden. Je nach lokaler JavaFX-Installation kann zusätzlich eine JavaFX-Konfiguration oder ein passender VM-Parameter nötig sein.

## Mögliche Erweiterungen

- Timer für die Spieldauer
- Anzeige der gesetzten Flaggen
- Schwierigkeitsstufen
- zufällige sichere erste Aktion ohne Mine
- Highscore-System
- moderneres Layout des Startfensters

## Autorenschaft

MicLeh: Umsetzung eines Minesweeper-Spiels mit JavaFX.
