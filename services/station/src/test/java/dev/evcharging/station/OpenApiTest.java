package dev.evcharging.station;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfiguration.class)
class OpenApiTest {

    @Autowired
    RestTestClient client;

    @Test
    void apiDocsListStationEndpoints() {
        client.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['/stations'].post").exists()
                .jsonPath("$.paths['/stations'].get").exists()
                .jsonPath("$.paths['/stations/{id}'].get").exists()
                .jsonPath("$.paths['/connectors/{connectorId}'].get").exists();
    }

    @Test
    void swaggerUiIsServed() {
        client.get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk();
    }
}
