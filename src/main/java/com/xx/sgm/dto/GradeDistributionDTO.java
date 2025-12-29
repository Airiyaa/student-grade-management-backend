package com.xx.sgm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeDistributionDTO {
    private Long classId;
    private Map<String, Long> distribution; // 等级 -> 人数
    private Long total;
}
