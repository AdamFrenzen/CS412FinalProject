package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class SqlRunner {
    interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    private final Connection connection;

    SqlRunner(Connection connection) {
        this.connection = connection;
    }

    int update(String text, Object... parameters) {
        try (PreparedStatement statement = prepare(text, parameters)) {
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not run: " + text, e);
        }
    }

    <T> List<T> query(String text, RowMapper<T> mapper, Object... parameters) {
        try (PreparedStatement statement = prepare(text, parameters)) {
            ResultSet rows = statement.executeQuery();
            List<T> results = new ArrayList<>();
            while (rows.next()) {
                results.add(mapper.map(rows));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Could not run: " + text, e);
        }
    }

    private PreparedStatement prepare(String text, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(text);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        return statement;
    }
}
