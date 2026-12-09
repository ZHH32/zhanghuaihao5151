package com.campusmeal.common;

import com.campusmeal.model.vo.BannerVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 轮播图缓存的包装类型：Redis 缓存的顶层值用具体包装类（同 PageVO），
 * 反序列化时才能根据 JSON 里的类型信息还原为 List&lt;BannerVO&gt;。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerListVO {
    private List<BannerVO> list;
}
