package at.fhj.taskflow.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class ConnectionFactoryTest {

    @Test
    void getConnectionReturnsOpenSqliteConnectionWithForeignKeysEnabled() throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection()) {
            assertNotNull(connection);
            assertFalse(connection.isClosed());

            try (var statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("PRAGMA foreign_keys")) {
                assertTrue(resultSet.next());
                assertEquals(1, resultSet.getInt(1));
            }
        }
    }

    @Test
    void constructorIsNotAccessible() throws NoSuchMethodException {
        Constructor<ConnectionFactory> constructor =
                ConnectionFactory.class.getDeclaredConstructor();
        assertFalse(constructor.isAccessible());
    }
}
