package com.h.asefi.imdb_dataset_api.infrastructure.persistence.jdbc;

import com.h.asefi.imdb_dataset_api.domain.repository.DatasetWriteRepository;
import com.h.asefi.imdb_dataset_api.infrastructure.importer.TsvFileReader;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Repository
public class JdbcDatasetWriteRepository implements DatasetWriteRepository {

    private static final Set<String> RELEVANT_PRINCIPAL_CATEGORIES = Set.of("actor", "actress");

    private final JdbcTemplate jdbcTemplate;

    public JdbcDatasetWriteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void clearAll() {
        jdbcTemplate.update("DELETE FROM title_ratings");
        jdbcTemplate.update("DELETE FROM title_principals");
        jdbcTemplate.update("DELETE FROM title_writers");
        jdbcTemplate.update("DELETE FROM title_directors");
        jdbcTemplate.update("DELETE FROM title_genres");
        jdbcTemplate.update("DELETE FROM titles");
        jdbcTemplate.update("DELETE FROM names");
    }

    @Override
    @Transactional
    public long insertNames(List<String[]> rows) {
        String sql = "INSERT INTO names(nconst, primary_name, birth_year, death_year) VALUES (?,?,?,?)";
        int[] results = jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String[] r = rows.get(i);
                ps.setString(1, r[0]);
                ps.setString(2, TsvFileReader.isNull(r[1]) ? null : r[1]);
                setNullableInt(ps, 3, TsvFileReader.parseIntOrNull(r[2]));
                setNullableInt(ps, 4, TsvFileReader.parseIntOrNull(r[3]));
            }

            @Override
            public int getBatchSize() {
                return rows.size();
            }
        });
        return sum(results);
    }

    @Override
    @Transactional
    public long insertTitlesAndGenres(List<String[]> rows) {
        String titleSql = "INSERT INTO titles(tconst, title_type, primary_title, original_title, is_adult, " +
                "start_year, end_year, runtime_minutes) VALUES (?,?,?,?,?,?,?,?)";
        int[] results = jdbcTemplate.batchUpdate(titleSql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String[] r = rows.get(i);
                ps.setString(1, r[0]);
                ps.setString(2, TsvFileReader.isNull(r[1]) ? null : r[1]);
                ps.setString(3, TsvFileReader.isNull(r[2]) ? null : r[2]);
                ps.setString(4, TsvFileReader.isNull(r[3]) ? null : r[3]);
                ps.setBoolean(5, "1".equals(r[4]));
                setNullableInt(ps, 6, TsvFileReader.parseIntOrNull(r[5]));
                setNullableInt(ps, 7, TsvFileReader.parseIntOrNull(r[6]));
                setNullableInt(ps, 8, TsvFileReader.parseIntOrNull(r[7]));
            }

            @Override
            public int getBatchSize() {
                return rows.size();
            }
        });

        List<Object[]> genreRows = new ArrayList<>();
        for (String[] r : rows) {
            if (r.length > 8 && !TsvFileReader.isNull(r[8])) {
                for (String genre : r[8].split(",")) {
                    if (!genre.isBlank()) {
                        genreRows.add(new Object[]{r[0], genre.trim()});
                    }
                }
            }
        }
        if (!genreRows.isEmpty()) {
            jdbcTemplate.batchUpdate("INSERT INTO title_genres(tconst, genre) VALUES (?,?)", genreRows);
        }
        return sum(results);
    }

    @Override
    @Transactional
    public long insertCrew(List<String[]> rows) {
        List<Object[]> directorRows = new ArrayList<>();
        List<Object[]> writerRows = new ArrayList<>();
        for (String[] r : rows) {
            String tconst = r[0];
            if (r.length > 1 && !TsvFileReader.isNull(r[1])) {
                for (String nconst : r[1].split(",")) {
                    if (!nconst.isBlank()) directorRows.add(new Object[]{tconst, nconst.trim()});
                }
            }
            if (r.length > 2 && !TsvFileReader.isNull(r[2])) {
                for (String nconst : r[2].split(",")) {
                    if (!nconst.isBlank()) writerRows.add(new Object[]{tconst, nconst.trim()});
                }
            }
        }
        if (!directorRows.isEmpty()) {
            jdbcTemplate.batchUpdate("INSERT INTO title_directors(tconst, nconst) VALUES (?,?)", directorRows);
        }
        if (!writerRows.isEmpty()) {
            jdbcTemplate.batchUpdate("INSERT INTO title_writers(tconst, nconst) VALUES (?,?)", writerRows);
        }
        return rows.size();
    }

    @Override
    @Transactional
    public long insertPrincipals(List<String[]> rows) {
        List<String[]> relevant = new ArrayList<>();
        for (String[] r : rows) {
            if (r.length > 3 && RELEVANT_PRINCIPAL_CATEGORIES.contains(r[3])) {
                relevant.add(r);
            }
        }
        if (relevant.isEmpty()) {
            return 0;
        }
        String sql = "INSERT INTO title_principals(tconst, ordering, nconst, category, job, characters) VALUES (?,?,?,?,?,?)";
        int[] results = jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String[] r = relevant.get(i);
                ps.setString(1, r[0]);
                setNullableInt(ps, 2, TsvFileReader.parseIntOrNull(r[1]));
                ps.setString(3, r[2]);
                ps.setString(4, TsvFileReader.isNull(r[3]) ? null : r[3]);
                ps.setString(5, r.length > 4 && !TsvFileReader.isNull(r[4]) ? r[4] : null);
                ps.setString(6, r.length > 5 && !TsvFileReader.isNull(r[5]) ? r[5] : null);
            }

            @Override
            public int getBatchSize() {
                return relevant.size();
            }
        });
        return sum(results);
    }

    @Override
    @Transactional
    public long insertRatings(List<String[]> rows) {
        String sql = "INSERT INTO title_ratings(tconst, average_rating, num_votes) VALUES (?,?,?)";
        int[] results = jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String[] r = rows.get(i);
                ps.setString(1, r[0]);
                Double rating = TsvFileReader.parseDoubleOrNull(r[1]);
                if (rating == null) ps.setNull(2, Types.DECIMAL); else ps.setDouble(2, rating);
                setNullableInt(ps, 3, TsvFileReader.parseIntOrNull(r[2]));
            }

            @Override
            public int getBatchSize() {
                return rows.size();
            }
        });
        return sum(results);
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static long sum(int[] results) {
        long total = 0;
        for (int r : results) {
            total += (r >= 0) ? r : 1;
        }
        return total;
    }
}
