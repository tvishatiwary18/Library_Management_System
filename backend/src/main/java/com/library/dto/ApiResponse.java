package com.library.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {
    private String message;
    private boolean success;

    public static ApiResponse ok(String message) {
        return new ApiResponse(message, true);
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(message, false);
    }
}
