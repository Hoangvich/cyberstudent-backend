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

with open('insert_logical.sql', 'w', encoding='utf-8') as f:
    f.write('USE cyberstudent;\n\n')
    f.write('DELETE FROM hocsinh;\n')
    f.write('DELETE FROM lophoc;\n')
    f.write('DELETE FROM giaovien;\n\n')

    # Generate 15 Teachers
    f.write('-- Insert 15 Giao Vien\n')
    for i in range(1, 16):
        ma_gv = f"GV{i:02d}"
        ten_gv = get_random_name()
        tuoi = random.randint(28, 55)
        ngay_vao_lam = get_random_date(2010, 2023)
        ghichu = random.choice(["Giáo viên dạy Giỏi", "Giáo viên chủ nhiệm", "Tổ trưởng bộ môn", ""])
        f.write(f"INSERT INTO giaovien (ma_gv, ten_gv, tuoi, ngay_vao_lam, ghichu) VALUES ('{ma_gv}', N'{ten_gv}', {tuoi}, '{ngay_vao_lam}', N'{ghichu}');\n")

    f.write('\n')

    # Generate 15 Classes
    f.write('-- Insert 15 Lop Hoc\n')
    classes = []
    # 5 classes for each grade
    for grade in [10, 11, 12]:
        for c in range(1, 6):
            classes.append(f"{grade}A{c}")
            
    for i in range(1, 16):
        ma_lop = f"L{i:02d}"
        ten_lop = f"Lớp {classes[i-1]}"
        ma_gv = f"GV{i:02d}" # Each teacher is assigned to one class
        so_hs = random.randint(35, 42)
        loai_lop = 1 if classes[i-1].endswith('1') else 0 # A1 is the selected class
        ghichu = "Lớp chọn" if loai_lop == 1 else "Lớp cơ bản"
        f.write(f"INSERT INTO lophoc (ma_lop, ten_lop, ma_giangvien, so_hoc_sinh, loai_lop, ghichu) VALUES ('{ma_lop}', N'{ten_lop}', '{ma_gv}', {so_hs}, {loai_lop}, N'{ghichu}');\n")

    f.write('\n')

    # Generate Students
    f.write('-- Insert Hoc Sinh\n')
    hs_index = 1
    for i in range(1, 16):
        ma_lop = f"L{i:02d}"
        grade = 10 if i <= 5 else (11 if i <= 10 else 12)
        birth_year = 2026 - grade - 6 # E.g. Grade 10 -> 2026 - 16 = 2010
        
        # 35-42 students per class
        num_students = random.randint(35, 42)
        for _ in range(num_students):
            ma_hs = f"HS{hs_index:03d}"
            ten_hs = get_random_name()
            ngay_sinh = get_random_date(birth_year, birth_year)
            ghichu = random.choice(["Học sinh giỏi", "Học sinh tiên tiến", "Học sinh trung bình", ""])
            f.write(f"INSERT INTO hocsinh (ma_hs, ten_hs, ma_lop, ngay_sinh, ghichu) VALUES ('{ma_hs}', N'{ten_hs}', '{ma_lop}', '{ngay_sinh}', N'{ghichu}');\n")
            hs_index += 1

