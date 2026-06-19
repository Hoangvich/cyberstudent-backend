-- Chay mot lan trong MySQL (database cyberstudent) neu chua co bang dang nhap.
-- Schema nay khop voi entity UserAccount hien tai: nguoidung.role_id -> role.id.
CREATE TABLE IF NOT EXISTS nguoidung (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role_id BIGINT NULL,
    ma_gv VARCHAR(20) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_nguoidung_username (username),
    UNIQUE KEY uk_nguoidung_ma_gv (ma_gv),
    KEY idx_nguoidung_role_id (role_id),
    CONSTRAINT fk_nguoidung_role FOREIGN KEY (role_id) REFERENCES role(id)
);
