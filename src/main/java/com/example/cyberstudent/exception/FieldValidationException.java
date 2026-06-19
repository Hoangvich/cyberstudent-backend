package com.example.cyberstudent.exception;

/**
 * Ném ra khi có lỗi business logic gắn với một field cụ thể.
 * GlobalExceptionHandler sẽ bắt và trả về { "message": "...", "errors": { "fieldName": "..." } }
 * để frontend hiển thị lỗi đúng ô nhập liệu.
 */
public class FieldValidationException extends RuntimeException {

    private final String field;

    public FieldValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
