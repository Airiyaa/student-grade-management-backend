package com.xx.sgm.converter;

import com.xx.sgm.entity.User;
import com.xx.sgm.vo.UserVO;

public class UserConverter {
    public static UserVO toVO(User user) {
        if (user == null) return null;
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .realName(user.getRealName())
                .status(user.getStatus())
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .build();
    }
}
