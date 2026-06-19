package com.example;
import java.io.FileOutputStream;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFRow;

public class CreateExcel {
    public static void main(String[] args) throws Exception {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("HocSinh");
        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("Mã Học Sinh");
        header.createCell(1).setCellValue("Tên Học Sinh");
        header.createCell(2).setCellValue("Ngày Sinh");
        header.createCell(3).setCellValue("Mã Lớp");
        header.createCell(4).setCellValue("Ghi Chú");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("HS999");
        row1.createCell(1).setCellValue("Nguyễn Văn A");
        row1.createCell(2).setCellValue("15/05/2008");
        row1.createCell(3).setCellValue("L01");
        row1.createCell(4).setCellValue("Học sinh giỏi");

        FileOutputStream out = new FileOutputStream("C:\\Users\\nguye\\Desktop\\sample_import_hocsinh.xlsx");
        workbook.write(out);
        out.close();
        workbook.close();
        System.out.println("Done!");
    }
}
