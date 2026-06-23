package com.scm.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private long total;
    private long pages;
    private int pageNum;
    private int pageSize;
    private List<T> records;

    public static <T> PageResult<T> of(long total, long pages, int pageNum, int pageSize, List<T> records) {
        return new PageResult<>(total, pages, pageNum, pageSize, records);
    }
}
