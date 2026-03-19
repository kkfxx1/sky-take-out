package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 菜品模块控制器
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Api(tags = "菜品管理模块")
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     *  菜品新增：
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation("菜品新增")
    public Result add(@RequestBody DishDTO dishDTO) {

        // 调用service完成保存：
        dishService.save(dishDTO);

        // 需要在新增完后，清理redis缓存: 新增菜品只影响一个分类，因此清理一个缓存即可
        String key = "dish_" + dishDTO.getCategoryId();
        redisTemplate.delete(key);

        return Result.success();
    }


    /**
     *  菜品分页查询：
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result<PageResult> page(DishPageQueryDTO pageQueryDTO) {


        // 调用service完成查询
        PageResult pageResult = dishService.page(pageQueryDTO);

        return Result.success(pageResult);
    }


    /**
     *  菜品删除（批量删除）
     */
    @DeleteMapping
    @ApiOperation("菜品删除")
    public Result deleteByIds( @RequestParam List<Long> ids) {

        log.info("--------菜品删除进入了：{}",ids);
        //调用service完成删除
        dishService.deleteByIds(ids);

        // 需要在删除完后，清理redis缓存: 批量删除会影响多个分类，所以，我们可以把 dish_* 都清理掉
        String key = "dish_*";
        Set keys = redisTemplate.keys(key);
        redisTemplate.delete(keys);

        return Result.success();
    }







    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }



    /**
     * 根据id查询菜品
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询菜品")
    public Result<DishVO> getById(@PathVariable Long id) {
        log.info("根据id查询菜品：{}", id);
        DishVO dishVO = dishService.getByIdWithFlavor(id);//后绪步骤实现
        return Result.success(dishVO);
    }


    /**
     * 修改菜品
     *
     * @param dishDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改菜品")
    public Result update(@RequestBody DishDTO dishDTO) {
        log.info("修改菜品：{}", dishDTO);
        dishService.updateWithFlavor(dishDTO);

        // 需要在修改完后，清理redis缓存: 修改会影响多个分类，所以，我们可以把 dish_* 都清理掉
        String key = "dish_*";
        Set keys = redisTemplate.keys(key);
        redisTemplate.delete(keys);


        return Result.success();
    }




    /**
     * 起售停售
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("起售停售")
    public Result startOrStop(@PathVariable Integer status, Long id) {
        dishService.startOrStop(status, id);

        String key = "dish_*";
        Set keys = redisTemplate.keys(key);
        redisTemplate.delete(keys);

        return Result.success();
    }




}
