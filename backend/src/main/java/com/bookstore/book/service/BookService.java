package com.bookstore.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.book.dto.BookQueryDTO;
import com.bookstore.book.dto.BookVO;

public interface BookService {

    IPage<BookVO> getBooks(BookQueryDTO query);

    BookVO getBookById(Long id);

    IPage<BookVO> searchBooks(String keyword, Integer page, Integer pageSize);
}
