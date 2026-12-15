package com.example.demo.mapper;
import java.util.List;
import com.example.demo.entity.Event;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper 
public interface EventMapper {
    @Insert("INSERT INTO events(name, event_date, location, max_guests, description)VALUES (#{name}, #{eventDate}, #{location}, #{maxGuests}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Event event);

    @Select("SELECT id, name, event_date, location, max_guests, description FROM events WHERE id = #{id}")
    Event findById(int id);

    @Select("SELECT id, name, event_date, location, max_guests, description FROM events")
    List<Event> findAll();
}
