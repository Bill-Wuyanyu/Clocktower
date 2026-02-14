package com.kaoqin.jssdk.mybaits.modules;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoqin.jssdk.mybaits.modules.base.BaseDao;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-14 15:58
 */
@Data
@TableName(value = "t_test")
public class TTestData extends BaseDao {
    @TableField(value = "id")
    private String id;
    @TableField(value = "name")
    private String name;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
    @TableField(value = "tt")
    private String tt;

}
