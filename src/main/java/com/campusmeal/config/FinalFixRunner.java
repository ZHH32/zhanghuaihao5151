package com.campusmeal.config;

import com.campusmeal.common.CacheConstants;
import com.campusmeal.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 启动时对齐种子菜品的名称、描述和图片，并清理旧缓存。
 * 这样即使数据库不是刚导入的，也不会出现图片与文字不匹配。
 */
@Slf4j
@Component
public class FinalFixRunner implements CommandLineRunner {

    private static final String IMAGE_ALIGNED_AT = "2026-12-16 00:00:00";

    private final DataSource dataSource;
    private final RedisUtil redisUtil;

    public FinalFixRunner(DataSource dataSource, RedisUtil redisUtil) {
        this.dataSource = dataSource;
        this.redisUtil = redisUtil;
    }

    @Override
    public void run(String... args) {
        log.info("============ 开始对齐菜品名称与图片 ============");

        try (Connection c = dataSource.getConnection()) {
            for (Dish dish : dishes()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE product SET name=?, category=?, price=?, stock=?, description=?, image_url=?, "
                                + "status='ON', update_time=? WHERE id=?")) {
                    ps.setString(1, dish.name());
                    ps.setString(2, dish.category());
                    ps.setBigDecimal(3, dish.price());
                    ps.setInt(4, dish.stock());
                    ps.setString(5, dish.description());
                    ps.setString(6, dish.imageUrl());
                    ps.setString(7, IMAGE_ALIGNED_AT);
                    ps.setLong(8, dish.id());
                    int affected = ps.executeUpdate();
                    log.info("对齐菜品 id={} name={} 影响行数={}", dish.id(), dish.name(), affected);
                }
            }

            seedDemoOrders(c);

            try (ResultSet rs = c.createStatement().executeQuery(
                    "SELECT id, name, image_url FROM product ORDER BY id")) {
                while (rs.next()) {
                    log.info("  id={} name={} url={}",
                            rs.getLong("id"), rs.getString("name"), rs.getString("image_url"));
                }
            }
        } catch (Exception e) {
            log.warn("对齐菜品名称与图片失败：{}", e.getMessage());
        }

        clearProductCaches();
        log.info("============ 菜品名称与图片对齐完成 ============");
    }

    private void seedDemoOrders(Connection c) throws Exception {
        String[] sqls = {
                "INSERT IGNORE INTO orders (id, order_no, user_id, total_price, eat_type, remark, status, create_time, update_time) VALUES "
                        + "(5001, 'CMDEMO202612150001', 2, 42.00, 'DINE', '演示订单：Completed', 'DONE', '2026-12-15 12:10:00', '2026-12-15 12:40:00'), "
                        + "(5002, 'CMDEMO202612160001', 2, 55.00, 'TAKE', '演示订单：待确认取餐', 'ACCEPTED', '2026-12-16 12:20:00', '2026-12-16 12:25:00'), "
                        + "(5003, 'CMDEMO202612150002', 2, 33.00, 'DINE', '演示订单：待评价', 'DONE', '2026-12-15 18:30:00', '2026-12-15 18:55:00')",
                "INSERT IGNORE INTO order_item (id, order_id, product_id, product_name, price, quantity) VALUES "
                        + "(7001, 5001, 1001, '红烧牛肉面', 15.00, 2), "
                        + "(7002, 5001, 1003, '抹茶拿铁', 12.00, 1), "
                        + "(7003, 5002, 1006, '香辣鸡米花', 11.00, 3), "
                        + "(7004, 5002, 1008, '巧克力布朗尼', 11.00, 2), "
                        + "(7005, 5003, 1007, '杨枝甘露', 12.00, 2), "
                        + "(7006, 5003, 1005, '炸鸡翅（3 只）', 9.00, 1)",
                "INSERT IGNORE INTO review (id, order_id, user_id, product_id, rating, content, create_time) VALUES "
                        + "(6001, 5001, 2, 1001, 5, '演示评价：牛肉面汤头很浓，推荐！', '2026-12-15 13:00:00')"
        };
        for (String sql : sqls) {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int affected = ps.executeUpdate();
                log.info("补齐演示数据影响行数={}", affected);
            }
        }
    }

    private void clearProductCaches() {
        try {
            redisUtil.deleteByPattern(CacheConstants.PRODUCT_LIST_PREFIX + "*");
            redisUtil.deleteByPattern(CacheConstants.PRODUCT_DETAIL_PREFIX + "*");
            redisUtil.deleteByPattern(CacheConstants.RECOMMEND_HOT_PREFIX + "*");
            redisUtil.deleteByPattern(CacheConstants.RECOMMEND_USER_PREFIX + "*");
            log.info("已清理菜品列表、详情和推荐缓存");
        } catch (Exception e) {
            log.warn("清理菜品缓存失败：{}", e.getMessage());
        }
    }

    private java.util.List<Dish> dishes() {
        return java.util.List.of(
                new Dish(1001, "红烧牛肉面", "主食", new BigDecimal("15.00"), 100,
                        "浓汤牛腩，手擀面，每日限量。", "/files/seed/dish-1001.jpg"),
                new Dish(1002, "鸡腿饭", "主食", new BigDecimal("16.00"), 80,
                        "大块炸鸡腿配米饭，附赠例汤。", "/files/seed/dish-1002.jpg"),
                new Dish(1003, "抹茶拿铁", "饮品", new BigDecimal("12.00"), 60,
                        "现磨抹茶与鲜奶，微糖。", "/files/seed/dish-1003.jpg"),
                new Dish(1004, "冰美式咖啡", "饮品", new BigDecimal("10.00"), 60,
                        "双份浓缩加冰，提神醒脑。", "/files/seed/dish-1004.jpg"),
                new Dish(1005, "炸鸡翅（3 只）", "小食", new BigDecimal("9.00"), 50,
                        "外酥里嫩，现点现炸。", "/files/seed/dish-1005.jpg"),
                new Dish(1006, "香辣鸡米花", "小食", new BigDecimal("11.00"), 50,
                        "香辣酥脆鸡米花，配番茄蘸酱。", "/files/seed/dish-1006.jpg"),
                new Dish(1007, "杨枝甘露", "甜品", new BigDecimal("12.00"), 30,
                        "芒果西米露配西柚，清甜爽口。", "/files/seed/dish-1007.jpg"),
                new Dish(1008, "巧克力布朗尼", "甜品", new BigDecimal("11.00"), 30,
                        "浓郁巧克力布朗尼，松软湿润。", "/files/seed/dish-1008.jpg")
        );
    }

    private record Dish(long id, String name, String category, BigDecimal price,
                        int stock, String description, String imageUrl) {
    }
}
