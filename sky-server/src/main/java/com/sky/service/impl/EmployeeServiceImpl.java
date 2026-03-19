package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static com.sky.constant.PasswordConstant.DEFAULT_PASSWORD;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //需要进行md5加密，然后再进行比对
        String md5Pwd = DigestUtils.md5DigestAsHex(password.getBytes());

        if (!md5Pwd.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }


    /**
     *  员工新增
     * @param employeeDTO
     */
    @Override
    public void add(EmployeeDTO employeeDTO) {

//        log.info("---------EmployeeServiceImpl 的线程id: {}",Thread.currentThread().getId());

        // 1. 将 dto 转为 emp实体对象
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO,employee);

        // 2. 封装前端缺少的字段数据： 密码、status、 时间、 操作员
        String md5Pwd = DigestUtils.md5DigestAsHex(DEFAULT_PASSWORD.getBytes());
        employee.setPassword(md5Pwd);

        employee.setStatus(StatusConstant.ENABLE);


        // 3. 调用mapper保存数据
        employeeMapper.save(employee);

    }

    /**
     *  员工分页查询
     * @param pageQueryDTO
     * @return
     */
    @Override
    public PageResult page(EmployeePageQueryDTO pageQueryDTO) {

        // 1. 设置分页助手参数
        int page = pageQueryDTO.getPage();
        int pageSize = pageQueryDTO.getPageSize();
        PageHelper.startPage(page,pageSize);

        // 2. 调用mapper查询， 动态sql
        Page<Employee> empPage = employeeMapper.page(pageQueryDTO);

        // 3. 封装PageResult对象返回结果
        long total = empPage.getTotal();
        List<Employee> employeeList = empPage.getResult();

        return new PageResult(total,employeeList);
    }


    /**
     *  员工账号启用禁用
     * @param status
     * @param id
     */
    @Override
    public void enableOrDisable(Integer status, Long id) {

        // 1. 封装员工对象
        Employee employee = new Employee();
        employee.setId(id);
        employee.setStatus(status);

        // 设置 修改时间、修改操作员
//        employee.setUpdateTime(LocalDateTime.now());
//        employee.setUpdateUser(BaseContext.getCurrentId());


        // 2. 调用mapper完成修改
        employeeMapper.update(employee);

    }


    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Override
    public Employee findById(Long id) {

        Employee employee = employeeMapper.findById(id);

        return employee;
    }


    /**
     *  员工修改
     * @param employeeDTO
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {

        // 1. dto 转为 employee
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO,employee);

        // 2. 封装属性： 修改时间 和 修改操作员
//        employee.setUpdateTime(LocalDateTime.now());
//        employee.setUpdateUser(BaseContext.getCurrentId());

        // 3. 调用mapper执行修改
        employeeMapper.update(employee);

    }

















}
