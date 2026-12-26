package dev.evcharging.station;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfiguration.class)
class StationApiTest {

    @Autowired
    RestTestClient client;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void emptyDatabase() {
        jdbc.sql("TRUNCATE stations, charge_points, connectors").update();
    }

    @Test
    void createsStationWithConnectors() {
        StationResponse created = post("Trạm Quận 1", 10.77, 106.70, List.of(chargePoint("CP-001", 2)))
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody(StationResponse.class).returnResult().getResponseBody();

        assertThat(created.id()).isNotNull();
        assertThat(created.chargePoints()).containsExactly(new ChargePointResponse("CP-001", 2));

        client.get().uri("/stations/{id}", created.id()).exchange()
                .expectStatus().isOk()
                .expectBody(StationResponse.class).isEqualTo(created);
        client.get().uri("/connectors/CP-001-2").exchange()
                .expectStatus().isOk()
                .expectBody(ConnectorResponse.class).isEqualTo(new ConnectorResponse("CP-001-2", "CP-001", 2));
    }

    @ParameterizedTest
    @CsvSource({"Trạm A, 200, 1", "'', 10, 1", "Trạm A, 10, 0"})
    void rejectsInvalidInput(String name, double latitude, int connectorCount) {
        post(name, latitude, 106.70, List.of(chargePoint("CP-001", connectorCount)))
                .expectStatus().isBadRequest();

        assertThat(stationCount()).isZero();
    }

    @Test
    void rejectsDuplicateChargePoint() {
        post("Trạm A", 10, 106, List.of(chargePoint("CP-001", 1))).expectStatus().isCreated();

        // CP-002 hợp lệ và được lưu trước; CP-001 trùng. Không phần nào của trạm B được giữ lại.
        post("Trạm B", 11, 107, List.of(chargePoint("CP-002", 1), chargePoint("CP-001", 1)))
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.status").isEqualTo(409);

        assertThat(stationCount()).isEqualTo(1);
        client.get().uri("/connectors/CP-002-1").exchange().expectStatus().isNotFound();
    }

    @Test
    void unknownIdsReturn404() {
        client.get().uri("/stations/{id}", UUID.randomUUID()).exchange().expectStatus().isNotFound();
        client.get().uri("/connectors/KHONG-CO-1").exchange().expectStatus().isNotFound();
    }

    private RestTestClient.ResponseSpec post(
            String name, double latitude, double longitude, List<Map<String, Object>> chargePoints) {
        return client.post().uri("/stations").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", name, "latitude", latitude, "longitude", longitude,
                        "chargePoints", chargePoints))
                .exchange();
    }

    private static Map<String, Object> chargePoint(String id, int connectorCount) {
        return Map.of("id", id, "connectorCount", connectorCount);
    }

    private long stationCount() {
        return jdbc.sql("SELECT count(*) FROM stations").query(Long.class).single();
    }
}
