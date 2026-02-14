package com.kaoqin.jssdk.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kaoqin.jssdk.entity.BaseEntity;
import com.kaoqin.jssdk.entity.BaseResult;
import com.kaoqin.jssdk.mybaits.modules.DetailDao;
import com.kaoqin.jssdk.mybaits.modules.PostsDao;
import com.kaoqin.jssdk.service.DetailService;
import com.kaoqin.jssdk.service.PostsService;
import com.kaoqin.jssdk.utils.HttpUtil;
import com.kaoqin.jssdk.utils.SimpleCacheManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-14 16:18
 */
@RestController
@RequestMapping("/api")
public class MainController {

    @Autowired
    private PostsService postsService;

    @Autowired
    private DetailService detailService;

    @Autowired
    private SimpleCacheManager cacheManager;

    private static final String API_TOKEN = "488e2b126bd95f53959a83ffe83953fbd5ca46d4";

    private static final long TWO_HOURS = 24 * 3 * 60 * 60 * 1000; // 3天的毫秒数

    @GetMapping("/picture/posts")
    public List<PostsDao> posts(@RequestParam int page, @RequestParam int per_page) {
        // 手动计算分页
        long offset = (long) (page - 1) * per_page;

        QueryWrapper<PostsDao> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");

        // 分页查询
        wrapper.last("LIMIT " + offset + ", " + per_page);

//        //手动构建分页结果
//        List<PostsDao> records = postsService.list(wrapper);
//        Long total = postsService.count(wrapper);// 查询总数
//        Page<PostsDao> pageResult = new Page<>(page, per_page);
//        pageResult.setRecords(records);
//        pageResult.setTotal(total);
//        pageResult.setPages((total + per_page - 1) / per_page); // 计算总页数

        return postsService.list(wrapper);
    }

    @GetMapping("/picture/detail")
    public BaseEntity detail(@RequestParam int id){
        LambdaQueryWrapper<DetailDao> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DetailDao::getImgSrc).eq(DetailDao::getMainId, id);
        return BaseResult.success(detailService.listObjs(queryWrapper));
    }

    @GetMapping("/picture/list")
    public BaseEntity list(@RequestParam int id){
        LambdaQueryWrapper<PostsDao> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostsDao::getType, id);
        return BaseResult.success(postsService.list(queryWrapper));
    }

    @GetMapping("/picture/posts1")
    public List<PostsDao> postsTable(@RequestParam int page, @RequestParam int per_page) {
        // 手动计算分页
        long offset = (long) (page - 1) * per_page;

        QueryWrapper<PostsDao> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");

        // 分页查询
        wrapper.last("LIMIT " + offset + ", " + per_page);


        return postsService.list(wrapper);
    }

    public String getAccessToken() {

        String key = "access_token";

        String tokenUrl = "http://table.pickledfish.cn/api/v2.1/dtable/app-access-token?exp=3d";

        // 先尝试从缓存获取
        Object cached = cacheManager.get(key);
        if (cached != null) {
            return (String) cached;
        }

        Map<String, String> headers = new HashMap<>();
        headers.put("accept","application/json");
        headers.put("authorization","Bearer " + API_TOKEN);

        String tokenRes = HttpUtil.doGet(tokenUrl,headers);
        JSONObject tokenJson = JSONObject.parseObject(tokenRes);
        String data = tokenJson.getString("access_token");

        // 存入缓存，2小时过期
        cacheManager.put(key, data, TWO_HOURS);

        return data;
    }

}
