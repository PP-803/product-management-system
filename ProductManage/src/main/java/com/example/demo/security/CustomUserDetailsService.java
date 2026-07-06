package com.example.demo.security;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.mapper.RoleMapper;
import com.example.demo.mapper.UserMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    // ❶ 移除 Lombok，改为手动构造注入
    public CustomUserDetailsService(UserMapper userMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        System.out.println(">>> [Security] 进入认证 - 用户名 = " + username);

        User u = userMapper.findByUsername(username);
        System.out.println(">>> 查询到用户 = " + u);

        List<Role> roles = roleMapper.findRolesByUserId(u.getId());
        System.out.println(">>> 用户角色 = " + roles);

        // 🔥 添加验证语句
        System.out.println(">>> 密码对比结果 = "
                + new BCryptPasswordEncoder().matches("123456", u.getPassword()));

        return new org.springframework.security.core.userdetails.User(
                u.getUsername(),
                u.getPassword(),
                u.getEnabled(),
                true,true,true,
                roles.stream().map(r->new SimpleGrantedAuthority(r.getRoleCode())).toList()
        );
    }

}
