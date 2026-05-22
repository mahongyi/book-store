package com.bookstore.book.dto;

import lombok.Data;

@Data
public class BookQueryDTO {

    private Long categoryId;

    private String keyword;

    private String sortBy;

    private String sortDir;

    private Integer page = 1;

    private Integer pageSize = 20;
}
