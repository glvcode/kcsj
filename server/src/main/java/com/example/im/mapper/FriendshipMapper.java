package com.example.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.im.entity.Friendship;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FriendshipMapper extends BaseMapper<Friendship> {

    @Select("select * from friendships where username = #{username} order by friend_username")
    List<Friendship> findByUsername(@Param("username") String username);

    @Select("select count(*) from friendships where username = #{username} and friend_username = #{friendUsername}")
    long countRelation(@Param("username") String username, @Param("friendUsername") String friendUsername);
}
