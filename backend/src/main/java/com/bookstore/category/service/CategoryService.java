package com.bookstore.category.service;

import com.bookstore.category.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> getCategoryTree();

    Category getCategoryById(Long id);
}
