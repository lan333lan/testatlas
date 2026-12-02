package com.testatlas.auth;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM app_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    @Select("SELECT * FROM app_user WHERE id = #{id}")
    User findById(@Param("id") long id);

    @Select("SELECT COUNT(*) FROM app_user")
    long count();

    @Insert("""
            INSERT INTO app_user(username, password_hash, nickname, role)
            VALUES(#{username}, #{passwordHash}, #{nickname}, #{role})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
