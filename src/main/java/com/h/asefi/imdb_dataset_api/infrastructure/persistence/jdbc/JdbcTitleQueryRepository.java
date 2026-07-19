package com.h.asefi.imdb_dataset_api.infrastructure.persistence.jdbc;

import com.h.asefi.imdb_dataset_api.domain.model.BestTitleOfYear;
import com.h.asefi.imdb_dataset_api.domain.model.CommonTitle;
import com.h.asefi.imdb_dataset_api.domain.model.DirectorWriterCredit;
import com.h.asefi.imdb_dataset_api.domain.model.PageResult;
import com.h.asefi.imdb_dataset_api.domain.repository.TitleQueryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcTitleQueryRepository implements TitleQueryRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTitleQueryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PageResult<DirectorWriterCredit> findTitlesWithSameLivingDirectorAndWriter(int page, int size) {
        String countSql =
                "SELECT COUNT(*) FROM (" +
                "  SELECT t.tconst FROM titles t " +
                "  JOIN title_directors d ON d.tconst = t.tconst " +
                "  JOIN title_writers w ON w.tconst = t.tconst AND w.nconst = d.nconst " +
                "  JOIN names n ON n.nconst = d.nconst " +
                "  WHERE n.death_year IS NULL" +
                ") x";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class);

        String sql =
                "SELECT t.tconst, t.primary_title, t.start_year, n.nconst AS person_nconst, n.primary_name " +
                "FROM titles t " +
                "JOIN title_directors d ON d.tconst = t.tconst " +
                "JOIN title_writers w ON w.tconst = t.tconst AND w.nconst = d.nconst " +
                "JOIN names n ON n.nconst = d.nconst " +
                "WHERE n.death_year IS NULL " +
                "ORDER BY t.start_year DESC NULLS LAST, t.primary_title " +
                "LIMIT ? OFFSET ?";

        List<DirectorWriterCredit> content = jdbcTemplate.query(sql, (rs, rowNum) -> new DirectorWriterCredit(
                rs.getString("tconst"),
                rs.getString("primary_title"),
                (Integer) rs.getObject("start_year"),
                rs.getString("person_nconst"),
                rs.getString("primary_name")
        ), size, page * size);

        return new PageResult<>(content, page, size, total == null ? 0 : total);
    }

    @Override
    public List<CommonTitle> findCommonTitlesForActors(String actor1, String actor2) {
        String sql =
                "SELECT t.tconst, t.primary_title, t.start_year " +
                "FROM title_principals p " +
                "JOIN titles t ON t.tconst = p.tconst " +
                "WHERE p.nconst IN (?, ?) AND p.category IN ('actor','actress') " +
                "GROUP BY t.tconst, t.primary_title, t.start_year " +
                "HAVING COUNT(DISTINCT p.nconst) = 2 " +
                "ORDER BY t.start_year DESC NULLS LAST, t.primary_title";

        return jdbcTemplate.query(sql, (rs, rowNum) -> new CommonTitle(
                rs.getString("tconst"),
                rs.getString("primary_title"),
                (Integer) rs.getObject("start_year")
        ), actor1, actor2);
    }

    @Override
    public List<BestTitleOfYear> findBestTitlesPerYearByGenre(String genre, int topNPerYear) {
        String sql =
                "SELECT tconst, primary_title, start_year, average_rating, num_votes, score FROM (" +
                "  SELECT t.tconst, t.primary_title, t.start_year, r.average_rating, r.num_votes, " +
                "         (r.average_rating * (LN(r.num_votes + 1) / LN(10))) AS score, " +
                "         ROW_NUMBER() OVER (PARTITION BY t.start_year " +
                "                            ORDER BY (r.average_rating * (LN(r.num_votes + 1) / LN(10))) DESC) AS rn " +
                "  FROM titles t " +
                "  JOIN title_genres g ON g.tconst = t.tconst " +
                "  JOIN title_ratings r ON r.tconst = t.tconst " +
                "  WHERE g.genre = ? AND t.start_year IS NOT NULL " +
                ") ranked " +
                "WHERE rn <= ? " +
                "ORDER BY start_year DESC, score DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> new BestTitleOfYear(
                rs.getString("tconst"),
                rs.getString("primary_title"),
                (Integer) rs.getObject("start_year"),
                (Double) rs.getObject("average_rating"),
                (Integer) rs.getObject("num_votes"),
                (Double) rs.getObject("score")
        ), genre, topNPerYear);
    }
}
