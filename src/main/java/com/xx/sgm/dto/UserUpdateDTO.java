package com.xx.sgm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserUpdateDTO {

    private String password;

    private String email;

    private String realName;

    @NotNull
    private Integer status;
}
