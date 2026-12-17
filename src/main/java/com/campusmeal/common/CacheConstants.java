package com.campusmeal.common;

/**
 * Redis 缓存 key 约定：统一前缀 campusmeal:。
 * 读多写少的数据走缓存：先查缓存，没有再查数据库并写入；
 * 数据变更后删除受影响的 key。不确定该删哪些 key 的数据不缓存。
 */
public class CacheConstants {

    /** 缓存过期时间（秒），兜底防脏数据 */
    public static final long TTL_SECONDS = 600;

    /** 轮播图列表：campusmeal:banner:list */
    public static final String BANNER_LIST_KEY = "campusmeal:banner:list";

    /** 菜品详情：campusmeal:product:{id} */
    public static final String PRODUCT_DETAIL_PREFIX = "campusmeal:product:";

    /** 菜品列表：campusmeal:product:list:{keyword}:{category}:{sort}:{page}:{size} */
    public static final String PRODUCT_LIST_PREFIX = "campusmeal:product:list:";

    /** 全站热销榜：campusmeal:recommend:hot:{limit} */
    public static final String RECOMMEND_HOT_PREFIX = "campusmeal:recommend:hot:";

    /** 个性化推荐：campusmeal:recommend:user:{userId}:{limit} */
    public static final String RECOMMEND_USER_PREFIX = "campusmeal:recommend:user:";
}
