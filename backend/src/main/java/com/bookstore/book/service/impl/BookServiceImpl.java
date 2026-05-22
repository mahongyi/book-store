package com.bookstore.book.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.book.dto.BookQueryDTO;
import com.bookstore.book.dto.BookVO;
import com.bookstore.book.entity.Book;
import com.bookstore.book.mapper.BookMapper;
import com.bookstore.book.service.BookService;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;

    @Override
    public IPage<BookVO> getBooks(BookQueryDTO query) {
        Page<BookVO> page = new Page<>(query.getPage(), query.getPageSize());

        if (query.getCategoryId() != null) {
            return bookMapper.selectPageByCategory(page, query.getCategoryId());
        }

        return bookMapper.selectBestSellers(page);
    }

    @Override
    public BookVO getBookById(Long id) {
        BookVO bookVO = bookMapper.selectBookVOById(id);
        if (bookVO == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        return bookVO;
    }

    @Override
    public IPage<BookVO> searchBooks(String keyword, Integer page, Integer pageSize) {
        return bookMapper.searchByKeyword(new Page<>(page, pageSize), keyword);
    }
}
