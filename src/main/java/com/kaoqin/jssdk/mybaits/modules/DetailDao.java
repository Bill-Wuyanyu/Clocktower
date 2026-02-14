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
@TableName(value="detail")
public class DetailDao extends BaseDao {

    @TableField(value = "id")
    private int id;

    @TableField(value = "main_id")
    private String mainId;

    @TableField(value = "img_src")
    private String imgSrc;
}
