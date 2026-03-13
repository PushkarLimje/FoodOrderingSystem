package com.OnlineFoodOrderingSystem.OrderingSystem.DTO;

import lombok.*;

@Setter
@Getter
public class ApiResponse {
    private String message;

    public ApiResponse(String message) {
        this.message = message;
    }

}
