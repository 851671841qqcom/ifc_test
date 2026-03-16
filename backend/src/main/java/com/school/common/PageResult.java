package com.school.common;

import java.util.List;

public class PageResult<T> {
    private Integer total;
    private Integer page;
    private Integer pageSize;
    private Integer totalPages;
    private List<T> list;

    public PageResult(List<T> list, Integer total, Integer page, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }

    public Integer getTotal() { return total; }
    public Integer getPage() { return page; }
    public Integer getPageSize() { return pageSize; }
    public Integer getTotalPages() { return totalPages; }
    public List<T> getList() { return list; }
}
