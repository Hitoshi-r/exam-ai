package com.examai.mapper;

import com.examai.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Insert("""
            INSERT INTO users(username, password, nickname)
            VALUES(#{username}, #{password}, #{nickname})
            """)
    void insert(User user);

    @Select("""
            SELECT id, username, password, nickname, create_time AS createTime
            FROM users
            WHERE username = #{username}
            LIMIT 1
            """)
    User findByUsername(@Param("username") String username);

    @Update("""
            UPDATE users
            SET password = #{password}
            WHERE id = #{id}
            """)
    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
