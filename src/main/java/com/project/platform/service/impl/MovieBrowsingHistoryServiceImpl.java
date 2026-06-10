package com.project.platform.service.impl;

import com.project.platform.entity.MovieBrowsingHistory;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.MovieBrowsingHistoryMapper;
import com.project.platform.service.MovieBrowsingHistoryService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 电影浏览历史
 */
@Service
public class MovieBrowsingHistoryServiceImpl implements MovieBrowsingHistoryService {
    @Resource
    private MovieBrowsingHistoryMapper movieBrowsingHistoryMapper;

    @Override
    public PageVO<MovieBrowsingHistory> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<MovieBrowsingHistory> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            query.put("userId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<MovieBrowsingHistory> list = movieBrowsingHistoryMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(movieBrowsingHistoryMapper.queryCount(query));
        return page;
    }

    @Override
    public MovieBrowsingHistory selectById(Integer id) {
        MovieBrowsingHistory movieBrowsingHistory = movieBrowsingHistoryMapper.selectById(id);
        return movieBrowsingHistory;
    }

    @Override
    public List<MovieBrowsingHistory> list() {
        return movieBrowsingHistoryMapper.list();
    }

    @Override
    public void insert(MovieBrowsingHistory entity) {
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            // 只记录普通用户的流量历史
            return;
        }
        entity.setUserId(CurrentUserThreadLocal.getCurrentUser().getId());
        MovieBrowsingHistory movieBrowsingHistory = movieBrowsingHistoryMapper.selectByMovieIdAndUserId(entity.getMovieId(), entity.getUserId());
        //先删除，再添加，一个电影只能记录一次
        if (movieBrowsingHistory != null) {
            List<Integer> ids = new ArrayList<>();
            ids.add(movieBrowsingHistory.getId());
            removeByIds(ids);
        }
        check(entity);
        movieBrowsingHistoryMapper.insert(entity);
    }

    @Override
    public void updateById(MovieBrowsingHistory entity) {
        check(entity);
        movieBrowsingHistoryMapper.updateById(entity);
    }

    private void check(MovieBrowsingHistory entity) {

    }

    @Override
    public void removeByIds(List<Integer> ids) {
        movieBrowsingHistoryMapper.removeByIds(ids);
    }
}
