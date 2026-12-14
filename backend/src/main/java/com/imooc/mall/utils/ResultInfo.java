package com.imooc.mall.utils;

import lombok.Data;
import java.io.Serializable;

@Data
public class ResultInfo<T> implements Serializable {
    private Integer code;
    private String message;
    private String path;
    private T data;
}

