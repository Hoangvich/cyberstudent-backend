import pandas as pd

# Data with correct headers
data = {
    'Mã học sinh': ['HS998', 'HS999'],
    'Tên học sinh': ['Lê Hữu Test 1', 'Phạm Thị Test 2'],
    'Ngày sinh': ['15-05-2010', '20-11-2010'],
    'Mã lớp': ['L01', 'L02'],
    'Ghi chú': ['Học sinh mới', 'Chuyển trường']
}

df = pd.DataFrame(data)
df.to_excel('c:/Users/nguye/Desktop/hocsinh_dungcot.xlsx', index=False)
print("Created c:/Users/nguye/Desktop/hocsinh_dungcot.xlsx")
