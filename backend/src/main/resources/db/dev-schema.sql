-- H2 dev schema (MySQL compatibility mode)
-- Note: H2 in MODE=MYSQL supports most MySQL syntax

CREATE TABLE IF NOT EXISTS `user` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username`      VARCHAR(50) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `email`         VARCHAR(100) NOT NULL UNIQUE,
    `phone`         VARCHAR(20),
    `avatar_url`    VARCHAR(500),
    `role`          VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    `status`        TINYINT NOT NULL DEFAULT 1,
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_user_email ON `user`(`email`);
CREATE INDEX IF NOT EXISTS idx_user_username ON `user`(`username`);

CREATE TABLE IF NOT EXISTS `user_address` (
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
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS `category` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `parent_id`   BIGINT DEFAULT NULL,
    `name`        VARCHAR(100) NOT NULL,
    `description` VARCHAR(500),
    `sort_order`  INT NOT NULL DEFAULT 0,
    `is_active`   TINYINT NOT NULL DEFAULT 1,
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`parent_id`) REFERENCES `category`(`id`) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS `book` (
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
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS idx_book_category ON `book`(`category_id`);
CREATE INDEX IF NOT EXISTS idx_book_title ON `book`(`title`);
CREATE INDEX IF NOT EXISTS idx_book_author ON `book`(`author`);
CREATE INDEX IF NOT EXISTS idx_book_isbn ON `book`(`isbn`);

CREATE TABLE IF NOT EXISTS `cart_item` (
    `id`         BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`    BIGINT NOT NULL,
    `book_id`    BIGINT NOT NULL,
    `quantity`   INT NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_user_book` (`user_id`, `book_id`)
);

CREATE TABLE IF NOT EXISTS `book_order` (
    `id`               BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no`         VARCHAR(32) NOT NULL UNIQUE,
    `user_id`          BIGINT NOT NULL,
    `address_snapshot` TEXT,
    `total_amount`     DECIMAL(12,2) NOT NULL,
    `discount_amount`  DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `payment_amount`   DECIMAL(12,2) NOT NULL,
    `order_status`     VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    `payment_method`   VARCHAR(20) DEFAULT NULL,
    `payment_time`     DATETIME DEFAULT NULL,
    `remark`           VARCHAR(500),
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);

CREATE TABLE IF NOT EXISTS `order_item` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_id`      BIGINT NOT NULL,
    `book_id`       BIGINT NOT NULL,
    `book_snapshot` TEXT,
    `quantity`      INT NOT NULL,
    `unit_price`    DECIMAL(10,2) NOT NULL,
    `subtotal`      DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (`order_id`) REFERENCES `book_order`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
);

CREATE TABLE IF NOT EXISTS `inventory_log` (
    `id`            BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id`       BIGINT NOT NULL,
    `change_type`   VARCHAR(30) NOT NULL,
    `quantity`      INT NOT NULL,
    `reference_id`  BIGINT DEFAULT NULL,
    `note`          VARCHAR(255),
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
);

CREATE TABLE IF NOT EXISTS `review` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `book_id`     BIGINT NOT NULL,
    `user_id`     BIGINT NOT NULL,
    `order_id`    BIGINT NOT NULL,
    `rating`      TINYINT NOT NULL,
    `content`     TEXT,
    `is_approved` TINYINT NOT NULL DEFAULT 1,
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`order_id`) REFERENCES `book_order`(`id`),
    UNIQUE KEY `uk_user_book_order` (`user_id`, `book_id`, `order_id`)
);

CREATE TABLE IF NOT EXISTS `payment_record` (
    `id`              BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no`        VARCHAR(32) NOT NULL,
    `payment_method`  VARCHAR(20) NOT NULL,
    `trade_no`        VARCHAR(64) DEFAULT NULL,
    `total_amount`    DECIMAL(12,2) NOT NULL,
    `status`          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    `notify_data`     TEXT,
    `notify_time`     DATETIME DEFAULT NULL,
    `expire_time`     DATETIME DEFAULT NULL,
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_payment_order_no ON `payment_record`(`order_no`);
