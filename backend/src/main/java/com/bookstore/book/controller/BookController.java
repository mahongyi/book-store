package com.bookstore.book.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.book.dto.BookQueryDTO;
import com.bookstore.book.dto.BookVO;
import com.bookstore.book.service.BookService;
import com.bookstore.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public Result<IPage<BookVO>> getBooks(BookQueryDTO query) {
        return Result.success(bookService.getBooks(query));
    }

    @GetMapping("/{id}")
    public Result<BookVO> getBookById(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    @GetMapping("/search")
    public Result<IPage<BookVO>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(bookService.searchBooks(keyword, page, pageSize));
    }
}
