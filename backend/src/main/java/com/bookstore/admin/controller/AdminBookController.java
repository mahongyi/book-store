package com.bookstore.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.book.dto.BookVO;
import com.bookstore.book.entity.Book;
import com.bookstore.book.mapper.BookMapper;
import com.bookstore.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/books")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminBookController {

    private final BookMapper bookMapper;

    @GetMapping
    public Result<IPage<BookVO>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(bookMapper.selectAdminPage(new Page<>(page, pageSize)));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Book book) {
        bookMapper.insert(book);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Book book) {
        book.setId(id);
        bookMapper.updateById(book);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Book> getById(@PathVariable Long id) {
        return Result.success(bookMapper.selectById(id));
    }
}
