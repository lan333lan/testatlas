package com.testatlas.ai;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AiConfigMapper {

    @Select("""
            SELECT * FROM ai_config
            WHERE user_id = #{userId}
            ORDER BY id DESC LIMIT 1
            """)
    AiConfig findLatest(@Param("userId") long userId);

    @Delete("DELETE FROM ai_config WHERE user_id = #{userId}")
    int deleteByUser(@Param("userId") long userId);

    @Insert("""
            INSERT INTO ai_config(user_id, provider, base_url, api_key_encrypted, model, enabled)
            VALUES(#{userId}, #{provider}, #{baseUrl}, #{apiKeyEncrypted}, #{model}, #{enabled})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiConfig config);
}
