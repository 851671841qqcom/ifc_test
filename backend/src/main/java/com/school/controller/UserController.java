package com.school.controller;

import com.school.common.Result;
import com.school.entity.User;
import com.school.service.UserService;
import com.school.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userService.findAll());
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody User user,
                            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) return Result.error(401, "Token无效");
        User updated = userService.update(id, user);
        if (updated == null) return Result.error(404, "用户不存在");
        return Result.success("更新成功", updated);
    }

    @PostMapping("/{id}/password")
    public Result<?> changePassword(@PathVariable Integer id,
                                    @RequestBody Map<String, String> body,
                                    @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) return Result.error(401, "Token无效");
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        boolean ok = userService.changePassword(id, oldPwd, newPwd);
        if (!ok) return Result.error(400, "原密码错误");
        return Result.success("密码修改成功", null);
    }
}
