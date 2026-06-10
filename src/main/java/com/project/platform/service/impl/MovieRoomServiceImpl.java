package com.project.platform.service.impl;

import com.project.platform.entity.MovieRoom;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.MovieRoomMapper;
import com.project.platform.service.MovieRoomService;
import com.project.platform.utils.CurrentUserThreadLocal;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.project.platform.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 电影影厅
 */
@Service
public class MovieRoomServiceImpl implements MovieRoomService {
    @Resource
    private MovieRoomMapper movieRoomMapper;

    @Override
    public PageVO<MovieRoom> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<MovieRoom> page = new PageVO();
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            query.put("cinemaId", CurrentUserThreadLocal.getCurrentUser().getId());
        }
        List<MovieRoom> list = movieRoomMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(movieRoomMapper.queryCount(query));
        return page;
    }

    @Override
    public MovieRoom selectById(Integer id) {
        MovieRoom movieRoom = movieRoomMapper.selectById(id);
        return movieRoom;
    }

    @Override
    public List<MovieRoom> list() {
        if (CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            return movieRoomMapper.listByCinemaId(CurrentUserThreadLocal.getCurrentUser().getId());
        }
        return movieRoomMapper.list();
    }

    @Override
    public void insert(MovieRoom entity) {
        if (!CurrentUserThreadLocal.getCurrentUser().getType().equals("CINEMA")) {
            throw new CustomException("只有影院才允许添加");
        }
        entity.setCinemaId(CurrentUserThreadLocal.getCurrentUser().getId());
        check(entity);
        movieRoomMapper.insert(entity);
    }

    @Override
    public void updateById(MovieRoom entity) {
        check(entity);
        movieRoomMapper.updateById(entity);
    }

    private void check(MovieRoom entity) {

    }

    @Override
    public void removeByIds(List<Integer> ids) {
        movieRoomMapper.removeByIds(ids);
    }
}
