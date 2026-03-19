package com.sky.controller.admin;


import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j

@Api(tags = "员工管理模块")

@CrossOrigin
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @ApiOperation("员工登录")
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @ApiOperation("员工退出登录")
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }


    /**
     *  员工新增
     */
    @PostMapping
    @ApiOperation("员工新增")
    public Result add(@RequestBody EmployeeDTO employeeDTO) {

//        log.info("---------EmployeeController 的线程id: {}",Thread.currentThread().getId());

        // 调用service完成业务处理
        employeeService.add(employeeDTO);

        return Result.success();
    }



    /**
     *  员工分页查询
     */
    @GetMapping("/page")
    @ApiOperation("员工分页查询")
    public Result<PageResult> findByPage(EmployeePageQueryDTO pageQueryDTO) {

        // 调用service完成业务处理
        PageResult pageResult = employeeService.page(pageQueryDTO);

        return Result.success(pageResult);
    }



    /**
     *  员工状态启用禁用
     *
     *  请求网址:  http://localhost/api/employee/status/0?id=2
     * 请求方法:   POST
     */
    @PostMapping("/status/{status}")
    @ApiOperation("员工状态启用禁用")
    public Result enableOrDisable(@PathVariable Integer status,     Long id) {

        log.info("---------- 员工状态启用禁用 参数为： status:{}, id:{}",status,id);

        // 调用service完成业务处理
        employeeService.enableOrDisable(status,id);

        return Result.success();
    }





    /**
     *  员工修改第一步： 根据id查询员工信息
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询员工信息")
    public Result<Employee> findById(@PathVariable Long id) {

        // 调用service完成查询
        Employee employee = employeeService.findById(id);

        return Result.success(employee);
    }



    /**
     *  员工修改第二步： 执行修改
     */
    @PutMapping
    @ApiOperation("员工修改")
    public Result update(@RequestBody EmployeeDTO employeeDTO) {

        // 调用service完成业务处理
        employeeService.update(employeeDTO);

        return Result.success();
    }





}
