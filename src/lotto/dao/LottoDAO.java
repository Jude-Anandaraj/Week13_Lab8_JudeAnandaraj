package lotto.dao;

import lotto.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LottoDAO {

    // Saves one draw in the lotto_results table
    public void saveDraw(int min, int max, int quantity, String result) throws SQLException {
        String sql = "INSERT INTO lotto_results (minimum_number, maximum_number, quantity, generated_numbers) "
                + "VALUES (?, ?, ?, ?)";

        // try-with-resources closes the connection and statement automatically
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, min);
            statement.setInt(2, max);
            statement.setInt(3, quantity);
            statement.setString(4, result);
            statement.executeUpdate();
        }
    }
}
