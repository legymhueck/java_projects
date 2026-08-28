# Snake

Ein klassisches Snake-Spiel, implementiert in Java mit JavaFX – entwickelt als Unterrichtsprojekt.

![Logo](../assets/logo.png)

## Spielprinzip

Die Schlange bewegt sich kontinuierlich über das Spielfeld. Mit den Pfeiltasten wird sie gelenkt. Ziel ist es, möglichst viele Äpfel zu fressen, ohne gegen die Wand oder den eigenen Körper zu stoßen. Mit jedem gefressenen Apfel wächst die Schlange um ein Segment. Alle 5 Äpfel erhöht sich die Geschwindigkeit.

## Steuerung

| Taste                 | Aktion                       |
|-----------------------|------------------------------|
| `←` `→` `↑` `↓`       | Richtung wechseln            |
| `Leertaste` / `Enter` | Neues Spiel (nach Game Over) |

## Starten

Das Projekt benötigt **Java 21+** und **JavaFX**.

In VS Code genügt es, `Main.java` zu öffnen und über *Run* zu starten. Die benötigten JavaFX-Bibliotheken werden automatisch aus dem `lib/`-Ordner eingebunden.

## Projektstruktur

```txt
src/
└── de/micleh/snake/
    ├── Main.java        – Einstiegspunkt, JavaFX-Anwendung, Spielschleife
    ├── Snake.java       – Spiellogik der Schlange (Bewegung, Kollision)
    ├── SnakePart.java   – Ein einzelnes Segment der Schlange (Record)
    ├── Apple.java       – Der Apfel, den die Schlange fressen soll (Record)
    └── Direction.java   – Enum für die vier Bewegungsrichtungen
```

## Verwendete Konzepte

- **Objektorientierung** – Klassen, Kapselung
- **Enums** – Typsichere Darstellung der Richtungen (`Direction`)
- **Records** – Unveränderliche Datenhaltung (`SnakePart`, `Apple`)
- **Collections** – `List<SnakePart>` für den Schlangenkörper
- **JavaFX** – Canvas-basierte Grafik, Tastatureingabe, `Timeline`-Animationsschleife

## Technologien

- Java 21
- JavaFX (Grafik & Eingabe)
- VS Code mit dem Java Extension Pack
