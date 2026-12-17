package com.campusmeal.controller;

import com.campusmeal.common.Result;
import com.campusmeal.model.dto.LoginDTO;
import com.campusmeal.model.dto.RegisterDTO;
import com.campusmeal.model.vo.LoginVO;
import com.campusmeal.model.vo.RegisterVO;
import com.campusmeal.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 认证接口：注册、登录，无需令牌 */
@Tag(name = "认证", description = "注册顾客账号、登录获取令牌，无需登录即可调用")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(summary = "注册顾客账号", description = "创建新的 USER 角色账号。用户名唯一，密码至少 6 位；请求体已填好示例值")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "操作成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "注册成功", value = """
                                    {
                                      "code": 0,
                                      "message": "注册成功",
                                      "data": {
                                        "id": 1005,
                                        "username": "zhanghuaihao",
                                        "nickname": "张淮皓",
                                        "role": "USER"
                                      }
                                    }
                                    """)))
    })
    @PostMapping("/register")
    public Result<RegisterVO> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "注册信息，已填好示例值，可直接点 Execute",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegisterDTO.class),
                            examples = @ExampleObject(name = "注册示例", value = """
                                    {
                                      "username": "zhanghuaihao",
                                      "password": "123456",
                                      "confirmPassword": "123456",
                                      "nickname": "张淮皓"
                                    }
                                    """)))
            @Valid @RequestBody RegisterDTO dto) {
        return Result.success("注册成功", authService.register(dto));
    }

    @Operation(summary = "登录", description = "登录成功返回 JWT 令牌；请求体已填好 zhanghuaihao/admin 示例，可直接点 Execute")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "操作成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "登录成功", value = """
                                    {
                                      "code": 0,
                                      "message": "success",
                                      "data": {
                                        "token": "eyJhbGciOiJIUzI1NiJ9.demo-token",
                                        "id": 1001,
                                        "username": "zhanghuaihao",
                                        "nickname": "张淮皓",
                                        "role": "USER"
                                      }
                                    }
                                    """)))
    })
    @PostMapping("/login")
    public Result<LoginVO> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "登录凭据，已填好示例账号密码；也可切换商家账号示例",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = LoginDTO.class),
                            examples = {
                                    @ExampleObject(name = "顾客登录 zhanghuaihao", value = """
                                            {
                                              "username": "zhanghuaihao",
                                              "password": "123456"
                                            }
                                            """),
                                    @ExampleObject(name = "商家登录 admin", value = """
                                            {
                                              "username": "admin",
                                              "password": "123456"
                                            }
                                            """)
                            }))
            @Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }
}
