package com.kaoqin.jssdk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoqin.jssdk.mybaits.mapper.DetailMapper;
import com.kaoqin.jssdk.mybaits.modules.DetailDao;
import com.kaoqin.jssdk.service.DetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-14 16:08
 */
@Service
public class DetailServiceImpl extends ServiceImpl<DetailMapper, DetailDao> implements DetailService {

    @Autowired
    private DetailMapper mapper;

    public Page<DetailDao> getPage(int currentPage, int pageSize) {
        // 创建Page对象，指定当前页码和每页显示数量
        Page<DetailDao> page = new Page<>(currentPage, pageSize);
        // 创建LambdaQueryWrapper对象，用于构建查询条件
        LambdaQueryWrapper<DetailDao> queryWrapper = new LambdaQueryWrapper<>();

        // 执行分页查询
        mapper.selectPage(page, queryWrapper);
        return page;
    }

}
