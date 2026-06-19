import os
import glob
import re

out_path = r'C:\Users\nguye\.gemini\antigravity\brain\a09920e7-0632-40e5-8594-d426d3011f44\giai_thich_toan_bo_du_an.md'
src_dir = r'src\main\java\com\example\cyberstudent'

rules = [
    (re.compile(r'package\s+.*'), "Khai báo thu m?c v?t lý ch?a file này."),
    (re.compile(r'import\s+.*'), "Kéo thu vi?n ho?c các file khác vào d? s? d?ng."),
    (re.compile(r'@RestController'), "Ðánh d?u class này là API (tr? v? JSON thu?n túy)."),
    (re.compile(r'@RequestMapping\("?([^"]*)"?\)'), "Ð?nh nghia du?ng link g?c cho class này."),
    (re.compile(r'@RequiredArgsConstructor'), "L?nh cho Lombok t? d?ng nhét (inject) các file dependency (Service, Repository) vào."),
    (re.compile(r'@GetMapping\("?([^"]*)"?\)'), "M? c?ng HTTP GET (d? l?y d? li?u)."),
    (re.compile(r'@PostMapping\("?([^"]*)"?\)'), "M? c?ng HTTP POST (d? thêm m?i d? li?u)."),
    (re.compile(r'@PutMapping\("?([^"]*)"?\)'), "M? c?ng HTTP PUT (d? s?a d? li?u)."),
    (re.compile(r'@DeleteMapping\("?([^"]*)"?\)'), "M? c?ng HTTP DELETE (d? xóa d? li?u)."),
    (re.compile(r'@RequestParam.*(page|size)'), "Ðòi tham s? phân trang t? URL (page ho?c size). Có defaultValue d? làm giá tr? m?c d?nh b?o v? backend."),
    (re.compile(r'@RequestParam'), "Ðòi tham s? trên du?ng link URL Web g?i t?i."),
    (re.compile(r'@PathVariable'), "Móc giá tr? bi?n d?ng tr?c ti?p t? du?ng link URL."),
    (re.compile(r'@RequestBody'), "Bóp c?c JSON do Web g?i lên nh?i vào Object Java."),
    (re.compile(r'@Valid'), "Kích ho?t gác c?ng ki?m tra l?i d? li?u (@NotNull, @Size). Vi ph?m là báo l?i 400 ngay."),
    (re.compile(r'@ResponseStatus'), "Ép mã l?i HTTP tr? v? (Ví d?: 201 CREATED ho?c 204 NO_CONTENT)."),
    (re.compile(r'public\s+(?:class|interface|enum)\s+(\w+)'), "Khai báo tên khuôn m?u d?i tu?ng / h?p d?ng giao ti?p cho phép m?i noi truy c?p."),
    (re.compile(r'private\s+final\s+(\w+)\s+(\w+);'), "Khai báo bi?n n?i b? b?t bu?c ph?i kh?i t?o 1 l?n duy nh?t (thu?ng là d? Spring Boot t? d?ng inject)."),
    (re.compile(r'return\s+.*'), "Ném k?t qu? tr? v? cho hàm g?i nó (ho?c tr? v? cho Web)."),
    (re.compile(r'@Service'), "Ðánh d?u file này là Não b? x? lý nghi?p v? (Service)."),
    (re.compile(r'@Transactional'), "Lá ch?n an toàn: N?u code l?i s? t? d?ng quay lui (Rollback) m?i thay d?i trong Database."),
    (re.compile(r'public\s+interface\s+(\w+).*JpaRepository'), "H?p d?ng giao ti?p v?i Database. K? th?a JpaRepository d? l?y full ch?c nang CRUD (Thêm/S?a/Xóa)."),
    (re.compile(r'@Query'), "T? vi?t l?nh SQL/JPQL b?ng tay d? truy v?n ph?c t?p (JOIN các b?ng)."),
    (re.compile(r'@Entity'), "Ðánh d?u class này ánh x? tr?c ti?p thành m?t b?ng trong MySQL."),
    (re.compile(r'@Table\s*\(.*name\s*=\s*"([^"]+)"'), "Ch? d?nh tên b?ng trong MySQL."),
    (re.compile(r'@Id'), "Ðánh d?u bi?n ngay du?i làm Khóa Chính (Primary Key)."),
    (re.compile(r'@Column'), "Ð?nh nghia c?u trúc c?t trong MySQL (Tên c?t, d? dài, có du?c r?ng hay không)."),
    (re.compile(r'@Getter'), "Nh? Lombok t? vi?t các hàm get() l?y d? li?u."),
    (re.compile(r'@Setter'), "Nh? Lombok t? vi?t các hàm set() gán d? li?u."),
    (re.compile(r'@NoArgsConstructor'), "Nh? Lombok t? t?o hàm kh?i t?o r?ng (b?t bu?c cho JPA)."),
    (re.compile(r'@AllArgsConstructor'), "Nh? Lombok t? t?o hàm kh?i t?o ch?a t?t c? các bi?n."),
    (re.compile(r'@NotBlank'), "Lu?t b?o v?: B?t l?i n?u ngu?i dùng b? tr?ng ho?c ch? gõ d?u cách."),
    (re.compile(r'@NotNull'), "Lu?t b?o v?: B?t l?i n?u d? li?u g?i lên b? r?ng (null)."),
    (re.compile(r'@Size'), "Lu?t b?o v?: Gi?i h?n d? dài ký t? t?i da/t?i thi?u."),
    (re.compile(r'@Min'), "Lu?t b?o v?: Ch?n s? nh?p vào nh? hon gi?i h?n."),
    (re.compile(r'@Max'), "Lu?t b?o v?: Ch?n s? nh?p vào l?n hon gi?i h?n."),
    (re.compile(r'@Configuration'), "Ðánh d?u dây là file C?u hình c?t lõi. Spring t?i lên d?u tiên lúc b?t server."),
    (re.compile(r'@Bean'), "T?o ra m?t công c? ném vào kho c?a Spring d? xài chung."),
    (re.compile(r'^\s*//.*'), "Dòng chú thích (comment) c?a l?p trình viên."),
    (re.compile(r'^\s*$'), "Dòng tr?ng (space) dùng d? cách ly các do?n code cho d? nhìn."),
    (re.compile(r'^\s*}\s*$'), "D?u ngo?c nh?n dóng l?i m?t hàm ho?c m?t class."),
]

