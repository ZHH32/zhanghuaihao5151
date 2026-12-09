package com.campusmeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusmeal.common.BannerListVO;
import com.campusmeal.common.CacheConstants;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.mapper.BannerMapper;
import com.campusmeal.model.Banner;
import com.campusmeal.model.dto.BannerDTO;
import com.campusmeal.model.vo.BannerVO;
import com.campusmeal.service.BannerService;
import com.campusmeal.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** 轮播图业务：前台展示（缓存），商家管理（变更后删缓存） */
@Slf4j
@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    @SuppressWarnings("unchecked")
    public List<BannerVO> showList() {
        Object cached = redisUtil.get(CacheConstants.BANNER_LIST_KEY);
        if (cached != null) {
            log.info("缓存命中，不再查数据库：key={}", CacheConstants.BANNER_LIST_KEY);
            return ((BannerListVO) cached).getList();
        }
        log.info("缓存未命中，查询数据库：key={}", CacheConstants.BANNER_LIST_KEY);

        List<Banner> banners = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, "SHOW")
                .orderByAsc(Banner::getSort));
        List<BannerVO> vo = banners.stream()
                .map(b -> new BannerVO(b.getId(), b.getTitle(), b.getImageUrl(), b.getLinkUrl()))
                .toList();
        // 用包装类型存缓存：顶层 List 直接存/读会遇到类型还原问题
        redisUtil.set(CacheConstants.BANNER_LIST_KEY, new BannerListVO(vo), CacheConstants.TTL_SECONDS);
        return vo;
    }

    @Override
    public List<BannerVO> adminList() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)).stream()
                .map(b -> new BannerVO(b.getId(), b.getTitle(), b.getImageUrl(), b.getLinkUrl()))
                .toList();
    }

    @Override
    public BannerVO create(BannerDTO dto) {
        Banner banner = new Banner();
        applyDto(banner, dto);
        banner.setCreateTime(LocalDateTime.now());
        bannerMapper.insert(banner);

        evictBannerCache();
        log.info("轮播图新增成功：bannerId={}, title={}", banner.getId(), banner.getTitle());
        return new BannerVO(banner.getId(), banner.getTitle(), banner.getImageUrl(), banner.getLinkUrl());
    }

    @Override
    public void update(Long id, BannerDTO dto) {
        Banner banner = requireBanner(id);
        applyDto(banner, dto);
        bannerMapper.updateById(banner);

        evictBannerCache();
        log.info("轮播图修改成功：bannerId={}", id);
    }

    @Override
    public void delete(Long id) {
        requireBanner(id);
        bannerMapper.deleteById(id);

        evictBannerCache();
        log.info("轮播图删除成功：bannerId={}", id);
    }

    // ---------- 私有方法 ----------

    private Banner requireBanner(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(404, "轮播图不存在");
        }
        return banner;
    }

    private void applyDto(Banner banner, BannerDTO dto) {
        banner.setTitle(dto.getTitle());
        banner.setImageUrl(dto.getImageUrl());
        banner.setLinkUrl(dto.getLinkUrl());
        banner.setSort(dto.getSort());
        banner.setStatus(dto.getStatus());
    }

    /** 轮播图变更后删除前台列表缓存 */
    private void evictBannerCache() {
        redisUtil.delete(CacheConstants.BANNER_LIST_KEY);
    }
}
