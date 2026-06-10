package com.project.platform.service.impl;

import com.project.platform.entity.MovieCollect;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.MovieCollectMapper;
import com.project.platform.service.MovieCollectService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 电影收藏
 */
@Service
public class MovieCollectServiceImpl implements MovieCollectService {
    @Resource
    private MovieCollectMapper movieCollectMapper;

    @Override
    public PageVO<MovieCollect> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<MovieCollect> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            query.put("userId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<MovieCollect> list = movieCollectMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(movieCollectMapper.queryCount(query));
        return page;
    }

    @Override
    public MovieCollect selectById(Integer id) {
        MovieCollect movieCollect = movieCollectMapper.selectById(id);
        return movieCollect;
    }

    @Override
    public List<MovieCollect> list() {
        return movieCollectMapper.list();
    }

    @Override
    public void insert(MovieCollect entity) {
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            throw new CustomException("普通用户才允许收藏电影");
        }
        entity.setUserId(CurrentUserThreadLocal.getCurrentUser().getId());
        check(entity);
        movieCollectMapper.insert(entity);
    }

    @Override
    public void updateById(MovieCollect entity) {
        check(entity);
        movieCollectMapper.updateById(entity);
    }

    private void check(MovieCollect entity) {
        MovieCollect movieCollect = movieCollectMapper.selectByMovieIdAndUserId(entity.getMovieId(), entity.getUserId());
        if (movieCollect != null && movieCollect.getId() != entity.getId()) {
            throw new CustomException("电影已经收藏过了");
        }

    }

    @Override
    public void removeByIds(List<Integer> ids) {
        movieCollectMapper.removeByIds(ids);
    }
}
