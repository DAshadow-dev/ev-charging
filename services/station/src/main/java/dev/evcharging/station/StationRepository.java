package dev.evcharging.station;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class StationRepository {

    private static final String SELECT_STATIONS = """
            SELECT s.id, s.name, s.latitude, s.longitude,
                   cp.id AS charge_point_id, count(c.id) AS connector_count
            FROM stations s
            JOIN charge_points cp ON cp.station_id = s.id
            JOIN connectors c ON c.charge_point_id = cp.id
            """;
    private static final String GROUP_STATIONS = " GROUP BY s.id, cp.id ORDER BY s.created_at, s.id, cp.id";

    private final JdbcClient jdbc;

    StationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // BÀI 1a: lưu trạm, các trụ và các đầu sạc.
    void insert(UUID stationId, CreateStationRequest request) {
        throw new UnsupportedOperationException("Bài 1a");
    }

    List<StationResponse> findAll() {
        return jdbc.sql(SELECT_STATIONS + GROUP_STATIONS).query(StationRepository::toStations);
    }

    Optional<StationResponse> findStation(UUID id) {
        return jdbc.sql(SELECT_STATIONS + " WHERE s.id = :id" + GROUP_STATIONS)
                .param("id", id)
                .query(StationRepository::toStations)
                .stream().findFirst();
    }

    Optional<ConnectorResponse> findConnector(String connectorId) {
        return jdbc.sql("""
                        SELECT id, charge_point_id, connector_number
                        FROM connectors WHERE id = :id
                        """)
                .param("id", connectorId)
                .query((rs, row) -> new ConnectorResponse(
                        rs.getString("id"), rs.getString("charge_point_id"), rs.getInt("connector_number")))
                .optional();
    }

    /** Mỗi dòng là một trụ; gộp các trụ cùng trạm lại. */
    private static List<StationResponse> toStations(ResultSet rs) throws SQLException {
        Map<UUID, StationResponse> stations = new LinkedHashMap<>();
        while (rs.next()) {
            UUID id = rs.getObject("id", UUID.class);
            StationResponse station = stations.get(id);
            if (station == null) {
                station = new StationResponse(id, rs.getString("name"),
                        rs.getDouble("latitude"), rs.getDouble("longitude"), new ArrayList<>());
                stations.put(id, station);
            }
            station.chargePoints().add(
                    new ChargePointResponse(rs.getString("charge_point_id"), rs.getInt("connector_count")));
        }
        return List.copyOf(stations.values());
    }
}
