package com.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConsultationStreamDTO {
    @NotBlank(message = "Session ID cannot be blank")
    private String sessionId;
    @NotBlank(message = "User message cannot be blank")
    @Size(max = 2000, message = "User message cannot be longer than 2000 characters")
    private String userMessage;
}
