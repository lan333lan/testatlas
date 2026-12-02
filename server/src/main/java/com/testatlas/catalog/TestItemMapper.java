package com.testatlas.catalog;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TestItemMapper {

    @Select("""
            <script>
            SELECT t.*, c.name AS category_name
            FROM test_item t
            LEFT JOIN category c ON c.id = t.category_id
            <where>
              <if test="type != null and type != ''">AND t.test_type = #{type}</if>
              <if test="target != null and target != ''">AND t.target = #{target}</if>
              <if test="maxDifficulty != null and maxDifficulty > 0">AND t.difficulty &lt;= #{maxDifficulty}</if>
              <if test="categoryId != null and categoryId > 0">AND t.category_id = #{categoryId}</if>
              <if test="keyword != null and keyword != ''">
                AND (t.title LIKE CONCAT('%', #{keyword}, '%') OR t.tags LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY t.difficulty ASC, t.id ASC
            </script>
            """)
    List<TestItem> search(@Param("type") String type,
                          @Param("target") String target,
                          @Param("maxDifficulty") Integer maxDifficulty,
                          @Param("categoryId") Long categoryId,
                          @Param("keyword") String keyword);

    @Select("""
            SELECT t.*, c.name AS category_name
            FROM test_item t LEFT JOIN category c ON c.id = t.category_id
            WHERE t.id = #{id}
            """)
    TestItem findById(@Param("id") long id);

    @Select("SELECT COUNT(*) FROM test_item")
    long count();

    @Insert("""
            INSERT IGNORE INTO test_item(category_id, title, test_type, target, difficulty, priority,
                                         scenario, tags, steps, expected, tools, pitfalls)
            VALUES(#{categoryId}, #{title}, #{testType}, #{target}, #{difficulty}, #{priority},
                   #{scenario}, #{tags}, #{steps}, #{expected}, #{tools}, #{pitfalls})
            """)
    int insertIgnore(TestItem item);
}
