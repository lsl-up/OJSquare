package com.lsl.lslserviceclient.api;

import com.lsl.model.entity.User;
import com.lsl.model.enums.UserRoleEnum;
import com.lsl.model.vo.UserVO;
import org.springframework.beans.BeanUtils;

import java.util.Collection;
import java.util.List;


public interface UserDubboService {

    /**
     * 根据 id 获取用户
     */
    User getById(long userId);

    /**
     * 根据 id 获取用户列表
     */
    List<User> listByIds(Collection<Long> idList);

    /**
     * 是否为管理员
     */
    default boolean isAdmin(User user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getUserRole());
    }

    /**
     * 获取脱敏的用户信息
     */
    default UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }
}
