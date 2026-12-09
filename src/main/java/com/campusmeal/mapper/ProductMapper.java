package com.campusmeal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusmeal.model.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
