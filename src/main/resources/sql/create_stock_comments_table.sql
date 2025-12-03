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