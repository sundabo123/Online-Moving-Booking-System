package com.project.platform.service.impl;

import com.project.platform.entity.Movie;
import com.project.platform.entity.MovieOrder;
import com.project.platform.entity.MovieOrderEvaluate;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.MovieMapper;
import com.project.platform.mapper.MovieOrderEvaluateMapper;
import com.project.platform.mapper.MovieOrderMapper;
import com.project.platform.service.MovieOrderEvaluateService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 订单评价
 */
@Service
public class MovieOrderEvaluateServiceImpl implements MovieOrderEvaluateService {
    @Resource
    private MovieOrderEvaluateMapper movieOrderEvaluateMapper;

    @Resource
    private MovieOrderMapper movieOrderMapper;
    @Resource
    private MovieMapper movieMapper;

    @Override
    public PageVO<MovieOrderEvaluate> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<MovieOrderEvaluate> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            query.put("userId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<MovieOrderEvaluate> list = movieOrderEvaluateMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(movieOrderEvaluateMapper.queryCount(query));
        return page;
    }

    @Override
    public MovieOrderEvaluate selectById(Integer id) {
        MovieOrderEvaluate movieOrderEvaluate = movieOrderEvaluateMapper.selectById(id);
        return movieOrderEvaluate;
    }

    @Override
    public List<MovieOrderEvaluate> list() {
        return movieOrderEvaluateMapper.list();
    }

    @Override
    public void insert(MovieOrderEvaluate entity) {
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            throw new CustomException("普通用户才能评价");
        }
        entity.setUserId(CurrentUserThreadLocal.getCurrentUser().getId());
        check(entity);
        movieOrderEvaluateMapper.insert(entity);
        MovieOrder movieOrder = movieOrderMapper.selectById(entity.getMovieOrderId());
        movieOrder.setOrderEvaluateId(entity.getId());
        movieOrderMapper.updateById(movieOrder);

        //更新电影评分
        Movie movie = movieMapper.selectById(entity.getMovieId());
        Float avg = movieOrderEvaluateMapper.selectAvg(entity.getMovieId());
        movie.setScore(avg.intValue());
        movieMapper.updateById(movie);
    }

    @Override
    public void updateById(MovieOrderEvaluate entity) {
        check(entity);
        movieOrderEvaluateMapper.updateById(entity);
    }

    private void check(MovieOrderEvaluate entity) {

    }

    @Override
    public void removeByIds(List<Integer> ids) {
        movieOrderEvaluateMapper.removeByIds(ids);
    }
}
