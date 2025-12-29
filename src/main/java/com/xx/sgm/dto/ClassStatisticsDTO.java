package com.xx.sgm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassStatisticsDTO {
    private Long classId;
    private String className;
    private Long totalStudents;
    private BigDecimal averageScore;
    private BigDecimal maxScore;
    private BigDecimal minScore;
    private Long passCount;
    private Double passRate;
}
