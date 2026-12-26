package dev.evcharging.station;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

record CreateStationRequest(
        @NotBlank @Size(max = 200) String name,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @NotEmpty List<@NotNull @Valid CreateChargePointRequest> chargePoints) {
}

record CreateChargePointRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9-]{1,40}") String id,
        @Min(1) @Max(10) int connectorCount) {
}

record StationResponse(
        UUID id, String name, double latitude, double longitude, List<ChargePointResponse> chargePoints) {
}

record ChargePointResponse(String id, int connectorCount) {
}

record ConnectorResponse(String connectorId, String chargePointId, int connectorNumber) {
}
