package com.campusmeal.service;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.model.dto.ReviewDTO;
import com.campusmeal.model.vo.ReviewVO;

/** 评价业务：订单完成后一单一评 */
public interface ReviewService {

    ReviewVO create(LoginUser loginUser, ReviewDTO dto);

    /** 某菜品的评价列表，时间倒序分页 */
    PageVO<ReviewVO> listByProduct(Long productId, long page, long size);
}
