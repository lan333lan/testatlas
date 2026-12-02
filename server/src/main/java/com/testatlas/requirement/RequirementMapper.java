package com.testatlas.requirement;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RequirementMapper {

    @Insert("""
            INSERT INTO requirement_analysis(user_id, project_id, raw_text, output_json)
            VALUES(#{userId}, #{projectId}, #{rawText}, #{outputJson})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RequirementAnalysis analysis);

    @Select("""
            SELECT * FROM requirement_analysis
            WHERE user_id = #{userId}
            ORDER BY id DESC LIMIT 20
            """)
    List<RequirementAnalysis> recent(@Param("userId") long userId);
}
