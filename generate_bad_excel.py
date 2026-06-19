import pandas as pd

# Data with incorrect headers (e.g. 'Mã sinh viên' instead of 'Mã học sinh', missing 'Mã lớp')
data = {
    'Mã sinh viên': ['HS001', 'HS002'],
    'Tên học sinh': ['Nguyễn Văn A', 'Trần Thị B'],
    'Năm sinh': ['2010-01-01', '2010-02-02'],
    'Lớp': ['L01', 'L02'],
    'Ghi chú': ['Khá', 'Giỏi']
}

df = pd.DataFrame(data)
df.to_excel('c:/Users/nguye/Desktop/hocsinh_saicot.xlsx', index=False)
print("Created c:/Users/nguye/Desktop/hocsinh_saicot.xlsx")
