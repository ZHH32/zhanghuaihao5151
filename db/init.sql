-- 校园点餐系统 · 数据库初始化脚本（MySQL 8）
-- 用法：mysql -uroot -p < db/init.sql
CREATE DATABASE IF NOT EXISTS campus_meal DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_meal;

DROP TABLE IF EXISTS `review`;
DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `product`;
DROP TABLE IF EXISTS `banner`;
DROP TABLE IF EXISTS `user`;

-- 用户表：顾客 USER / 商家 ADMIN
CREATE TABLE `user` (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(20) NOT NULL COMMENT '用户名，唯一',
  password    VARCHAR(64) NOT NULL COMMENT '密码，MD5 摘要存储，不存明文',
  role        VARCHAR(10) NOT NULL COMMENT 'USER 顾客 / ADMIN 商家',
  nickname    VARCHAR(20) NULL COMMENT '昵称',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  UNIQUE KEY uk_user_username (username)
) COMMENT '用户表';

-- 轮播图表
CREATE TABLE `banner` (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(50)  NOT NULL COMMENT '标题',
  image_url   VARCHAR(255) NOT NULL COMMENT '图片地址',
  link_url    BIGINT       NULL COMMENT '点击跳转的菜品 id',
  sort        INT          NOT NULL DEFAULT 0 COMMENT '排序值，小的在前',
  status      VARCHAR(10)  NOT NULL DEFAULT 'SHOW' COMMENT 'SHOW 显示 / HIDE 隐藏',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '轮播图表';

-- 菜品表
CREATE TABLE `product` (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  name         VARCHAR(50)   NOT NULL COMMENT '菜品名称',
  category     VARCHAR(10)   NOT NULL COMMENT '分类：主食/饮品/小食/甜品',
  price        DECIMAL(10,2) NOT NULL COMMENT '单价（元）',
  stock        INT           NOT NULL DEFAULT 0 COMMENT '库存（今日限量）',
  image_url    VARCHAR(255)  NULL COMMENT '图片地址',
  description  VARCHAR(500)  NULL COMMENT '描述',
  status       VARCHAR(10)   NOT NULL DEFAULT 'ON' COMMENT 'ON 上架 / OFF 下架',
  create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME      NULL COMMENT '更新时间',
  INDEX idx_product_status (status),
  INDEX idx_product_category (category)
) COMMENT '菜品表';

-- 订单表
CREATE TABLE `orders` (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_no    VARCHAR(32)   NOT NULL COMMENT '订单号',
  user_id     BIGINT        NOT NULL COMMENT '下单顾客 id',
  total_price DECIMAL(10,2) NOT NULL COMMENT '总价（服务端按价格快照计算）',
  eat_type    VARCHAR(10)   NOT NULL COMMENT 'DINE 堂食 / TAKE 打包',
  remark      VARCHAR(100)  NULL COMMENT '备注',
  status      VARCHAR(10)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING 待接单 / ACCEPTED 已接单 / DONE 已完成',
  create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  update_time DATETIME      NULL COMMENT '更新时间',
  UNIQUE KEY uk_order_no (order_no),
  INDEX idx_order_user (user_id),
  INDEX idx_order_status (status)
) COMMENT '订单表';

-- 订单明细表：下单时菜品名称与价格快照
CREATE TABLE `order_item` (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id     BIGINT        NOT NULL COMMENT '订单 id',
  product_id   BIGINT        NOT NULL COMMENT '菜品 id',
  product_name VARCHAR(50)   NOT NULL COMMENT '菜品名称快照',
  price        DECIMAL(10,2) NOT NULL COMMENT '单价快照',
  quantity     INT           NOT NULL COMMENT '数量',
  INDEX idx_item_order (order_id)
) COMMENT '订单明细表';

-- 评价表：一单一评（order_id 唯一）
CREATE TABLE `review` (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id    BIGINT      NOT NULL COMMENT '订单 id',
  user_id     BIGINT      NOT NULL COMMENT '评价人 id',
  product_id  BIGINT      NULL COMMENT '被评菜品，取订单首个菜品',
  rating      TINYINT     NOT NULL COMMENT '评分 1~5',
  content     VARCHAR(200) NOT NULL COMMENT '评价内容',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  UNIQUE KEY uk_review_order (order_id),
  INDEX idx_review_product (product_id)
) COMMENT '评价表';

-- ============ 种子数据 ============
-- 示例账号密码均为 123456，此处存的是其 MD5 摘要（32 位小写）：
INSERT INTO `user` (id, username, password, role, nickname) VALUES
  (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', '食光餐厅'),
  (2, 'user1',  'e10adc3949ba59abbe56e057f20f883e', 'USER',  '小明');

INSERT INTO `product` (id, name, category, price, stock, description, image_url, status, create_time, update_time) VALUES
  (1001, '红烧牛肉面',     '主食', 15.00, 100, '浓汤牛腩，手擀面，每日限量。', '/files/seed/dish-1001.jpg', 'ON', '2026-12-01 09:00:00', '2026-12-16 00:00:00'),
  (1002, '鸡腿饭',         '主食', 16.00,  80, '大块炸鸡腿配米饭，附赠例汤。', '/files/seed/dish-1002.jpg', 'ON', '2026-12-01 09:01:00', '2026-12-16 00:00:00'),
  (1003, '抹茶拿铁',       '饮品', 12.00,  60, '现磨抹茶与鲜奶，微糖。',       '/files/seed/dish-1003.jpg', 'ON', '2026-12-01 09:02:00', '2026-12-16 00:00:00'),
  (1004, '冰美式咖啡',     '饮品', 10.00,  60, '双份浓缩加冰，提神醒脑。',     '/files/seed/dish-1004.jpg', 'ON', '2026-12-01 09:03:00', '2026-12-16 00:00:00'),
  (1005, '炸鸡翅（3 只）', '小食',  9.00,  50, '外酥里嫩，现点现炸。',         '/files/seed/dish-1005.jpg', 'ON', '2026-12-01 09:04:00', '2026-12-16 00:00:00'),
  (1006, '香辣鸡米花',     '小食', 11.00,  50, '香辣酥脆鸡米花，配番茄蘸酱。', '/files/seed/dish-1006.jpg', 'ON', '2026-12-01 09:05:00', '2026-12-16 00:00:00'),
  (1007, '杨枝甘露',       '甜品', 12.00,  30, '芒果西米露配西柚，清甜爽口。', '/files/seed/dish-1007.jpg', 'ON', '2026-12-01 09:06:00', '2026-12-16 00:00:00'),
  (1008, '巧克力布朗尼',   '甜品', 11.00,  30, '浓郁巧克力布朗尼，松软湿润。', '/files/seed/dish-1008.jpg', 'ON', '2026-12-01 09:07:00', '2026-12-16 00:00:00');

-- 演示订单：让热销榜、个性化推荐和订单时间轴导入后就有数据可展示
INSERT INTO `orders` (id, order_no, user_id, total_price, eat_type, remark, status, create_time, update_time) VALUES
  (5001, 'CMDEMO202612150001', 2, 42.00, 'DINE', '演示订单：Completed', 'DONE', '2026-12-15 12:10:00', '2026-12-15 12:40:00'),
  (5002, 'CMDEMO202612160001', 2, 55.00, 'TAKE', '演示订单：待确认取餐', 'ACCEPTED', '2026-12-16 12:20:00', '2026-12-16 12:25:00'),
  (5003, 'CMDEMO202612150002', 2, 33.00, 'DINE', '演示订单：待评价', 'DONE', '2026-12-15 18:30:00', '2026-12-15 18:55:00');

INSERT INTO `order_item` (id, order_id, product_id, product_name, price, quantity) VALUES
  (7001, 5001, 1001, '红烧牛肉面', 15.00, 2),
  (7002, 5001, 1003, '抹茶拿铁', 12.00, 1),
  (7003, 5002, 1006, '香辣鸡米花', 11.00, 3),
  (7004, 5002, 1008, '巧克力布朗尼', 11.00, 2),
  (7005, 5003, 1007, '杨枝甘露', 12.00, 2),
  (7006, 5003, 1005, '炸鸡翅（3 只）', 9.00, 1);

INSERT INTO `review` (id, order_id, user_id, product_id, rating, content, create_time) VALUES
  (6001, 5001, 2, 1001, 5, '演示评价：牛肉面汤头很浓，推荐！', '2026-12-15 13:00:00');

INSERT INTO `banner` (id, title, image_url, link_url, sort, status) VALUES
  (1, '今日推荐：红烧牛肉面', '/files/seed/banner-1.jpg', 1001, 1, 'SHOW'),
  (2, '午餐特价：香酥鸡腿饭', '/files/seed/banner-2.jpg', 1002, 2, 'SHOW'),
  (3, '甜品时刻：第二份半价', '/files/seed/banner-3.jpg', 1007, 3, 'SHOW');

-- 让自增 id 从种子数据之后继续
ALTER TABLE `user` AUTO_INCREMENT = 1000;
ALTER TABLE `product` AUTO_INCREMENT = 2000;
ALTER TABLE `orders` AUTO_INCREMENT = 5010;
ALTER TABLE `order_item` AUTO_INCREMENT = 7010;
ALTER TABLE `review` AUTO_INCREMENT = 6010;