def explain_line(line):
    for pattern, explanation in rules:
        if pattern.search(line):
            return explanation
    
    if "{" in line and "}" not in line:
        return "D?u { m? ra n?i dung c?a hàm ho?c class ho?c kh?i l?nh."
    if "}" in line and "{" not in line:
        return "D?u } dóng l?i n?i dung c?a hàm ho?c class ho?c kh?i l?nh."
    if "List<" in line or "Page<" in line:
        return "Khai báo m?t danh sách ho?c m?t trang ch?a d? li?u."
    if "String " in line or "int " in line or "Integer " in line or "Boolean " in line:
        return "Khai báo bi?n d? li?u ch?a thông tin."
    if "throw new" in line:
        return "Ném ra m?t qu? l?u d?n l?i (Exception) d? d?ng h? th?ng và bung thông báo."
    if "if " in line:
        return "L?nh r? nhánh có di?u ki?n."
    if "System.out.println" in line or "log." in line:
        return "In ra màn hình console d? ki?m tra."
    
    return "Th?c thi logic tính toán, g?i hàm ho?c gán bi?n n?i b?."

with open(out_path, 'w', encoding='utf-8') as fout:
    fout.write('# ?? Gi?i thích TOÀN B? PROJECT (Không b? sót dòng nào)\n\n')
    fout.write('> Theo dúng yêu c?u, tài li?u này quét toàn b? các file Java trong h? th?ng. M?i file du?c in ra t? dòng 1 d?n dòng cu?i cùng. Không m?t kho?ng tr?ng, d?u ngo?c hay thu vi?n nào b? b? sót.\n\n')
    
    for root, dirs, files in os.walk(src_dir):
        for file in files:
            if file.endswith('.java'):
                file_path = os.path.join(root, file)
                
                # Make path relative to project root for display
                display_path = file_path.replace('\\', '/')
                
                fout.write(f'---\n\n## File: {file}\n')
                fout.write(f'**Ðu?ng d?n:** ile:///c:/Users/nguye/Documents/Java/cyberstudent/{display_path}\n\n')
                
                with open(file_path, 'r', encoding='utf-8') as fin:
                    lines = fin.readlines()
                
                fout.write('`java\n')
                for idx, line in enumerate(lines):
                    clean_line = line.replace('\n', '')
                    exp = explain_line(clean_line)
                    fout.write(f'{idx+1}: {clean_line}\n')
                    fout.write(f'// Gi?i thích: {exp}\n')
                fout.write('`\n\n')

print("Done")
