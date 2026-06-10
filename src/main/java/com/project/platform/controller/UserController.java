package com.project.platform.controller;

import com.project.platform.dto.TopUpCreateDTO;
import com.project.platform.entity.User;
import com.project.platform.service.TopUpOrderService;
import com.project.platform.service.UserService;
import com.project.platform.utils.CurrentUserThreadLocal;
import com.project.platform.vo.PageVO;
import com.project.platform.vo.ResponseVO;
import com.project.platform.vo.TopUpOrderVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;
    @Resource
    private TopUpOrderService topUpOrderService;

    @GetMapping("page")
    public ResponseVO<PageVO<User>> page(@RequestParam Map<String, Object> query,
                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseVO.ok(userService.page(query, pageNum, pageSize));
    }

    @GetMapping("selectById/{id}")
    public ResponseVO<User> selectById(@PathVariable("id") Integer id) {
        return ResponseVO.ok(userService.selectById(id));
    }

    @GetMapping("list")
    public ResponseVO<List<User>> list() {
        return ResponseVO.ok(userService.list());
    }

    @PostMapping("add")
    public ResponseVO<Void> add(@RequestBody User entity) {
        userService.insert(entity);
        return ResponseVO.ok();
    }

    @PutMapping("update")
    public ResponseVO<Void> update(@RequestBody User entity) {
        userService.updateById(entity);
        return ResponseVO.ok();
    }

    @DeleteMapping("delBatch")
    public ResponseVO<Void> delBatch(@RequestBody List<Integer> ids) {
        userService.removeByIds(ids);
        return ResponseVO.ok();
    }

    @PostMapping("/topUp/create")
    public ResponseVO<TopUpOrderVO> createTopUpOrder(@RequestBody TopUpCreateDTO dto) {
        Integer userId = CurrentUserThreadLocal.getCurrentUser().getId();
        return ResponseVO.ok(topUpOrderService.createOrder(userId, dto.getAmount()));
    }

    @GetMapping("/topUp/status/{orderNo}")
    public ResponseVO<TopUpOrderVO> topUpStatus(@PathVariable String orderNo) {
        Integer userId = CurrentUserThreadLocal.getCurrentUser().getId();
        return ResponseVO.ok(topUpOrderService.queryOrder(orderNo, userId));
    }
}
