package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.MyAutoFill;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;


public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);


    /**
     *  员工新增
     * @param employee
     */
    @MyAutoFill(OperationType.INSERT)
    @Insert("insert into employee(name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user)\n" +
            "values (#{name},  #{username},#{password},#{phone},#{sex},#{idNumber},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser} )")
    void save(Employee employee);


    /**
     *  分页查询，并且对员工姓名做模糊查询  动态sql
     * @param pageQueryDTO
     * @return
     */
    Page<Employee> page(EmployeePageQueryDTO pageQueryDTO);


    /**
     *  员工修改功能， 需要动态sql
     * @param employee
     */
    @MyAutoFill(OperationType.UPDATE)
    void update(Employee employee);


    /**
     *  根据id查询
     * @param id
     * @return
     */
    @Select("select  id, name, username, phone, sex, id_number, status, create_time, update_time, create_user, update_user\n" +
            "from employee where id = #{id}")
    Employee findById(Long id);
}
