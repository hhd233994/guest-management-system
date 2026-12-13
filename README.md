# guest-management-system · 会展嘉宾信息管理系统（开发中）

## 项目背景

做这个项目的起因和实习时接触到的会展嘉宾信息有关：2026 年数博会期间，我负责嘉宾证件信息的录入；在会展系统做测试时，也见过工作人员把嘉宾名单整理成 Excel 批量导入，导入前系统会逐行校验，把有问题的行列出来。

当时我不清楚这套校验是怎么实现的，就想自己从零做一个类似的系统，把"读 Excel、逐行校验、把第几行有什么问题返回给用户"这一步真正写出来，同时把 Spring Boot + MyBatis + MySQL 从接口到数据库的整套流程走一遍。

## 当前进度

- [x] Controller → Service → Mapper 三层架构
- [x] 活动表（`events`）与嘉宾表（`guests`）建表及 `(event_id, phone)` 联合唯一索引防重复报名（`sql/init.sql`）
- [x] 活动与嘉宾核心 REST 接口（10 个接口：增删改查、分页、模糊搜索、按活动查询、主键回填）
- [x] 统一返回封装 `Result<T>`、全局异常处理 `@RestControllerAdvice`（404 / 409 / 400）、`@Valid` 参数校验
- [x] Excel 批量导入（上）：上传 `.xlsx` → Apache POI 解析 → 逐行校验必填与手机号格式 → 返回“第几行、什么问题”报告（暂不入库）
- [x] MockMvc 接口自动化测试 15 个（含 `MockMultipartFile` 内存构造带错 `.xlsx` 上传测试），独立测试库 + `@Transactional` 自动回滚
- [ ] Excel 批量导入（下）：表内/库内查重、活动人数上限校验及事务批量入库
- [ ] Linux 服务器部署上线
- [ ] 用户注册与登录鉴权

## 技术栈

- Java 17
- Spring Boot 4.1.1（Spring Web、Spring Validation）
- MyBatis（mybatis-spring-boot-starter 4.0.0，注解写 SQL）
- MySQL 8
- Apache POI（`poi-ooxml 5.3.0`，解析与生成 `.xlsx`）
- Maven
- JUnit 5 + MockMvc + JsonPath

## 接口一览

统一返回格式：`{"code": 200, "message": "ok", "data": ...}`（异常与校验失败返回对应错误码 `400` / `404` / `409` 及提示信息）。

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/events` | 新增活动（回填自增主键） |
| GET | `/events` | 查询全部活动 |
| POST | `/guests` | 新增嘉宾（`@Valid` 校验必填与 11 位手机号；同活动重复手机号返回 `409`） |
| GET | `/guests?page=1&size=10` | 分页查询嘉宾 |
| GET | `/guests/{id}` | 按 ID 查询单条嘉宾（不存在返回 `404`） |
| GET | `/guests/search?keyword=` | 按姓名或单位模糊搜索嘉宾 |
| GET | `/guests/by-event?eventId=` | 按活动 ID 查询嘉宾列表 |
| PUT | `/guests/{id}` | 修改嘉宾信息（`@Valid` 校验；不存在返回 `404`） |
| DELETE | `/guests/{id}` | 删除嘉宾（不存在返回 `404`） |
| POST | `/guests/import?eventId=` | 上传 `.xlsx`（`file` 表单字段），逐行校验并返回总行数、合法数、错误数及错误行明细 |

## 本地运行

1. 建库建表（开发库 `day14_db`、测试库 `day14_test_db`，两库均执行 `sql/init.sql`）：

   ```bash
   mysql -u root -p day14_db < sql/init.sql
   mysql -u root -p day14_test_db < sql/init.sql
   ```

2. 在项目目录下新建 `application-local.properties`，写入本机数据库密码（已被 `.gitignore` 忽略，不进仓库）：

   ```properties
   spring.datasource.password=你的密码
   ```

3. 运行测试 / 启动服务：

   ```bash
   mvn test
   mvn spring-boot:run
   ```

## 测试说明

- 测试启用 `test` profile（`@ActiveProfiles("test")`），连接独立测试库 `day14_test_db`，不污染开发数据
- 测试类加了 `@Transactional`，每个测试结束后自动回滚，测试之间互不干扰
- Excel 导入测试在内存中动态构造包含正常行、缺姓名行、手机号格式错误行、多错行的 `.xlsx` 文件，通过 `MockMultipartFile` 模拟上传并校验返回的统计数和具体错误行号
