package com.learning.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 基础查询参数
 */
@Data
public class BaseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 排序字段 */
    private String orderBy;

    /** 排序方式 asc/desc */
    private String orderType = "desc";

    /** 关键字搜索 */
    private String keyword;
}








