package com.kaoqin.jssdk.mybaits.modules;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoqin.jssdk.mybaits.modules.base.BaseDao;
import lombok.Data;

/**
 * 【用户】
 *
 * @author wuyanyu
 * @date 2025-10-15 13:16
 */
@Data
@TableName(value="user")
public class UserDao extends BaseDao {

    @TableField(value = "id")
    private int id;

    @TableField(value = "user_name")
    private String userName;

    @TableField(value = "img_src")
    private String imgSrc;

    @TableField(value = "open_id")
    private String openId;
}
