import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GenericDAO<T> {

    private final RowMapper<T> rowMapper;

    public GenericDAO(RowMapper<T> rowMapper) {
        this.rowMapper = rowMapper;
    }

    // Fetch multiple records
    public List<T> executeQuery(String sql, Object... params)
            throws SQLException {

        List<T> results = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(rowMapper.mapRow(rs));
                }
            }
        }

        return results;
    }

    // Insert, update or delete records
    public int executeUpdate(String sql, Object... params)
            throws SQLException {

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            return ps.executeUpdate();
        }
    }
}
