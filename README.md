# 宿舍管理系统

基于 Spring Boot 3 + Vue 3 + Ant Design Vue 的宿舍管理系统，分为管理端与学生端：管理端负责学生、楼栋、房间、公告和账号管理；学生端支持按楼栋选床、查看公告和修改密码。

## 项目来源与致谢

本项目基于 Gitee 开源项目 [dorm-system](https://gitee.com/Marsfactory/dorm-system)（原作者：[程序员Mars](https://gitee.com/Marsfactory)）修改而来，参考仓库为 [chushijack/dorm-system](https://gitee.com/chushijack/dorm-system)，原项目采用 MIT License。感谢原作者的开源贡献。

相对原项目的改动：

- **新增学生端**：学号登录、我的宿舍、按楼栋可视化选床/换床、公告查看、修改密码
- **精简功能**：移除原项目的报修管理、考勤管理模块

## 技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot | 3.0.5（Java 17） |
| 持久层 | MyBatis-Plus | 3.5.5 |
| 数据库 | MySQL | 8.0 |
| 认证 | JJWT | 0.12.3 |
| 工具库 | Hutool / Lombok | 5.8.23 / 最新 |
| 前端框架 | Vue 3 + Vite | 3.4 / 5 |
| UI 组件库 | Ant Design Vue | 4.1 |
| 状态管理 | Pinia | 2.1 |
| 图表 | ECharts + vue-echarts | 5.4 / 6.6 |
| HTTP 客户端 | Axios | 1.6 |
| 路由 | Vue Router | 4.2 |

## 功能特性

### 管理端

- **双入口登录**：登录页可切换「管理员登录 / 学生登录」，基于 JWT + 角色路由守卫
- **数据看板**：学生总数、宿舍楼数量、已入住床位统计卡片；学生性别分布饼图、宿舍入住率环形图；快捷入口
- **学生管理**：增删改查、按学号/姓名/班级搜索、批量删除、分页
- **宿舍楼管理**：楼栋信息维护（楼号、名称、楼层、负责人、类型等）
- **房间管理**：房间信息维护，床位总数与剩余床位统计
- **公告管理**：公告增删改查、发布/草稿状态、浏览量统计
- **账号管理**：管理员账号维护、角色与启用/禁用状态

### 学生端

- **学号登录**：使用学号 + 独立密码登录，入口与管理端隔离
- **我的宿舍**：首页展示个人基本信息、所在楼栋/房间/床位
- **选择床位**：按楼栋浏览房间，床位号可视化选择，已占用床位禁用；支持更换床位，原床位自动释放
- **公告查看**：仅展示已发布公告，支持查看详情并累计浏览次数
- **修改密码**：校验原密码、新密码不少于 6 位、两次输入一致

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 16+

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

脚本会创建 `dorm_system` 数据库、5 张表并写入初始化数据。

### 2. 配置数据库连接

如本机账号密码与默认值不同，修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/dorm_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 123456
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：`http://localhost:8080/api`（`server.servlet.context-path=/api`）

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:3000`，开发服务器已配置 `/api` 代理到 `http://localhost:8080`。

生产构建 `npm run build`（产物在 `frontend/dist`），本地预览生产包 `npm run preview`。

## 默认账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 学生 | 2024001 ~ 2024500（学号） | 123456 |

> 学生密码在库中以 MD5 存储，默认密码 `123456` 的 MD5 为 `e10adc3949ba59abbe56e057f20f883e`。

## 初始化数据

- **楼栋**：9 栋（文苑 2 栋、静苑 4 栋、科苑 3 栋），每栋 4 层、每层 3 间
- **房间**：108 间，床位合计 612（六人间/四人间混合）
- **学生**：500 名，其中 125 名尚未选择床位
- **专业班级**：16 个专业、36 个班级
- **公告**：2 条已发布公告

## 数据库设计

| 表名 | 说明 | 主要字段 |
| --- | --- | --- |
| `sys_user` | 管理员表 | username、password、real_name、phone、avatar、status、role |
| `student` | 学生表 | student_no、password、name、gender、class_name、major、phone、room_id、bed_no、status |
| `building` | 宿舍楼表 | building_no、building_name、floors、manager、manager_phone、type、description |
| `room` | 房间表 | building_id、room_no、floor、bed_count、available_beds、type、status |
| `notice` | 公告表 | title、content、type、publisher_id、publisher、status、view_count |

所有表均含 `create_time`、`update_time`、`deleted`（逻辑删除：0 未删除 / 1 已删除）；`student` 表对 `(room_id, bed_no)` 建唯一索引，避免同房间床位重复分配。

## 接口说明

统一响应格式：

```json
{ "code": 200, "message": "操作成功", "data": {} }
```

### 认证

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 管理员登录 |
| GET | `/api/auth/info` | 当前管理员信息 |
| POST | `/api/auth/logout` | 退出登录 |
| POST | `/api/auth/register` | 管理员注册（测试用） |
| POST | `/api/student-auth/login` | 学生登录（学号 + 密码） |
| POST | `/api/student-auth/logout` | 学生退出登录 |

### 学生端门户（需学生令牌）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/student-portal/info` | 当前学生信息 |
| GET | `/api/student-portal/buildings` | 楼栋列表 |
| GET | `/api/student-portal/rooms` | 可选房间列表（可按楼栋过滤） |
| GET | `/api/student-portal/rooms/{id}` | 房间详情及已占用床位 |
| POST | `/api/student-portal/select-bed` | 选择/更换床位 |
| POST | `/api/student-portal/password` | 修改登录密码 |
| GET | `/api/student-portal/notices` | 已发布公告列表 |
| GET | `/api/student-portal/notices/{id}` | 公告详情（累加浏览量） |

### 学生管理

`GET /api/student/page`、`GET /api/student/list`、`GET /api/student/{id}`、`POST /api/student`、`PUT /api/student`、`DELETE /api/student/{id}`、`DELETE /api/student/batch`

### 宿舍楼管理

`GET /api/building/page`、`GET /api/building/list`、`GET /api/building/{id}`、`POST /api/building`、`PUT /api/building`、`DELETE /api/building/{id}`

### 房间管理

`GET /api/room/page`、`GET /api/room/list`、`GET /api/room/{id}`、`POST /api/room`、`PUT /api/room`、`DELETE /api/room/{id}`

### 公告管理

`GET /api/notice/page`、`GET /api/notice/{id}`、`POST /api/notice`、`PUT /api/notice`、`POST /api/notice/publish/{id}`、`DELETE /api/notice/{id}`

### 账号管理

`GET /api/user/page`、`GET /api/user/{id}`、`POST /api/user`、`PUT /api/user`、`DELETE /api/user/{id}`

分页参数统一为 `pageNum`（默认 1）、`pageSize`（默认 10）。

## 代码分层

- 后端 controller 只负责接收参数、调用 service、返回 `Result`，业务逻辑（密码加密、状态变更、床位计算、角色校验等）集中在 service 层
- 角色权限由 `JwtInterceptor` 统一校验：`/student-portal/**` 仅允许学生令牌访问，其余接口由管理员令牌访问
- 前端页面统一通过 `@/utils/request`（Axios 实例）调用接口，登录态与角色存于 Pinia 与 localStorage，路由守卫按角色分流

## 项目结构

```
dorm-system/
├── backend/                          # 后端
│   ├── src/main/java/com/dorm/
│   │   ├── common/                   # 统一响应、基础实体、异常处理
│   │   ├── config/                   # CORS、JWT 拦截器、MyBatis-Plus、自动填充
│   │   ├── controller/               # 认证、学生端门户、学生/楼栋/房间/公告/账号
│   │   ├── entity/                   # User、Student、Building、Room、Notice
│   │   ├── mapper/                   # MyBatis-Plus Mapper
│   │   ├── service/                  # 业务接口与实现
│   │   ├── utils/                    # JwtUtil 等
│   │   └── DormApplication.java
│   ├── src/main/resources/
│   │   └── application.yml           # 端口、数据源、JWT 等配置
│   └── pom.xml
│
├── frontend/                         # 前端
│   ├── src/
│   │   ├── layout/                   # 管理端布局、学生端布局
│   │   ├── router/                   # 路由与角色守卫
│   │   ├── stores/                   # user 状态管理
│   │   ├── utils/request.js          # Axios 实例与拦截器
│   │   ├── views/
│   │   │   ├── Login.vue             # 双入口登录
│   │   │   ├── Dashboard.vue         # 数据看板
│   │   │   ├── Student/              # 学生管理、学生端首页/选床/公告/改密
│   │   │   ├── Building/             # 楼栋管理
│   │   │   ├── Room/                 # 房间管理
│   │   │   ├── Notice/               # 公告管理
│   │   │   └── User/                 # 账号管理
│   │   ├── App.vue
│   │   └── main.js
│   ├── vite.config.js                # 端口 3000、/api 代理
│   └── package.json
│
├── sql/init.sql                      # 建库、建表与初始化数据
└── README.md
```

## 认证与安全

- JWT 令牌有效期 24 小时，请求头 `Authorization: Bearer {token}`
- 令牌中携带 `userId` 与 `role`（`admin` / `student`），前端路由守卫按角色分流，后端学生端接口二次校验角色
- 密码使用 MD5 加密存储，接口不返回密码字段
- 全局异常处理统一返回错误信息，前端拦截器统一提示并按 401 跳转登录
- 床位分配在服务层事务处理，避免并发重复占用
