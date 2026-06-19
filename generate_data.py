import random
from datetime import datetime, timedelta

def get_random_date(start_year, end_year):
    start = datetime(start_year, 1, 1)
    end = datetime(end_year, 12, 31)
    delta = end - start
    random_days = random.randint(0, delta.days)
    return (start + timedelta(days=random_days)).strftime('%Y-%m-%d')

first_names = ["Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Vũ", "Đặng", "Bùi", "Đỗ", "Hồ", "Ngô", "Dương", "Lý"]
middle_names = ["Văn", "Thị", "Bảo", "Thùy", "Gia", "Mỹ", "Đức", "Thu", "Thanh", "Hoàng", "Minh", "Kim", "Huy"]
last_names = ["Nam", "Chi", "Huy", "Linh", "Kiên", "Thảo", "Vân", "Long", "Tú", "Tùng", "Tâm", "Hoàng", "Bảo", "Anh", "Đức"]

def get_random_name():
    return f"{random.choice(first_names)} {random.choice(middle_names)} {random.choice(last_names)}"

with open('insert_large.sql', 'w', encoding='utf-8') as f:
    f.write('USE cyberstudent;\n\n')
    f.write('DELETE FROM hocsinh;\n')
    f.write('DELETE FROM lophoc;\n')
    f.write('DELETE FROM giaovien;\n\n')

    # Generate 50 Teachers
    f.write('-- Insert 50 Giao Vien\n')
    for i in range(1, 51):
        ma_gv = f"GV{i:03d}"
        ten_gv = get_random_name()
        tuoi = random.randint(25, 55)
        ngay_vao_lam = get_random_date(2010, 2023)
        ghichu = random.choice(["Giáo viên dạy Giỏi", "Giáo viên chủ nhiệm", "Tổ trưởng bộ môn", ""])
        f.write(f"INSERT INTO giaovien (ma_gv, ten_gv, tuoi, ngay_vao_lam, ghichu) VALUES ('{ma_gv}', N'{ten_gv}', {tuoi}, '{ngay_vao_lam}', N'{ghichu}');\n")

    f.write('\n')

    # Generate 100 Classes
    f.write('-- Insert 100 Lop Hoc\n')
    for i in range(1, 101):
        ma_lop = f"L{i:03d}"
        grade = random.choice([10, 11, 12])
        char = random.choice(['A', 'B', 'C', 'D'])
        class_num = random.randint(1, 10)
        ten_lop = f"Lớp {grade}{char}{class_num}"
        ma_gv = f"GV{random.randint(1, 50):03d}"
        so_hs = random.randint(30, 45)
        loai_lop = random.choice([0, 1])
        ghichu = random.choice(["Lớp chọn", "Lớp cơ bản", "Lớp học phụ đạo", ""])
        f.write(f"INSERT INTO lophoc (ma_lop, ten_lop, ma_giangvien, so_hoc_sinh, loai_lop, ghichu) VALUES ('{ma_lop}', N'{ten_lop}', '{ma_gv}', {so_hs}, {loai_lop}, N'{ghichu}');\n")

    f.write('\n')

    # Generate 1500 Students
    f.write('-- Insert 1500 Hoc Sinh\n')
    for i in range(1, 1501):
        ma_hs = f"HS{i:04d}"
        ten_hs = get_random_name()
        ma_lop = f"L{random.randint(1, 100):03d}"
        ngay_sinh = get_random_date(2005, 2008)
        ghichu = random.choice(["Học sinh giỏi", "Học sinh tiên tiến", "Học sinh trung bình", "Học sinh cá biệt", ""])
        f.write(f"INSERT INTO hocsinh (ma_hs, ten_hs, ma_lop, ngay_sinh, ghichu) VALUES ('{ma_hs}', N'{ten_hs}', '{ma_lop}', '{ngay_sinh}', N'{ghichu}');\n")

