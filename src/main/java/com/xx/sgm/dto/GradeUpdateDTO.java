package com.xx.sgm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GradeUpdateDTO {
    @Min(0) @Max(100)
    private Double usualScore;

    @Min(0) @Max(100)
    private Double midtermScore;

    @Min(0) @Max(100)
    private Double experimentScore;

    @Min(0) @Max(100)
    private Double finalScore;
}
