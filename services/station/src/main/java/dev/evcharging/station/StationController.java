package dev.evcharging.station;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class StationController {

    private final StationService service;
    private final StationRepository repository;

    StationController(StationService service, StationRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping("/stations")
    ResponseEntity<StationResponse> create(@Valid @RequestBody CreateStationRequest request) {
        StationResponse station = service.create(request);
        return ResponseEntity.created(URI.create("/stations/" + station.id())).body(station);
    }

    @GetMapping("/stations")
    List<StationResponse> list() {
        return repository.findAll();
    }

    @GetMapping("/stations/{id}")
    StationResponse get(@PathVariable UUID id) {
        return repository.findStation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không có trạm " + id));
    }

    @GetMapping("/connectors/{connectorId}")
    ConnectorResponse getConnector(@PathVariable String connectorId) {
        return repository.findConnector(connectorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không có đầu sạc " + connectorId));
    }
}
