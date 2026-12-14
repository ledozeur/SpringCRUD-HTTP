package com.aston.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Описание ошибки")
public class ErrorResponse {

    @Schema(description = "Текст ошибки", example = "Пользователь с id=1 не найден")
    private String message;

    public ErrorResponse() {
    }

    public ErrorResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
