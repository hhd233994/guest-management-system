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
    void createEventShouldReturnEventWithGeneratedId () throws Exception{
        mockMvc.perform(post("/events")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"数博会主论坛\",\"eventDate\":\"2026-08-28\",\"location\":\"贵阳会议中心\",\"maxGuests\":500,\"description\":\"主论坛\"}"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200))

               .andExpect(jsonPath("$.data.id").isNumber())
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
               .andExpect(jsonPath("$.code").value(200))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"智能驾驶\"")));
               }

    @Test 
    void createGuestShouldReturnGuestWithGeneratedId () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"王子涵\",\"eventId\":\"1\",\"phone\":\"12345678910\",\"company\":\"意识\",\"title\":\"医药\"}"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200))

               .andExpect(jsonPath("$.data.id").isNumber())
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

    @Test 
    void updateGuestShouldChangeName () throws Exception{
        String body = mockMvc.perform(post("/guests")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"eventId\":2,\"name\":\"张三\",\"phone\":\"13800000001\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
int id = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");

               mockMvc.perform(put("/guests/" + id)
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":2,\"name\":\"李四\",\"phone\":\"13800000001\"}"))
               .andExpect(status().isOk());

               mockMvc.perform(get("/guests"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"李四\"")));
    }

    @Test 
    void deleteGuestShouldRemoveGuest() throws Exception{
         String body = mockMvc.perform(post("/guests")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"eventId\":2,\"name\":\"李四\",\"phone\":\"13800000001\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
int id = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");
            
               mockMvc.perform(delete("/guests/" + id))
               .andExpect(status().isOk());
               mockMvc.perform(get("/guests"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.not(
             org.hamcrest.Matchers.containsString("\"name\":\"李四\""))));
    }
    @Test 
    void duplicateGuestInSameEventShouldFail () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":2,\"name\":\"李四\",\"phone\":\"15885094576\"}"))
               .andExpect(status().isOk());
               
        mockMvc.perform(post("/guests")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"eventId\":2,\"name\":\"李四\",\"phone\":\"15885094576\"}"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(409))
               .andExpect(content().string(org.hamcrest.Matchers.containsString("该手机号已报名该活动")));
            }

            @Test 
    void searchGuestsShouldEventId () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":2,\"name\":\"李四\",\"phone\":\"15885094576\"}"))
               .andExpect(status().isOk());

                mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":3,\"name\":\"王吴\",\"phone\":\"15885094576\"}"))
               .andExpect(status().isOk());
              
         mockMvc.perform(get("/guests/by-event").param("eventId", "2"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"李四\"")));

                 mockMvc.perform(get("/guests/by-event").param("eventId", "2"))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.not(
             org.hamcrest.Matchers.containsString("\"name\":\"王吴\""))));
            }

            @Test 
    void searchGuestsShouldId () throws Exception{
        String body = mockMvc.perform(post("/guests")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"eventId\":2,\"name\":\"张三\",\"phone\":\"13800000001\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
int id = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");
              
        mockMvc.perform(get("/guests/" + id))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"张三\"")));
    }

    @Test 
    void getMissingGuestShouldReturn404Code () throws Exception{
               mockMvc.perform(get("/guests/999999"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(404))
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("没有找到嘉宾")));
    }

    @Test 
    void createGuestWithBlankNameShouldReturn400 () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"\",\"eventId\":\"1\",\"phone\":\"12345678910\",\"company\":\"意识\",\"title\":\"医药\"}"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(400))

               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("嘉宾姓名不能为空")));           
    }

     @Test 
    void createGuestWithInvalidPhoneShouldReturn400 () throws Exception{
        mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"name\":\"小王\",\"eventId\":\"1\",\"phone\":\"123456\",\"company\":\"意识\",\"title\":\"医药\"}"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(400))

               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("手机号格式不正确")));           
    }


  }