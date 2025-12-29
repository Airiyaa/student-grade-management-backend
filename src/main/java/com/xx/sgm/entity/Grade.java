package com.xx.sgm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("grades")
public class Grade {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("student_id")
    private Long studentId;

    @TableField("class_id")
    private Long classId;

    @TableField("usual_score")
    private BigDecimal usualScore;

    @TableField("midterm_score")
    private BigDecimal midtermScore;

    @TableField("experiment_score")
    private BigDecimal experimentScore;

    @TableField("final_score")
    private BigDecimal finalScore;

    @TableField("comprehensive_score")
    private BigDecimal comprehensiveScore;

    @TableField("grade_level")
    private String gradeLevel;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
