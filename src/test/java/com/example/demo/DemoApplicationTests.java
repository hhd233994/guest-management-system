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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DemoApplicationTests {
    private byte[] buildTestExcel(String[][] rows) throws Exception {
    try (org.apache.poi.ss.usermodel.Workbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
         java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
        org.apache.poi.ss.usermodel.Sheet sheet = wb.createSheet();
        for (int r = 0; r < rows.length; r++) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(r);
            for (int c = 0; c < rows[r].length; c++) {
                row.createCell(c).setCellValue(rows[r][c]);
            }
        }
        wb.write(out);
        return out.toByteArray();
    }
}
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

    @Test 
    void importGuestsShouldReportRowErrors() throws Exception{
     String body = mockMvc.perform(post("/events")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\":\"数博会主论坛\",\"eventDate\":\"2026-08-28\",\"location\":\"贵阳会议中心\",\"maxGuests\":500,\"description\":\"主论坛\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
int id = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");
       String[][] rows = {
    {"姓名", "手机号", "单位", "职务"},
    {"张三", "13800138000", "贵阳科技", "工程师"},
    {"", "13900139000", "某公司", "经理"},
    {"李四", "12345", "某公司", "总监"},
    {"", "999", "某公司", "助理"}

 };
         byte[] excelBytes = buildTestExcel(rows);
         MockMultipartFile file = new MockMultipartFile(
        "file", "guests.xlsx",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        excelBytes);

 mockMvc.perform(multipart("/guests/import").file(file).param("eventId", String.valueOf(id)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200))
               .andExpect(jsonPath("$.data.totalCount").value(4))
               .andExpect(jsonPath("$.data.errorCount").value(3))
               .andExpect(jsonPath("$.data.validCount").value(1))
               .andExpect(jsonPath("$.data.errors[0].rowNum").value(3))
               .andExpect(jsonPath("$.data.errors[1].rowNum").value(4))
               .andExpect(jsonPath("$.data.errors[2].rowNum").value(5))
               
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("手机号格式不正确")))
                .andExpect(content().string(
                org.hamcrest.Matchers.containsString("嘉宾姓名不能为空")));          
    }
    @Test 
    void importGuestsShouldCheckDuplicateAndLimitAndSaveValidRows () throws Exception{
        String body = mockMvc.perform(post("/events")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\":\"数博会主论坛\",\"eventDate\":\"2026-08-28\",\"location\":\"贵阳会议中心\",\"maxGuests\":2,\"description\":\"主论坛\"}"))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
int eventId = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");

               mockMvc.perform(post("/guests")
               .contentType(MediaType.APPLICATION_JSON)
               .content("{\"eventId\":"+ eventId + ",\"name\":\"李有\",\"phone\":\"13800138001\"}"))
               .andExpect(status().isOk());

               String[][] rows = {
    {"姓名", "手机号", "单位", "职务"},
    {"张三", "13800138002", "贵阳科技", "工程师"},
    {"李留", "13800138002", "某公司", "经理"},
    {"李四", "13800138001", "某公司", "总监"},
    {"李吴", "13800138003", "某公司", "助理"}

 };             byte[] excelBytes = buildTestExcel(rows);
                MockMultipartFile file = new MockMultipartFile(
                "file", "guests.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelBytes);

                mockMvc.perform(multipart("/guests/import").file(file).param("eventId", String.valueOf(eventId)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200))
               .andExpect(jsonPath("$.data.totalCount").value(4))
               .andExpect(jsonPath("$.data.errorCount").value(3))
               .andExpect(jsonPath("$.data.validCount").value(1))
               .andExpect(jsonPath("$.data.errors[0].rowNum").value(3))
               .andExpect(jsonPath("$.data.errors[1].rowNum").value(4))
               .andExpect(jsonPath("$.data.errors[2].rowNum").value(5))
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("表内手机号重复")))
                .andExpect(content().string(
                org.hamcrest.Matchers.containsString("该手机号已报名该活动")))
                .andExpect(content().string(
                org.hamcrest.Matchers.containsString("超出活动人数上限")));

                 mockMvc.perform(get("/guests/by-event").param("eventId", String.valueOf(eventId)))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.containsString("\"name\":\"张三\"")));

                 mockMvc.perform(get("/guests/by-event").param("eventId", String.valueOf(eventId)))
               .andExpect(status().isOk())
               .andExpect(content().string(
                org.hamcrest.Matchers.not(
             org.hamcrest.Matchers.containsString("\"name\":\"李吴\""))));
            }
    }


