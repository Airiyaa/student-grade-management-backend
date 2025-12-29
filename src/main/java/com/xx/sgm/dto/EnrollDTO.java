package com.xx.sgm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollDTO {
    @NotNull
    private Long studentId;
}
