package com.example.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.demo.entity.Guest;

@Mapper
public interface GuestMapper {

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("INSERT INTO guests(event_id, name, phone, company, title)VALUES (#{eventId}, #{name}, #{phone}, #{company}, #{title})")
    int insert(Guest guest);
    
    @Select("SELECT id, event_id, name, phone, company, title FROM guests ORDER BY id LIMIT #{limit} OFFSET #{offset}")
    List<Guest> findPage(@Param("limit") int limit, @Param("offset") int offset);

    @Select("SELECT id, event_id, name, phone, company, title FROM guests WHERE name LIKE CONCAT('%', #{keyword}, '%') OR company LIKE CONCAT('%', #{keyword}, '%')")
    List<Guest> search(String keyword);

    @Update ("UPDATE guests SET name = #{name}, phone = #{phone}, company = #{company}, title = #{title} WHERE id = #{id}")
    int update(Guest guest);
    
    @Delete("DELETE FROM guests WHERE id = #{id}")
    int deleteById(int id);

    @Select("SELECT id, event_id, name, phone, company, title FROM guests WHERE event_id = #{eventId}")
    List<Guest> findByEventId(int eventId);

    @Select("SELECT id, event_id, name, phone, company, title FROM guests WHERE id = #{id}")
    Guest findById(int id);
}