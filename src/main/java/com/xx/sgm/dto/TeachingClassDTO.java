package com.xx.sgm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeachingClassDTO {
    @NotBlank
    private String classCode;

    @NotNull
    private Long courseId;

    @NotNull
    private Long teacherId;

    private String semester;

    @NotNull
    private Integer capacity;
}
