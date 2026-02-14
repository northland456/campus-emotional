package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@Api(tags = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @ApiOperation("用户注册/登录")
    public ApiResponse<?> registerOrLogin(@RequestParam String deviceId) {
        return ApiResponse.success(userService.registerOrLogin(deviceId));
    }

    @GetMapping("/profile/{userId}")
    @ApiOperation("获取用户画像")
    public ApiResponse<?> getUserProfile(@PathVariable String userId) {
        return ApiResponse.success(userService.getUserProfile(userId));
    }

    @PostMapping("/profile/update")
    @ApiOperation("更新用户信息")
    public ApiResponse<String> updateUserProfile(
            @RequestParam String userId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String avatarUrl) {
        userService.updateUserProfile(userId, nickname, avatarUrl);
        return ApiResponse.success("更新成功");
    }

    @GetMapping("/stats/{userId}")
    @ApiOperation("获取用户统计数据")
    public ApiResponse<?> getUserStats(@PathVariable String userId) {
        return ApiResponse.success(userService.getUserStatistics(userId));
    }

    @PostMapping("/logout/{userId}")
    @ApiOperation("用户登出")
    public ApiResponse<String> logout(@PathVariable String userId) {
        userService.logout(userId);
        return ApiResponse.success("登出成功");
    }
}