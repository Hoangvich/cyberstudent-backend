package com.example.cyberstudent.dto.response;

import lombok.Getter;

import java.util.List;


@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final int     page;
    private final int     size;
    private final long    totalElements;
    private final int     totalPages;

    public PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content       = content;
        this.page          = page;
        this.size          = size;
        this.totalElements = totalElements;
        // Tính tổng số trang: ví dụ 42 phần tử / 10 mỗi trang = 5 trang
        this.totalPages    = (size > 0) ? (int) Math.ceil((double) totalElements / size) : 0;
    }
}
