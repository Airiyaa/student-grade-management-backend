package com.xx.sgm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xx.sgm.entity.ClassStudent;

@Mapper
public interface ClassStudentMapper extends BaseMapper<ClassStudent> {
    List<ClassStudent> selectByClassId(@Param("classId") Long classId);
}
