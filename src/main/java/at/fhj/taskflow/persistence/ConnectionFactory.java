package at.fhj.taskflow.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public final class ConnectionFactory {

    private static final String DATABASE_URL = "jdbc:sqlite:database/taskflow.db";

    private ConnectionFactory() {
    }


    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DATABASE_URL);
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
