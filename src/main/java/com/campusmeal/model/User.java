package com.campusmeal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 用户表 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** MD5 摘要存储，不存明文 */
    private String password;

    /** USER 顾客 / ADMIN 商家 */
    private String role;

    private String nickname;

    private LocalDateTime createTime;
}
