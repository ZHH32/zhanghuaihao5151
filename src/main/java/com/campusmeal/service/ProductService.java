package com.campusmeal.service;

import com.campusmeal.common.PageVO;
import com.campusmeal.model.dto.ProductDTO;
import com.campusmeal.model.vo.ProductDetailVO;
import com.campusmeal.model.vo.ProductListVO;

import java.util.List;

/** 菜品业务：游客浏览（缓存）、商家管理（变更后删缓存） */
public interface ProductService {

    /** 游客菜品列表：只返回上架菜品 */
    PageVO<ProductListVO> list(String keyword, String category, String sort, long page, long size);

    /** 游客菜品详情：下架或不存在按 404 处理 */
    ProductDetailVO detail(Long id);

    /** 商家菜品列表：含下架菜品 */
    PageVO<ProductListVO> adminList(long page, long size);

    /** 商家新增菜品，初始上架 */
    ProductDetailVO create(ProductDTO dto);

    /** 商家修改菜品 */
    void update(Long id, ProductDTO dto);

    /** 商家上架/下架：status 为 ON 或 OFF */
    void changeStatus(Long id, String status);

    /** 全站热销榜：按订单里的已售份数排序，无订单时降级为最新上架 */
    List<ProductListVO> hot(int limit);

    /** 个性化推荐：按指定用户历史点单偏好排序，无记录时降级为热销榜 */
    List<ProductListVO> recommend(Long userId, int limit);
}
