package com.campusmeal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusmeal.model.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /** 全站热销榜：按已售份数倒序，只统计上架菜品 */
    @Select("""
            SELECT p.id, p.name, p.category, p.price, p.stock, p.image_url, p.description,
                   p.status, p.create_time, p.update_time,
                   COALESCE(SUM(oi.quantity), 0) AS sales
            FROM product p
            LEFT JOIN order_item oi ON oi.product_id = p.id
            WHERE p.status = 'ON'
            GROUP BY p.id, p.name, p.category, p.price, p.stock, p.image_url,
                     p.description, p.status, p.create_time, p.update_time
            ORDER BY sales DESC, p.create_time DESC
            LIMIT #{limit}
            """)
    List<Product> selectHot(@Param("limit") int limit);

    /** 个性化推荐：按该用户历史点单份数倒序 */
    @Select("""
            SELECT p.id, p.name, p.category, p.price, p.stock, p.image_url, p.description,
                   p.status, p.create_time, p.update_time,
                   COALESCE(SUM(oi.quantity), 0) AS sales
            FROM order_item oi
            JOIN `orders` o ON o.id = oi.order_id
            JOIN product p ON p.id = oi.product_id AND p.status = 'ON'
            WHERE o.user_id = #{userId}
            GROUP BY p.id, p.name, p.category, p.price, p.stock, p.image_url,
                     p.description, p.status, p.create_time, p.update_time
            ORDER BY sales DESC, p.create_time DESC
            LIMIT #{limit}
            """)
    List<Product> selectRecommendedByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
