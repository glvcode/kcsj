package com.example.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.im.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Select("""
            select * from (
                select * from messages
                where type = 'PRIVATE'
                  and ((sender = #{user1} and receiver = #{user2})
                    or (sender = #{user2} and receiver = #{user1}))
                order by create_time desc
                limit 50
            ) t
            order by create_time asc
            """)
    List<Message> findPrivateHistory(@Param("user1") String user1, @Param("user2") String user2);

    @Select("""
            select * from (
                select * from messages
                where type = 'GROUP' and receiver = 'ALL'
                order by create_time desc
                limit 50
            ) t
            order by create_time asc
            """)
    List<Message> findGroupHistory();

    @Update("""
            update messages
            set is_read = 1, read_time = now()
            where sender = #{friendUsername}
              and receiver = #{currentUser}
              and type = 'PRIVATE'
              and is_read = 0
            """)
    int markPrivateRead(@Param("currentUser") String currentUser, @Param("friendUsername") String friendUsername);

    @Select("""
            select count(*) from messages
            where sender = #{friendUsername}
              and receiver = #{currentUser}
              and type = 'PRIVATE'
              and is_read = 0
            """)
    long countUnread(@Param("currentUser") String currentUser, @Param("friendUsername") String friendUsername);
}
