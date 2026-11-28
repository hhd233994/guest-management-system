package com.example.demo;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DemoApplicationTests {
    @Autowired 
    private  MockMvc mockMvc;

    @Test
    void contextLoads() {
    }
    
    @Test
    void addBookShouldReturnConfirmation() throws Exception{
        mockMvc.perform(post("/books")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":1,\"title\":\"Java入门\",\"author\":\"张三\"}"))
               .andExpect(status().isOk())
             .andExpect(content().string("收到图书：Java入门"));
    }
    @Test 
    void getBooksShouldReturnAddedBook () throws Exception{
        mockMvc.perform(post("/books")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":2,\"title\":\"查询测试书\",\"author\":\"李四\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/books"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"title\":\"查询测试书\"")));
    }
    @Test 
    void searchBooksShouldReturnMatchingBook () throws Exception{
        mockMvc.perform(post("/books")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":5,\"title\":\"老人与海\",\"author\":\"海明威\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/books/search").param("author","海明威"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"title\":\"老人与海\"")));
    }
    
    @Test 
    void updateBookShouldChangeTitle() throws Exception{
        mockMvc.perform(post("/books")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":3,\"title\":\"更新前的书\",\"author\":\"李四\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(put("/books/3")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":3,\"title\":\"更新后的书\",\"author\":\"李四\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/books"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"title\":\"更新后的书\"")));
    }

    @Test 
    void deleteBookShouldRemoveBook() throws Exception{
        mockMvc.perform(post("/books")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"id\":4,\"title\":\"待删除的书\",\"author\":\"王五\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(delete("/books/4"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/books"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.not(
                    org.hamcrest.Matchers.containsString("\"title\":\"待删除的书\""))));
    }

    @Test 
    void createEventShouldReturnEventWithGeneratedId () throws Exception{
        mockMvc.perform(post("/events")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"数博会主论坛\",\"eventDate\":\"2026-08-28\",\"location\":\"贵阳会议中心\",\"maxGuests\":500,\"description\":\"主论坛\"}"))
               .andExpect(status().isOk())

               .andExpect(jsonPath("$.id").isNumber())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"数博会主论坛\"")));
        }


    @Test 
    void getEventsShouldReturnCreatedEvent () throws Exception{
        mockMvc.perform(post("/events")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"智能驾驶\",\"eventDate\":\"2026-08-29\",\"location\":\"贵阳会议中心\",\"maxGuests\":500,\"description\":\"主论坛\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/events"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"智能驾驶\"")));
               }

    @Test 
    void createGuestShouldReturnGuestWithGeneratedId () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"王子涵\",\"eventId\":\"1\",\"phone\":\"12345678\",\"company\":\"意识\",\"title\":\"医药\"}"))
               .andExpect(status().isOk())

               .andExpect(jsonPath("$.id").isNumber())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"王子涵\"")));           
    }

    @Test 
    void getGuestsShouldSupportPagination () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":1,\"name\":\"张三\",\"phone\":\"13414144114\",\"company\":\"医药\",\"title\":\"经理\"}"))
               .andExpect(status().isOk());
         
       mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":1,\"name\":\"张一\",\"phone\":\"13414144124\",\"company\":\"医药\",\"title\":\"经理\"}"))
               .andExpect(status().isOk());

       mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":1,\"name\":\"张宇\",\"phone\":\"13434144124\",\"company\":\"医药\",\"title\":\"经理\"}"))
               .andExpect(status().isOk());
        
               mockMvc.perform(get("/guests").param("page", "2").param("size", "2"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"张宇\"")))
                .andExpect(content().string(
               org.hamcrest.Matchers.not(
               org.hamcrest.Matchers.containsString("\"name\":\"张三\""))));           
    }

    @Test 
    void searchGuestsShouldMatchNameOrCompany () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":1,\"name\":\"小李\",\"phone\":\"13434144125\",\"company\":\"医主\",\"title\":\"经理\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":2,\"name\":\"小宇\",\"phone\":\"13434244125\",\"company\":\"医毅\",\"title\":\"经理\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/guests/search").param("keyword", "小李"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"小李\"")))
                .andExpect(content().string(
                 org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("\"name\":\"小宇\""))));           
    }


}