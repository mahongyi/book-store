package com.bookstore.book.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BookVO {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publishDate;
    private String language;
    private Integer pageCount;
    private String description;
    private String coverImageUrl;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private Integer salesCount;
}
