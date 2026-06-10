package com.project.platform.service.impl;

import com.project.platform.entity.ScreeningPlan;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.ScreeningPlanMapper;
import com.project.platform.service.ScreeningPlanService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 放映计划
 */
@Service
public class ScreeningPlanServiceImpl  implements ScreeningPlanService {
    @Resource
    private ScreeningPlanMapper screeningPlanMapper;
    
    @Override
    public PageVO<ScreeningPlan> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<ScreeningPlan> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            query.put("cinemaId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<ScreeningPlan> list = screeningPlanMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(screeningPlanMapper.queryCount(query));
        return page;
    }

    @Override
    public ScreeningPlan selectById(Integer id) {
        ScreeningPlan screeningPlan = screeningPlanMapper.selectById(id);
        return screeningPlan;
    }

    @Override
    public List<ScreeningPlan> list() {
        return screeningPlanMapper.list();
    }
    @Override
    public void insert(ScreeningPlan entity) {
        check(entity);
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            throw new CustomException("只有影院才允许添加");
        }
        entity.setCinemaId(CurrentUserThreadLocal.getCurrentUser().getId());
        screeningPlanMapper.insert(entity);
    }
    @Override
    public void updateById(ScreeningPlan entity) {
        check(entity);
        screeningPlanMapper.updateById(entity);
    }
    private void check(ScreeningPlan entity) {

    }
    @Override
    public void removeByIds(List<Integer> ids) {
        screeningPlanMapper.removeByIds(ids);
    }
}
