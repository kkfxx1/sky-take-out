package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.Map;


public interface UserMapper {

    @Select("select id, openid, name, phone, sex, id_number, avatar, create_time\n" +
            "from user where  openid = #{openid}")
    User findByOpenId(String openid);


    @Options(useGeneratedKeys = true,keyProperty = "id")
    @Insert("insert into user(openid, name, phone, sex, id_number, avatar, create_time)\n" +
            "values ( #{openid},#{name},#{phone},#{sex},#{idNumber},#{avatar},#{createTime} )")
    void save(User user);


    @Select("select id, openid, name, phone, sex, id_number, avatar, create_time\n" +
            "from user where  id = #{id}")
    User findById(Long id);

    Integer countByDate(Map<Object, Object> map);

}
