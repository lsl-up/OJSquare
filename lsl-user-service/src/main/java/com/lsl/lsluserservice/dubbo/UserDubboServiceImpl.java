package com.lsl.lsluserservice.dubbo;

import com.lsl.lslserviceclient.api.UserDubboService;
import com.lsl.lsluserservice.service.UserService;
import com.lsl.model.entity.User;
import org.apache.dubbo.config.annotation.DubboService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@DubboService(
        version = "1.0.0",
        protocol = "tri",
        timeout = 30000
)
public class UserDubboServiceImpl implements UserDubboService {

    @Resource
    private UserService UserService;

    @Override
    public User getById(long userId) {
        return UserService.getById(userId);
    }

    @Override
    public List<User> listByIds(Collection<Long> idList) {
        return UserService.listByIds(idList);
    }
}
