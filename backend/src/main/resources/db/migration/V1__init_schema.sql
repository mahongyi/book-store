-- ============================
-- 1. User
-- ============================
CREATE TABLE `user` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username`      VARCHAR(50) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `email`         VARCHAR(100) NOT NULL UNIQUE,
    `phone`         VARCHAR(20),
    `avatar_url`    VARCHAR(500),
    `role`          VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '1=active, 0=disabled',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_email (`email`),
    INDEX idx_user_username (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 2. Address
-- ============================
CREATE TABLE `user_address` (
    `id`             BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`        BIGINT NOT NULL,
    `receiver_name`  VARCHAR(50) NOT NULL,
    `receiver_phone` VARCHAR(20) NOT NULL,
    `province`       VARCHAR(50),
    `city`           VARCHAR(50),
    `district`       VARCHAR(50),
    `detail_address` VARCHAR(255) NOT NULL,
    `is_default`     TINYINT NOT NULL DEFAULT 0,
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    INDEX idx_address_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 3. Category
-- ============================
CREATE TABLE `category` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `parent_id`   BIGINT DEFAULT NULL,
    `name`        VARCHAR(100) NOT NULL,
    `description` VARCHAR(500),
    `sort_order`  INT NOT NULL DEFAULT 0,
    `is_active`   TINYINT NOT NULL DEFAULT 1,
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`parent_id`) REFERENCES `category`(`id`) ON DELETE SET NULL,
    INDEX idx_category_parent (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 4. Book
-- ============================
CREATE TABLE `book` (
    `id`              BIGINT AUTO_INCREMENT PRIMARY KEY,
    `category_id`     BIGINT,
    `isbn`            VARCHAR(17) NOT NULL UNIQUE,
    `title`           VARCHAR(255) NOT NULL,
    `author`          VARCHAR(255) NOT NULL,
    `publisher`       VARCHAR(255),
    `publish_date`    DATE,
    `language`        VARCHAR(20) DEFAULT 'Chinese',
    `page_count`      INT,
    `description`     TEXT,
    `cover_image_url` VARCHAR(500),
    `price`           DECIMAL(10,2) NOT NULL,
    `discount_price`  DECIMAL(10,2) DEFAULT NULL,
    `stock_quantity`  INT NOT NULL DEFAULT 0,
    `sales_count`     INT NOT NULL DEFAULT 0,
    `is_active`       TINYINT NOT NULL DEFAULT 1,
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL,
    INDEX idx_book_category (`category_id`),
    INDEX idx_book_title (`title`),
    INDEX idx_book_author (`author`),
    INDEX idx_book_isbn (`isbn`),
    FULLTEXT INDEX ft_book_search (`title`, `author`, `description`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 5. Cart Item
-- ============================
CREATE TABLE `cart_item` (
    `id`         BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`    BIGINT NOT NULL,
    `book_id`    BIGINT NOT NULL,
    `quantity`   INT NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    UNIQUE KEY uk_user_book (`user_id`, `book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 6. Order
-- ============================
CREATE TABLE `book_order` (
    `id`               BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no`         VARCHAR(32) NOT NULL UNIQUE,
    `user_id`          BIGINT NOT NULL,
    `address_snapshot` JSON,
    `total_amount`     DECIMAL(12,2) NOT NULL,
    `discount_amount`  DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `payment_amount`   DECIMAL(12,2) NOT NULL,
    `order_status`     VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    `payment_method`   VARCHAR(20) DEFAULT NULL,
    `payment_time`     DATETIME DEFAULT NULL,
    `remark`           VARCHAR(500),
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    INDEX idx_order_user (`user_id`),
    INDEX idx_order_no (`order_no`),
    INDEX idx_order_status (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 7. Order Item
-- ============================
CREATE TABLE `order_item` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_id`      BIGINT NOT NULL,
    `book_id`       BIGINT NOT NULL,
    `book_snapshot` JSON,
    `quantity`      INT NOT NULL,
    `unit_price`    DECIMAL(10,2) NOT NULL,
    `subtotal`      DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (`order_id`) REFERENCES `book_order`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`),
    INDEX idx_order_item_order (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 8. Inventory Log
-- ============================
CREATE TABLE `inventory_log` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id`       BIGINT NOT NULL,
    `change_type`   VARCHAR(30) NOT NULL,
    `quantity`      INT NOT NULL COMMENT 'positive=increase, negative=decrease',
    `reference_id`  BIGINT DEFAULT NULL,
    `note`          VARCHAR(255),
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`),
    INDEX idx_inventory_book (`book_id`),
    INDEX idx_inventory_time (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================
-- 9. Review
-- ============================
CREATE TABLE `review` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id`     BIGINT NOT NULL,
    `user_id`     BIGINT NOT NULL,
    `order_id`    BIGINT NOT NULL,
    `rating`      TINYINT NOT NULL COMMENT '1-5',
    `content`     TEXT,
    `is_approved` TINYINT NOT NULL DEFAULT 1,
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`order_id`) REFERENCES `book_order`(`id`),
    UNIQUE KEY uk_user_book_order (`user_id`, `book_id`, `order_id`),
    INDEX idx_review_book (`book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
