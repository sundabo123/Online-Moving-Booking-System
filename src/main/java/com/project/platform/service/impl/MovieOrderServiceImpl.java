package com.project.platform.service.impl;

import com.project.platform.entity.Movie;
import com.project.platform.entity.MovieOrder;
import com.project.platform.entity.ScreeningPlan;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.MovieMapper;
import com.project.platform.mapper.MovieOrderMapper;
import com.project.platform.mapper.ScreeningPlanMapper;
import com.project.platform.service.MovieOrderService;
import com.project.platform.service.UserService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 电影票订单
 */
@Service
public class MovieOrderServiceImpl implements MovieOrderService {
    @Resource
    private MovieOrderMapper movieOrderMapper;

    @Resource
    private MovieMapper movieMapper;
    @Resource
    private ScreeningPlanMapper screeningPlanMapper;

    @Resource
    private UserService userService;

    @Override
    public PageVO<MovieOrder> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<MovieOrder> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            query.put("cinemaId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<MovieOrder> list = movieOrderMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(movieOrderMapper.queryCount(query));
        return page;
    }

    @Override
    public MovieOrder selectById(Integer id) {
        MovieOrder movieOrder = movieOrderMapper.selectById(id);
        return movieOrder;
    }

    @Override
    public List<MovieOrder> list() {
        return movieOrderMapper.list();
    }

    @Override
    public void insert(MovieOrder entity) {
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("USER")) {
            throw new CustomException("只有普通用户才允许购票");
        }
        entity.setUserId(CurrentUserThreadLocal.getCurrentUser().getId());
        check(entity);
        ScreeningPlan screeningPlan = screeningPlanMapper.selectById(entity.getScreeningPlanId());
        entity.setCinemaId(screeningPlan.getCinemaId());
        entity.setMovieId(screeningPlan.getMovieId());
        entity.setMovieRoomId(screeningPlan.getMovieRoomId());
        entity.setStartTime(screeningPlan.getStartTime());
        entity.setEndTime(screeningPlan.getEndTime());
        entity.setPrice(screeningPlan.getPrice());
        entity.setStatus("待支付");
        movieOrderMapper.insert(entity);
    }

    @Override
    public void updateById(MovieOrder entity) {
        check(entity);
        movieOrderMapper.updateById(entity);
    }

    private void check(MovieOrder entity) {

    }

    @Override
    public void removeByIds(List<Integer> ids) {
        movieOrderMapper.removeByIds(ids);
    }


    /**
     * 支付
     *
     * @param id
     */
    public void pay(Integer id) {
        MovieOrder movieOrder = selectById(id);
        if (!movieOrder.getStatus().equals("待支付")) {
            throw new CustomException("数据已过期，请先刷新页面");
        }
        //消费
        userService.consumption(movieOrder.getUserId(), movieOrder.getPrice());
        movieOrder.setStatus("待取票");
        updateById(movieOrder);
    }

    /**
     * 取消
     *
     * @param id
     */
    public void cancel(Integer id) {
        MovieOrder movieOrder = selectById(id);
        if (!movieOrder.getStatus().equals("待支付")) {
            throw new CustomException("数据已过期，请先刷新页面");
        }
        //退款
        userService.topUp(movieOrder.getUserId(), movieOrder.getPrice());
        movieOrder.setStatus("已取消");
        updateById(movieOrder);
    }


    /**
     * 取票
     *
     * @param id
     */
    public void confirm(Integer id) {
        MovieOrder movieOrder = selectById(id);
        if (!movieOrder.getStatus().equals("待取票")) {
            throw new CustomException("数据已过期，请先刷新页面");
        }
        movieOrder.setStatus("已完成");
        //更新票房
        Movie movie = movieMapper.selectById(movieOrder.getMovieId());
        movie.setBoxOffice(movie.getBoxOffice() + movieOrder.getPrice());
        movieMapper.updateById(movie);
        updateById(movieOrder);
    }

}
