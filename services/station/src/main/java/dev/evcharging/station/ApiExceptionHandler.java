package dev.evcharging.station;

import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

    // BÀI 1c: đổi DuplicateKeyException thành ProblemDetail với mã 409.
}
