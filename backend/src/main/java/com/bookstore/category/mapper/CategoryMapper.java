package com.bookstore.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bookstore.category.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    default List<Category> findRootCategories() {
        return selectList(Wrappers.<Category>lambdaQuery()
                .isNull(Category::getParentId)
                .eq(Category::getIsActive, 1)
                .orderByAsc(Category::getSortOrder));
    }

    default List<Category> findChildren(Long parentId) {
        return selectList(Wrappers.<Category>lambdaQuery()
                .eq(Category::getParentId, parentId)
                .eq(Category::getIsActive, 1)
                .orderByAsc(Category::getSortOrder));
    }
}
