package com.kaoqin.jssdk.entity;

import org.springframework.beans.factory.annotation.Autowired;

public class BaseResult {

    private static BaseEntity entity = new BaseEntity();

    public static BaseEntity success(Object T){
        entity.setCode(0);
        entity.setMsg("success");
        entity.setData(T);
        return entity;
    }

    public static BaseEntity error(String msg,Object T){
        entity.setCode(500);
        entity.setMsg(msg);
        entity.setData(T);
        return entity;
    }

    public static BaseEntity error(int code,String msg,Object T){
        entity.setCode(code);
        entity.setMsg(msg);
        entity.setData(T);
        return entity;
    }

}
