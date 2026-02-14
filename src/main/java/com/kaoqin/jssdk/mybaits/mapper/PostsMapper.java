package com.kaoqin.jssdk.mybaits.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoqin.jssdk.mybaits.modules.PostsDao;
import com.kaoqin.jssdk.mybaits.modules.TTestData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-14 16:06
 */
@Mapper
public interface PostsMapper extends BaseMapper<PostsDao> {

}
