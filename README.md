# Donut Finance HUD (Minecraft Java 26.2, Fabric, nur Client)

Kleine Leiste oben links: `Heute: +1.2M` (gruen) oder `Heute: -300K` (rot).
Mit `/fin` klappt das Menue auf, mit Klick auf die Leiste oben wieder zu.
Vier Bereiche, jeder einzeln aufklappbar: Gekauft, Verkauft, Bezahlt, Erhalten.
Alles wird sofort gebucht, sobald die Chat-Nachricht ankommt. Neuer Tag = Bilanz startet bei 0
(alte Tage bleiben in `config/donut-finance-hud/DATUM.json`).

## Bauen
Voraussetzung: Java 25 und Gradle 9.5.1.

    gradle wrapper --gradle-version 9.5.1
    ./gradlew build

Fertige Datei: `build/libs/donut-finance-hud-1.0.0.jar`
In `.minecraft/mods` legen, dazu Fabric Loader 0.19.3+ und Fabric API fuer 26.2.

## Befehle
- `/fin`        Menue oeffnen
- `/fin reload` Erkennungsmuster neu laden
- `/fin debug`  nicht erkannte Nachrichten mit `$` in `logs/latest.log` schreiben
- `/fin reset`  heutige Eintraege loeschen

## Erkennung anpassen (wichtig)
Die Chat-Texte von DonutSMP sind nur geraten. Datei `config/donut-finance-hud-patterns.json`:
je Eintrag `type` (BOUGHT, SOLD, PAID, RECEIVED) und `regex` mit den Gruppen
`amount` (Pflicht), `who`, `item`. Ablauf: `/fin debug`, etwas kaufen/zahlen,
echte Zeile aus `logs/latest.log` kopieren, Muster anpassen, `/fin reload`.

## Auf Modrinth
Projekt anlegen (Typ Mod, nur Client), Jar hochladen, Loader Fabric, Version 26.2,
Abhaengigkeit Fabric API (erforderlich).
