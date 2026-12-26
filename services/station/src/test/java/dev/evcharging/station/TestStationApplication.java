package dev.evcharging.station;

import org.springframework.boot.SpringApplication;

/** Chạy Station khi phát triển: tự dựng một PostgreSQL tạm bằng Docker, tắt app là mất dữ liệu. */
class TestStationApplication {

    public static void main(String[] args) {
        SpringApplication.from(StationApplication::main)
                .with(PostgresTestConfiguration.class)
                .run(args);
    }
}
