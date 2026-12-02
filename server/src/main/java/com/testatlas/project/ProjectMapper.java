package com.testatlas.project;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProjectMapper {

    @Insert("""
            INSERT INTO project(user_id, title, product_type, description, tags, visibility)
            VALUES(#{userId}, #{title}, #{productType}, #{description}, #{tags}, #{visibility})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Project project);

    @Select("""
            <script>
            SELECT p.*, (SELECT COUNT(*) FROM project_record r WHERE r.project_id = p.id) AS record_count
            FROM project p
            WHERE p.user_id = #{userId}
            <if test="keyword != null and keyword != ''">
              AND (p.title LIKE CONCAT('%', #{keyword}, '%')
                   OR p.tags LIKE CONCAT('%', #{keyword}, '%')
                   OR p.description LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY p.id DESC
            </script>
            """)
    List<Project> list(@Param("userId") long userId, @Param("keyword") String keyword);

    @Select("""
            SELECT p.*, (SELECT COUNT(*) FROM project_record r WHERE r.project_id = p.id) AS record_count
            FROM project p WHERE p.id = #{id} AND p.user_id = #{userId}
            """)
    Project findById(@Param("id") long id, @Param("userId") long userId);

    @Insert("""
            INSERT INTO project_record(project_id, test_item_id, result, how_tested, special_test)
            VALUES(#{projectId}, #{testItemId}, #{result}, #{howTested}, #{specialTest})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRecord(ProjectRecord record);

    @Select("""
            SELECT r.*, t.title AS test_item_title
            FROM project_record r
            LEFT JOIN test_item t ON t.id = r.test_item_id
            WHERE r.project_id = #{projectId}
            ORDER BY r.id DESC
            """)
    List<ProjectRecord> listRecords(@Param("projectId") long projectId);
}
