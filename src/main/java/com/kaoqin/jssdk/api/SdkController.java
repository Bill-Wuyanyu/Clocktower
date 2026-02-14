/**
 * 本代码版权归天赐所有，且受到相关的法律保护。
 * 没有经过版权所有者的书面同意，
 * 任何其他个人或组织均不得以任何形式将本文件或本文件的部分代码用于其他商业用途。
 */
package com.kaoqin.jssdk.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-1-23 8:42
 */

@RestController
public class SdkController {

    @GetMapping("/hello")
    public Map<String,String> sayHello() {
        Map<String,String> map = new HashMap<>();
        map.put("say","Hello Spring Boot!");
        return map;
    }
}
