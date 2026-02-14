package com.kaoqin.jssdk.mybaits.modules;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoqin.jssdk.mybaits.modules.base.BaseDao;
import lombok.Data;

/**
 * 【分类】
 *
 * @author wuyanyu
 * @date 2025-10-15 13:16
 */
@Data
@TableName(value="posts")
public class PostsDao extends BaseDao {

    @TableField(value = "id")
    private int id;

    @TableField(value = "name")
    private String name;

    @TableField(value = "title")
    private String title;

    @TableField(value = "img_num")
    private int imgNum;

    @TableField(value = "img_src")
    private String imgSrc;

    @TableField(value = "type")
    private String type;
}
