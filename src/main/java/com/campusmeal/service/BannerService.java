package com.campusmeal.service;

import com.campusmeal.model.dto.BannerDTO;
import com.campusmeal.model.vo.BannerVO;

import java.util.List;

/** 轮播图业务：前台展示（缓存）、商家管理 */
public interface BannerService {

    /** 前台轮播图：只返回 SHOW，按 sort 升序 */
    List<BannerVO> showList();

    /** 商家轮播图列表（全部） */
    List<BannerVO> adminList();

    BannerVO create(BannerDTO dto);

    void update(Long id, BannerDTO dto);

    void delete(Long id);
}
