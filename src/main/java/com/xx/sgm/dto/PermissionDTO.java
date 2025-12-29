package com.xx.sgm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PermissionDTO {
    @NotBlank
    private String name;

    @NotBlank
    private String code;

    private String type;

    private Integer level;

    @NotNull
    private Integer status;
}
