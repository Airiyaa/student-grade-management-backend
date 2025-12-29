package com.xx.sgm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xx.sgm.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
