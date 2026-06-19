USE cyberstudent;

DELETE FROM hocsinh;
DELETE FROM lophoc;
DELETE FROM giaovien;

INSERT INTO giaovien (ma_gv, ten_gv, tuoi, ngay_vao_lam, ghichu) VALUES 
('GV01', N'Nguyễn Huy Hoàng', 35, '2020-09-05', N'Tổ trưởng Toán'),
('GV02', N'Vũ Thùy Dương', 28, '2021-09-05', N'Giáo viên Lý'),
('GV03', N'Nguyễn Văn Anh', 40, '2015-09-05', N'Tổ trưởng Hóa');

INSERT INTO lophoc (ma_lop, ten_lop, ma_giangvien, so_hoc_sinh, loai_lop, ghichu) VALUES 
('L01', N'Lớp 10A1', 'GV01', 40, 1, N'Lớp chọn Toán'),
('L02', N'Lớp 10A2', 'GV01', 35, 0, N'Lớp cơ bản'),
('L03', N'Lớp 11B1', 'GV02', 38, 1, N'Lớp chọn Lý'),
('L04', N'Lớp 11B2', 'GV02', 36, 0, N'Lớp cơ bản'),
('L05', N'Lớp 12C1', 'GV03', 42, 1, N'Lớp chọn Hóa');

INSERT INTO hocsinh (ma_hs, ten_hs, ma_lop, ngay_sinh, ghichu) VALUES 
('HS01', N'Trần Bảo Nam', 'L01', '2008-01-15', N'Học sinh giỏi'),
('HS02', N'Lê Thùy Chi', 'L01', '2008-05-20', N'Học sinh khá'),
('HS03', N'Phạm Gia Huy', 'L02', '2008-08-10', N'Học sinh trung bình'),
('HS04', N'Hoàng Mỹ Linh', 'L03', '2007-03-25', N'Học sinh giỏi'),
('HS05', N'Vũ Đức Kiên', 'L03', '2007-11-05', N'Học sinh khá'),
('HS06', N'Đặng Thu Thảo', 'L04', '2007-06-12', N'Học sinh trung bình'),
('HS07', N'Ngô Thanh Vân', 'L05', '2006-02-28', N'Học sinh giỏi'),
('HS08', N'Đỗ Hoàng Long', 'L05', '2006-09-15', N'Học sinh tiên tiến');
