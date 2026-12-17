package com.campusmeal.controller;

import com.campusmeal.common.Result;
import com.campusmeal.model.vo.BannerVO;
import com.campusmeal.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 轮播图接口：游客可访问（走 Redis 缓存） */
@Tag(name = "轮播图", description = "首页轮播图，游客即可访问，走 Redis 缓存")
@RestController
@RequestMapping("/api/banners")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @Operation(summary = "前台轮播图列表", description = "返回所有状态为 SHOW 的轮播图，按 sort 升序排列")
    @GetMapping
    public Result<List<BannerVO>> list() {
        return Result.success(bannerService.showList());
    }
}
