package com.xx.sgm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleDTO {
    @NotBlank
    private String name;

    @NotBlank
    private String code;

    @NotNull
    private Integer status;
}
