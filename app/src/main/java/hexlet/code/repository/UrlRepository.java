package hexlet.code.repository;

import hexlet.code.model.Url;

import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.SQLException;

public class UrlRepository extends BaseRepository {

    public void save(Url url) throws SQLException {
        var sql = "INSERT INTO urls (name, created_at) VALUES (?, ?)";
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, url.getName());
            stmt.setTimestamp(2, Timestamp.from(Instant.now()));
            stmt.executeUpdate();

            try (var keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    url.setId(keys.getLong(1));
                }
            }
        }
    }

    public Optional<Url> findByName(String name) throws SQLException {
        var sql = "SELECT * FROM urls WHERE name = ?";
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toUrl(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Url> findById(Long id) throws SQLException {
        var sql = "SELECT * FROM urls WHERE id = ?";
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toUrl(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Url> findAll() throws SQLException {
        var sql = "SELECT * FROM urls ORDER BY created_at DESC";
        var result = new ArrayList<Url>();
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql);
             var rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(toUrl(rs));
            }
        }
        return result;
    }

    private Url toUrl (java.sql.ResultSet rs) throws SQLException {
        var url = new Url(rs.getString("name"));
        url.setId(rs.getLong("id"));
        url.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        return url;
    }
}

