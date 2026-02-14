package com.kaoqin.jssdk.controller;

import com.alibaba.fastjson.JSONObject;
import com.kaoqin.jssdk.utils.HttpUtil;
import com.kaoqin.jssdk.utils.SimpleCacheManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-17 11:30
 */
//@RestController
//@RequestMapping("/user")
public class UserLoginController {

    @Autowired
    private SimpleCacheManager cacheManager;

    private static final long TWO_HOURS = 2 * 60 * 60 * 1000; // 2小时的毫秒数

//    @GetMapping(value = "/login")
    public String userLogin(@RequestParam String code) {

//        String URL = "https://api.weixin.qq.com/wxa/getpluginopenpid?access_token=";
        String getUrl = "https://api.weixin.qq.com/sns/jscode2session?appid=wxa1cc5658cb813d4b&secret=66d5aa7c6d491b3aa64cdf577d31de29&grant_type=authorization_code&js_code=";

        String UserOpenId =  HttpUtil.doGet(getUrl+code,null);

//        String token = getCachedData("token");
//        JSONObject json = new JSONObject();
//        json.put("code",code);
//        String UserOpenId =  HttpUtil.doPostJson(URL+token,json.toJSONString(),null);

        return UserOpenId;
    }

    public String getCachedData(String key) {
        String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=wxa1cc5658cb813d4b&secret=66d5aa7c6d491b3aa64cdf577d31de29";

        // 先尝试从缓存获取
        Object cached = cacheManager.get(key);
        if (cached != null) {
            return (String) cached;
        }

        String tokenRes = HttpUtil.doGet(tokenUrl,null);
        JSONObject tokenJson = JSONObject.parseObject(tokenRes);
        String data = tokenJson.getString("access_token");

        // 存入缓存，2小时过期
        cacheManager.put(key, data, TWO_HOURS);

        return data;
    }
}
