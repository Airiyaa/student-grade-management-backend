package com.xx.sgm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("teaching_classes")
public class TeachingClass {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("class_code")
    private String classCode;

    @TableField("course_id")
    private Long courseId;

    @TableField("teacher_id")
    private Long teacherId;

    private String semester;

    private Integer capacity;

    @TableField("current_count")
    private Integer currentCount;

    @TableField("create_time")
    private LocalDateTime createTime;
}
