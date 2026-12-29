# Widget

## Android-App (APK)

- Fertiges APK: **`WetterWidget.apk`** – natives Homescreen-Widget im Dark Design (ca. 4×2 Apps).
- Wetterdaten: [Open-Meteo](https://open-meteo.com/) – kostenlos, ohne API-Key.

### Installation auf dem Android-Smartphone

1. `WetterWidget.apk` auf das Handy übertragen.
2. Auf dem Handy: **Einstellungen → Apps → Besonderer App-Zugriff → Unbekannte Apps installieren**
   → für den verwendeten Browser/Dateimanager erlauben.
3. Die APK-Datei öffnen und **Installieren** tippen.
4. Zum Hinzufügen des Widgets: **Homescreen lang drücken → Widgets → „Wetter-Widget"**
   auswählen und an die gewünschte Position ziehen.
5. Stadt ändern: App **Wetter-Widget** öffnen, Stadt eingeben, **Speichern**.

Das Widget aktualisiert sich etwa alle 30 Minuten und bei Änderungen der Stadt.

## Web-Version

Dunkles Wetter-Widget als Web-App (HTML/CSS/JS, keine Bibliotheken).
Wetterdaten und Ortssuche: [Open-Meteo](https://open-meteo.com/) – kostenlos, ohne API-Key.

### Lokale Ansicht

`index.html` im Browser öffnen. Für Standortzugriff und Installation als App
sollte die Seite über HTTPS laufen (z. B. GitHub Pages).

### Auf dem Home-Bildschirm

1. GitHub Pages aktivieren: Repo-Einstellungen → Pages → *Deploy from a branch*
   → Branch und Ordner `/ (root)` wählen.
2. Die Pages-URL auf dem Handy öffnen.
3. Browser-Menü → **Zum Startbildschirm / Home-Bildschirm hinzufügen**.

Hinweis: Es entsteht ein Icon/Shortcut auf dem Home-Bildschirm, kein natives
System-Widget im App-Raster.
