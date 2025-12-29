package com.xx.sgm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserCreateDTO {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    private String email;

    private String realName;

    @NotNull
    private Integer status;
}
