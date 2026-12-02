package at.liaarjona.mrp.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        //Connection ist die Verbindung zur Datenbank
        //static damit wir nicht zuerst ein Objekt der Klasse erstellen müssen sondern die Methode direkt aufrufen können
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || user == null || password == null) {
            throw new IllegalStateException(
                    "Database environment variables are missing!"
            );
        }

        return DriverManager.getConnection(url, user, password);
        //DriverManager verbindet mithilfe des JDBC-Treibers
    }
}
