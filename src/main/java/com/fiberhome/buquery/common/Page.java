package com.fiberhome.buquery.common;

/**
 * 分页参数封装类
 * 用于封装分页查询的请求参数和结果信息
 */
public class Page {
    /** 当前页码，从1开始 */
    private int pageNo;
    /** 每页显示的记录数 */
    private int pageItems;
    /** 总记录数 */
    private long totalRows;
    /** 排序字段名 */
    private String sortname;
    /** 排序方向：asc或desc */
    private String sortorder;

    public Page() {
        this.pageNo = 1;
        this.pageItems = 10;
    }

    public Page(int pageNo, int pageItems) {
        this.pageNo = pageNo;
        this.pageItems = pageItems;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getPageItems() {
        return pageItems;
    }

    public void setPageItems(int pageItems) {
        this.pageItems = pageItems;
    }

    public long getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(long totalRows) {
        this.totalRows = totalRows;
    }

    public String getSortname() {
        return sortname;
    }

    public void setSortname(String sortname) {
        this.sortname = sortname;
    }

    public String getSortorder() {
        return sortorder;
    }

    public void setSortorder(String sortorder) {
        this.sortorder = sortorder;
    }

    /** 计算分页偏移量，用于SQL的LIMIT/OFFSET查询 */
    public int getOffset() {
        return (pageNo - 1) * pageItems;
    }
}
