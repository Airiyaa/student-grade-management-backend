package com.xx.sgm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseDTO {
    @NotBlank
    private String courseCode;

    @NotBlank
    private String courseName;

    private String courseType;

    private String description;

    private Double credits;
}
