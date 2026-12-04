package com.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.entity.User;
import com.demo.service.UserService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import  com.demo.util.JwtUtil;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Resource
    private UserService userService;

    @Resource
    private JwtUtil jwtUtil;

    // 查询全部
    @GetMapping("list")
    public List<User> list(){
        return userService.list(new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
    }

    // 新增
    @PostMapping("add")
    public boolean add(@RequestBody User user){
        user.setPassword("123456");
        return userService.save(user);
    }

    // 删除
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        userService.removeById(id);
    }

    // 登录，成功返回token
    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody User loginUser){
        // 这里简化：根据账号密码查库校验
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginUser.getUsername())
                .eq(User::getPassword, loginUser.getPassword());
        User user = userService.getOne(wrapper);
        if(user == null){
            return Map.of("code",400,"msg","账号密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return Map.of("code",200,"token",token);
    }

}
