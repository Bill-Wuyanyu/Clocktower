package com.kaoqin.jssdk.controller;

import com.kaoqin.jssdk.mybaits.modules.TTestData;
import com.kaoqin.jssdk.service.TTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-14 16:18
 */
@RestController
@RequestMapping("/test")
public class TTestController {

    @Autowired
    TTestService service;

    @PostMapping("/add")
    public String add(@RequestBody TTestData data) {
        return  service.save(data)? "添加成功":"添加失败";
    }

    @PostMapping("/edit/{id}")
    public String edit(@RequestBody TTestData data) {
        return  service.updateById(data)? "修改成功":"修改失败";
    }


    @PostMapping("/del/{id}")
    public String del(@PathVariable String id) {
        return  service.removeById(id)? "删除成功":"删除失败";
    }

    @PostMapping("/view/{id}")
    public TTestData view(@PathVariable String id){
        return service.getById(id);
    }
}
