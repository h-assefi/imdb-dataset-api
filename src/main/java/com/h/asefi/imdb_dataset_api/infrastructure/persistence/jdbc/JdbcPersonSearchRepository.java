package com.h.asefi.imdb_dataset_api.infrastructure.persistence.jdbc;

import com.h.asefi.imdb_dataset_api.domain.model.Person;
import com.h.asefi.imdb_dataset_api.domain.repository.PersonSearchRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcPersonSearchRepository implements PersonSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcPersonSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Person> searchByName(String name, int limit) {
        String pattern = "%" + name.trim() + "%";
        return jdbcTemplate.query(
                "SELECT nconst, primary_name, birth_year, death_year FROM names " +
                "WHERE primary_name ILIKE ? ORDER BY primary_name LIMIT ?",
                (rs, rowNum) -> new Person(
                        rs.getString("nconst"),
                        rs.getString("primary_name"),
                        (Integer) rs.getObject("birth_year"),
                        (Integer) rs.getObject("death_year")
                ), pattern, limit);
    }
}
