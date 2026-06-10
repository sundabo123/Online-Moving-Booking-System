package com.project.platform.controller;

import com.project.platform.entity.MovieOrder;
import com.project.platform.service.MovieOrderService;
import com.project.platform.vo.PageVO;
import com.project.platform.vo.ResponseVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 电影票订单
 */
@RestController
@RequestMapping("/movieOrder")
public class MovieOrderController {
    @Resource
    private MovieOrderService movieOrderService;

    /**
     * 分页查询
     *
     * @param query
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("page")
    public ResponseVO<PageVO<MovieOrder>> page(@RequestParam Map<String, Object> query, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<MovieOrder> page = movieOrderService.page(query, pageNum, pageSize);
        return ResponseVO.ok(page);

    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    @GetMapping("selectById/{id}")
    public ResponseVO<MovieOrder> selectById(@PathVariable("id") Integer id) {
        MovieOrder entity = movieOrderService.selectById(id);
        return ResponseVO.ok(entity);
    }


    /**
     * 列表
     *
     * @return
     */
    @GetMapping("list")
    public ResponseVO<List<MovieOrder>> list() {
        return ResponseVO.ok(movieOrderService.list());
    }


    /**
     * 新增
     *
     * @param entity
     * @return
     */
    @PostMapping("add")
    public ResponseVO add(@RequestBody MovieOrder entity) {
        movieOrderService.insert(entity);
        return ResponseVO.ok();
    }

    @PostMapping("batch")
    public ResponseVO addBatch(@RequestBody List<MovieOrder> entityList) {
        for (MovieOrder entity : entityList) {
            movieOrderService.insert(entity);
        }
        return ResponseVO.ok();
    }

    /**
     * 更新
     *
     * @param entity
     * @return
     */
    @PutMapping("update")
    public ResponseVO update(@RequestBody MovieOrder entity) {
        movieOrderService.updateById(entity);
        return ResponseVO.ok();
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @DeleteMapping("delBatch")
    public ResponseVO delBatch(@RequestBody List<Integer> ids) {
        movieOrderService.removeByIds(ids);
        return ResponseVO.ok();
    }



    /**
     * 支付
     * @param id
     * @return
     */
    @PostMapping("pay/{id}")
    public ResponseVO pay(@PathVariable("id") Integer id) {
        movieOrderService.pay(id);
        return ResponseVO.ok();
    }


    /**
     * 取消
     * @param id
     * @return
     */
    @PostMapping("cancel/{id}")
    public ResponseVO cancel(@PathVariable("id") Integer id) {
        movieOrderService.cancel(id);
        return ResponseVO.ok();
    }


    /**
     * 取票
     * @param id
     * @return
     */
    @PostMapping("confirm/{id}")
    public ResponseVO confirm(@PathVariable("id") Integer id) {
        movieOrderService.confirm(id);
        return ResponseVO.ok();
    }
}
