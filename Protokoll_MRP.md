# Entwicklungsprotokoll -- Media Ratings Platform (MRP)

**GitHub:** <https://github.com/arjonaochoalia/Media-Ratings-Platform>

## 1. Projektaufbau

Zuerst wurde ein neues Java-Projekt in IntelliJ erstellt und die
Package-Struktur angelegt.

Die Klassen wurden nach ihren Aufgaben aufgeteilt (*Separation of
Concerns*):

-   **server:** Verarbeitung der HTTP-Anfragen und Rückgabe der
    Antworten
-   **service:** Geschäftslogik und Überprüfung von Eingaben
-   **repository:** Datenbankzugriffe wie Speichern, Suchen,
    Aktualisieren und Löschen
-   **database:** Verbindung zur PostgreSQL-Datenbank
-   **model:** Datenklassen wie `User`, `MediaEntry` und `Rating`
-   **dto:** Daten, die zwischen Client und Server übertragen werden

## 2. Datenbank und Docker

Für die Datenbank wurde PostgreSQL mit Docker eingerichtet. Dafür wurden
eine `docker-compose.yaml`-Datei und ein SQL-Schema erstellt. Die
Verbindung von Java zur Datenbank erfolgt über JDBC und die Klasse
`DatabaseConnection`.

Die Zugangsdaten werden über Umgebungsvariablen bereitgestellt.

**Probleme:**

-   Beim Starten des Containers war der Port `5432` bereits belegt. Der
    andere laufende Container wurde gestoppt.
-   Die Volume-Konfiguration musste angepasst werden. Danach konnte der
    PostgreSQL-Container erfolgreich gestartet werden.

## 3. Benutzerverwaltung und Authentifizierung

Zuerst wurden die Klassen `User` und `UserRepo` erstellt. Danach wurde
der `UserService` für die Registrierung und Anmeldung implementiert.

Passwörter werden mit BCrypt gehasht und nicht im Klartext in der
Datenbank gespeichert.

Zusätzlich wurde eine tokenbasierte Authentifizierung umgesetzt. Nach
erfolgreicher Registrierung oder Anmeldung erhält der Benutzer einen
Token. Dieser wird bei geschützten Anfragen im `Authorization`-Header
mitgeschickt. In der Datenbank wird nur der Hash des Tokens gespeichert.

Für die Übertragung der Daten wurden die DTO-Klassen `AuthRequest` und
`AuthResponse` erstellt. Jackson wird für die Verarbeitung von JSON
verwendet.

## 4. Medienverwaltung

Für die Medienverwaltung wurden die Klassen `MediaEntry` und `MediaType`
sowie das `MediaRepo` und der `MediaService` erstellt.

Die Medien können erstellt, abgerufen, aktualisiert und gelöscht werden.
Dafür wurden folgende REST-Endpunkte umgesetzt:

  Methode   Endpoint        Funktion
  --------- --------------- --------------------------
  POST      `/media`        Medium erstellen
  GET       `/media`        Alle Medien abrufen
  GET       `/media/{id}`   Einzelnes Medium abrufen
  PUT       `/media/{id}`   Medium aktualisieren
  DELETE    `/media/{id}`   Medium löschen

Das Erstellen, Aktualisieren und Löschen erfordert einen gültigen Token.
Außerdem können Benutzer nur ihre eigenen Medieneinträge bearbeiten und
löschen.

## 5. Probleme während der Entwicklung

-   **Postman konnte `localhost` nicht erreichen:** Zuerst wurde der
    Cloud Agent verwendet. Nach der Installation des Postman Desktop
    Agents funktionierten die lokalen Anfragen.
-   **Fehler bei der Passwortüberprüfung:** Ein älterer Testbenutzer
    hatte einen ungültigen Passwort-Hash. Nach dem Entfernen des
    fehlerhaften Datensatzes und einer erneuten Registrierung
    funktionierte die Überprüfung mit BCrypt.
-   **Token wurde nicht erkannt:** Der Bearer-Token war in Postman
    zunächst nicht richtig eingestellt. Nach der Auswahl der
    Bearer-Token-Authentifizierung funktionierten die geschützten
    Anfragen.

## 6. Tests

Die bisher implementierten Funktionen wurden mit Postman manuell
getestet. Dabei wurden insbesondere Registrierung, Login,
Token-Erstellung sowie die CRUD-Endpunkte für Medien überprüft. Auch die
Zugriffsbeschränkung beim Bearbeiten und Löschen fremder Medieneinträge
wurde getestet.

## 7. Zeitaufwand

Der bisherige Zeitaufwand für die Midterm-Implementierung beträgt
ungefähr **20 Stunden**.
