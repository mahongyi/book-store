package com.bookstore.category.service.impl;

import com.bookstore.category.entity.Category;
import com.bookstore.category.mapper.CategoryMapper;
import com.bookstore.category.service.CategoryService;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<Category> getCategoryTree() {
        List<Category> roots = categoryMapper.findRootCategories();
        for (Category root : roots) {
            root.setChildren(categoryMapper.findChildren(root.getId()));
        }
        return roots;
    }

    @Override
    public Category getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "category not found");
        }
        return category;
    }
}
