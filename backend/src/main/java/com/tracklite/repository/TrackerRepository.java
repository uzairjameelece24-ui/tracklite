package com.tracklite.repository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrackerRepository {

    public record CampaignRow(long id, String name, String code, String destinationUrl) {}

    public record CampaignStats(
            long id,
            String name,
            String code,
            String destinationUrl,
            long clicks,
            long conversions,
            double conversionRate
    ) {}

    public enum ConversionResult {
        RECORDED,
        DUPLICATE,
        UNKNOWN_CLICK
    }

    private final JdbcTemplate jdbc;

    public TrackerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public CampaignRow createCampaign(String name, String code, String destinationUrl) {
        Long id = jdbc.queryForObject(
                "INSERT INTO campaigns (name, code, destination_url) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                name, code, destinationUrl
        );
        return new CampaignRow(id != null ? id : 0L, name, code, destinationUrl);
    }

    public Optional<CampaignRow> findCampaignByCode(String code) {
        List<CampaignRow> rows = jdbc.query(
                "SELECT id, name, code, destination_url FROM campaigns WHERE code = ?",
                (rs, rowNum) -> new CampaignRow(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("code"),
                        rs.getString("destination_url")
                ),
                code
        );
        return rows.stream().findFirst();
    }

    public List<CampaignStats> listCampaignStats() {
        String sql = """
                SELECT c.id,
                       c.name,
                       c.code,
                       c.destination_url,
                       COUNT(DISTINCT cl.id) AS clicks,
                       COUNT(DISTINCT cv.id) AS conversions
                FROM campaigns c
                LEFT JOIN clicks cl ON cl.campaign_id = c.id
                LEFT JOIN conversions cv ON cv.click_id = cl.click_id
                GROUP BY c.id, c.name, c.code, c.destination_url, c.created_at
                ORDER BY c.created_at DESC
                """;
        return jdbc.query(sql, (rs, rowNum) -> {
            long clicks = rs.getLong("clicks");
            long conversions = rs.getLong("conversions");
            double rate = clicks > 0 ? Math.round((conversions * 10000.0) / clicks) / 100.0 : 0.0;
            return new CampaignStats(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("code"),
                    rs.getString("destination_url"),
                    clicks,
                    conversions,
                    rate
            );
        });
    }

    public void recordClick(long campaignId, String clickId) {
        jdbc.update(
                "INSERT INTO clicks (campaign_id, click_id) VALUES (?, ?)",
                campaignId, clickId
        );
    }

    public ConversionResult recordConversion(String clickId) {
        try {
            jdbc.update("INSERT INTO conversions (click_id) VALUES (?)", clickId);
            return ConversionResult.RECORDED;
        } catch (DuplicateKeyException e) {
            return ConversionResult.DUPLICATE;
        } catch (DataIntegrityViolationException e) {
            return ConversionResult.UNKNOWN_CLICK;
        }
    }
}
