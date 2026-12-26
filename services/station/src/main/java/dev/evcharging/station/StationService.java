package dev.evcharging.station;

import org.springframework.stereotype.Service;

@Service
class StationService {

    private final StationRepository repository;

    StationService(StationRepository repository) {
        this.repository = repository;
    }

    // BÀI 1b: tạo ID, lưu, rồi trả về trạm vừa tạo.
    // Nếu trụ thứ hai bị trùng mã thì trạm và trụ thứ nhất có được lưu không?
    StationResponse create(CreateStationRequest request) {
        throw new UnsupportedOperationException("Bài 1b");
    }
}
