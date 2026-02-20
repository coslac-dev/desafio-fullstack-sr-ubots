package com.flowpay.distribution.dto;

import com.flowpay.distribution.enums.Subject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRequest {

    @NotBlank(message = "Nome do cliente é obrigatório")
    private String customerName;

    @NotBlank(message = "Email do cliente é obrigatório")
    private String customerEmail;

    @NotNull(message = "Assunto é obrigatório")
    private Subject subject;
}
