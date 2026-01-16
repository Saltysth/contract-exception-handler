package com.contractreview.exception.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页响应格式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    
    private List<T> records;      // 数据列表
    private Long total;           // 总记录数
    private Long current;         // 当前页码
    private Long size;            // 每页大小
    private Long pages;           // 总页数
    
    public static <T> PageResponse<T> of(List<T> records, Long total, Long current, Long size) {
        return PageResponse.<T>builder()
            .records(records)
            .total(total)
            .current(current)
            .size(size)
            .pages((total + size - 1) / size)
            .build();
    }
}