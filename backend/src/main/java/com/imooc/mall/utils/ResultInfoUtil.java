package com.imooc.mall.utils;

public class ResultInfoUtil {
    
    public static <T> ResultInfo<T> buildSuccess(String path, T data) {
        ResultInfo<T> resultInfo = new ResultInfo<>();
        resultInfo.setCode(200);
        resultInfo.setMessage("成功");
        resultInfo.setPath(path);
        resultInfo.setData(data);
        return resultInfo;
    }
    
    public static <T> ResultInfo<T> buildError(Integer code, String message, String path) {
        ResultInfo<T> resultInfo = new ResultInfo<>();
        resultInfo.setCode(code);
        resultInfo.setMessage(message);
        resultInfo.setPath(path);
        return resultInfo;
    }
}

