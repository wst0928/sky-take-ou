package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    // @Insert("insert into user (openid, create_time) values (#{openid}, #{createTime})")
    void insert(User user);

    // 根据动态条件统计用户数量（参数改为 Map）
    Integer countByMap(Map<String, Object> map);
}