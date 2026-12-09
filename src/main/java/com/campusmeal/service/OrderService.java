package com.campusmeal.service;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.model.dto.OrderDTO;
import com.campusmeal.model.vo.OrderVO;
import com.campusmeal.model.vo.IdStatusVO;

/** 订单业务：顾客下单/查看/确认取餐，商家接单 */
public interface OrderService {

    /** 下单：服务端按价格快照计算总价并扣库存 */
    IdStatusVO create(LoginUser loginUser, OrderDTO dto);

    /** 我的订单（含明细），时间倒序分页 */
    PageVO<OrderVO> myList(Long userId, long page, long size);

    /** 确认取餐：ACCEPTED → DONE */
    void confirm(LoginUser loginUser, Long id);

    /** 商家订单列表，可按状态筛选 */
    PageVO<OrderVO> adminList(String status, long page, long size);

    /** 商家接单：PENDING → ACCEPTED */
    void accept(Long id);
}
