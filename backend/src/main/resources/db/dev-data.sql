-- Admin user (password: admin123)
-- BCrypt hash for 'admin123'
INSERT INTO `user` (`username`, `password_hash`, `email`, `phone`, `role`, `status`)
VALUES ('admin', '$2a$12$SGXaGTVL6kPSicFolfSEEur6unQiCgG73wv9aecNlTRavKGwfHDjW', 'admin@bookstore.com', '13800000000', 'ADMIN', 1);

-- Test customer (password: test123)
INSERT INTO `user` (`username`, `password_hash`, `email`, `phone`, `role`, `status`)
VALUES ('testuser', '$2a$12$TvQcAwlEu8SBm5Y2uDZ3Y.T.DbVKhvqDwxbTUFuBAhTYHjoqFRAEG', 'test@bookstore.com', '13900000000', 'CUSTOMER', 1);

-- Categories (parent categories)
INSERT INTO `category` (`id`, `parent_id`, `name`, `sort_order`) VALUES
(1, NULL, '文学', 1),
(2, NULL, '科技', 2),
(3, NULL, '教育', 3),
(4, NULL, '生活', 4),
(5, NULL, '经管', 5),
(6, NULL, '少儿', 6);

-- Sub-categories
INSERT INTO `category` (`id`, `parent_id`, `name`, `sort_order`) VALUES
(7, 1, '小说', 1),
(8, 1, '散文', 2),
(9, 1, '诗歌', 3),
(10, 2, '计算机', 1),
(11, 2, '自然科学', 2),
(12, 2, '医学', 3),
(13, 3, '教材', 1),
(14, 3, '教辅', 2),
(15, 4, '烹饪', 1),
(16, 4, '家居', 2),
(17, 5, '管理', 1),
(18, 5, '金融', 2);

-- Sample books
INSERT INTO `book` (`id`, `category_id`, `isbn`, `title`, `author`, `publisher`, `publish_date`, `description`, `price`, `discount_price`, `stock_quantity`, `sales_count`) VALUES
(1, 7, '9787544291163', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2017-08-01', '《百年孤独》是魔幻现实主义文学的代表作，描写了布恩迪亚家族七代人的传奇故事', 55.00, 39.50, 100, 520),
(2, 7, '9787020002207', '红楼梦', '曹雪芹', '人民文学出版社', '1996-12-01', '中国古典四大名著之一', 59.70, 49.90, 80, 380),
(3, 7, '9787544253994', '三体', '刘慈欣', '重庆出版社', '2008-01-01', '中国科幻文学的里程碑之作', 93.00, 69.80, 150, 1200),
(4, 8, '9787020070671', '活着', '余华', '作家出版社', '2012-08-01', '讲述了农村人福贵悲惨的人生遭遇', 35.00, 28.00, 120, 890),
(5, 10, '9787115546089', 'Java核心技术 卷I', '凯·S·霍斯特曼', '机械工业出版社', '2022-05-01', 'Java领域经典入门书籍', 149.00, 119.00, 60, 450),
(6, 10, '9787115597494', '深入理解Java虚拟机', '周志明', '机械工业出版社', '2022-08-01', '全面理解JVM核心技术', 129.00, 99.00, 90, 680),
(7, 10, '9787115428026', 'Spring实战 第6版', '克雷格·沃斯', '人民邮电出版社', '2022-01-01', 'Spring框架权威指南', 89.00, 69.00, 70, 320),
(8, 10, '9787302572581', '算法导论 第4版', 'CLRS', '清华大学出版社', '2022-12-01', '计算机算法经典教材', 128.00, 99.00, 40, 210),
(9, 11, '9787030724078', '时间简史', '史蒂芬·霍金', '科学出版社', '2023-01-01', '探索时间和空间核心秘密', 68.00, 52.00, 85, 560),
(10, 7, '9787544270878', '小王子', '安托万·德·圣埃克苏佩里', '人民文学出版社', '2015-06-01', '一个永不过时的童话', 32.00, 25.00, 200, 780);

-- Reset auto-increment sequences
ALTER TABLE `category` ALTER COLUMN `id` RESTART WITH 19;
ALTER TABLE `book` ALTER COLUMN `id` RESTART WITH 11;
ALTER TABLE `user` ALTER COLUMN `id` RESTART WITH 3;
