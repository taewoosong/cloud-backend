package org.example.cloudbackend.global.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
// Lombok을 통해 로그 객체(log) 자동 생성
@Slf4j
public class GlobalExceptionHandler {


    // CustomException이 발생하면 해당 메서드를 실행
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<String> handleCustomException(CustomException e) {
        // 발생한 예외 객체에서 HTTP 상태 코드와 메시지를 가진 ErrorCode 추출
        ErrorCode errorCode = e.getErrorCode();

        // 예외 메시지와 예외가 발생한 위치 및 호출 경로 를 로그로 기록
        log.error("예외 발생:{}", e.getMessage(), e);
        // ErrorCode에 정의된 HTTP 상태 코드와 메시지를 반환
        return ResponseEntity.status(errorCode.getStatus()).body(errorCode.getMessage());
    }
}
