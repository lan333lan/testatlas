package com.testatlas.catalog;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM category ORDER BY sort ASC")
    List<Category> findAll();

    @Select("SELECT * FROM category WHERE code = #{code}")
    Category findByCode(@Param("code") String code);
}
