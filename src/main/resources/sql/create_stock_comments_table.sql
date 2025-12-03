-- SQL DDL for the stock comments table used by the application.
-- Option A (권장): 주식 종목 테이블과 동일한 DB/스키마에 생성해 외래키 무결성을 보장합니다.
--   이 경우 USE <stock_db>; 이후 아래 CREATE TABLE만 실행하면 됩니다.

CREATE TABLE IF NOT EXISTS stock_comments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    stock_id BIGINT NOT NULL,
    author VARCHAR(50) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_stock_comment_stock
        FOREIGN KEY (stock_id) REFERENCES stocks (id)
        ON DELETE CASCADE,
    INDEX idx_stock_comment_stock_created_at (stock_id, created_at)
);

-- Option B (다른 DB/스키마에 별도 저장을 원하는 경우):
--   1) 종목 DB 스키마 이름을 stock_db, 댓글 DB 스키마 이름을 comment_db 라 가정합니다.
--   2) 두 스키마 모두 동일한 MySQL 인스턴스/InnoDB 이어야 교차 스키마 FK가 동작합니다.
--   3) stock_db.stocks 의 PK(id)와 연결되며, stock_db 이름은 실제 운영 스키마명으로 바꿔주세요.

-- 예시:
-- CREATE DATABASE IF NOT EXISTS comment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE comment_db;
-- CREATE TABLE IF NOT EXISTS stock_comments (
--     id BIGINT NOT NULL AUTO_INCREMENT,
--     stock_id BIGINT NOT NULL,
--     author VARCHAR(50) NOT NULL,
--     content VARCHAR(1000) NOT NULL,
--     password_hash VARCHAR(100) NOT NULL,
--     created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
--     PRIMARY KEY (id),
--     CONSTRAINT fk_stock_comment_stock
--         FOREIGN KEY (stock_id) REFERENCES stock_db.stocks (id)
--         ON DELETE CASCADE,
--     INDEX idx_stock_comment_stock_created_at (stock_id, created_at)
-- );
