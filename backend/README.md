# 宿舍管理系统 - 后端

## 技术栈

- Spring Boot 3.2.0
- MyBatis-Plus 3.5.5
- MySQL 8.0
- JWT 认证
- Lombok
- Hutool 工具库

## 快速开始

### 1. 数据库准备

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init.sql
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/dorm_system
    username: root
    password: your_password  # 修改为你的密码
```

### 3. 启动项目

```bash
# 方式一：使用 Maven
mvn spring-boot:run

# 方式二：使用 IDE
直接运行 com.dorm.DormApplication 类
```

访问：http://localhost:8080/api

## 项目结构

```
backend/
├── src/main/java/com/dorm/
│   ├── common/              # 公共类
│   │   ├── BaseEntity.java      # 实体基类
│   │   ├── PageResult.java      # 分页结果
│   │   └── Result.java          # 统一响应
│   ├── config/              # 配置类
│   │   ├── CorsConfig.java          # 跨域配置
│   │   ├── JwtInterceptor.java      # JWT拦截器
│   │   ├── MetaObjectHandlerConfig  # 自动填充
│   │   ├── MyBatisPlusConfig.java   # MyBatis-Plus配置
│   │   └── WebMvcConfig.java        # Web配置
│   ├── controller/          # 控制器
│   │   ├── AuthController.java      # 认证
│   │   ├── StudentController.java   # 学生
│   │   ├── BuildingController.java  # 宿舍楼
│   │   ├── RoomController.java      # 房间
│   │   ├── AttendanceController.java # 考勤
│   │   ├── NoticeController.java    # 公告
│   │   └── UserController.java      # 用户
│   ├── entity/              # 实体类
│   │   ├── User.java
│   │   ├── Student.java
│   │   ├── Building.java
│   │   ├── Room.java
│   │   ├── Attendance.java
│   │   └── Notice.java
│   ├── mapper/              # Mapper接口
│   ├── service/             # 服务层
│   │   ├── impl/                # 实现类
│   │   └── *.java               # 接口
│   ├── utils/               # 工具类
│   │   └── JwtUtil.java         # JWT工具
│   ├── exception/           # 异常处理
│   │   └── GlobalExceptionHandler.java
│   └── DormApplication.java # 启动类
├── src/main/resources/
│   ├── application.yml      # 配置文件
│   └── mapper/              # XML映射文件
├── sql/
│   └── init.sql            # 数据库初始化脚本
└── pom.xml                 # Maven配置
```

## 主要功能

### 认证授权
- JWT Token 认证
- 登录/退出
- Token 自动刷新
- 权限拦截

### 学生管理
- 增删改查
- 分页查询
- 多条件搜索
- 批量删除

### 宿舍管理
- 宿舍楼管理
- 房间管理
- 床位统计
- 宿舍分配

### 考勤管理
- 考勤记录
- 时间范围查询
- 类型分类

### 公告管理
- 发布公告
- 草稿保存
- 浏览统计

### 用户管理
- 用户增删改查
- 角色管理
- 状态管理

## API 文档

### 认证接口

#### 登录
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}

Response:
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": { ... }
  }
}
```

#### 获取用户信息
```
GET /api/auth/info
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 数据接口

所有数据接口都需要在请求头中携带 Token：
```
Authorization: Bearer {token}
```

#### 分页查询
```
GET /api/{module}/page?pageNum=1&pageSize=10&...

Response:
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  }
}
```

## 数据库设计

### 用户表 (sys_user)
- id: 主键
- username: 用户名
- password: 密码（MD5加密）
- real_name: 真实姓名
- phone: 手机号
- status: 状态
- role: 角色

### 学生表 (student)
- id: 主键
- student_no: 学号
- name: 姓名
- gender: 性别
- class_name: 班级
- major: 专业
- phone: 电话
- room_id: 房间ID

### 宿舍楼表 (building)
- id: 主键
- building_no: 楼栋号
- building_name: 楼栋名称
- floors: 楼层数
- manager: 负责人
- type: 类型

### 房间表 (room)
- id: 主键
- building_id: 楼栋ID
- room_no: 房间号
- floor: 楼层
- bed_count: 床位总数
- available_beds: 剩余床位

### 考勤表 (attendance)
- id: 主键
- student_id: 学生ID
- room_id: 房间ID
- date: 日期
- type: 类型
- reason: 原因

### 公告表 (notice)
- id: 主键
- title: 标题
- content: 内容
- type: 类型
- status: 状态
- view_count: 浏览次数

## 配置说明

### JWT 配置
```yaml
jwt:
  secret: dorm-system-secret-key-2024-very-long-secret-key-for-security
  expiration: 86400000  # 24小时
  header: Authorization
  prefix: Bearer 
```

### 数据库配置
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/dorm_system
    username: root
    password: root
```

### MyBatis-Plus 配置
```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true  # 驼峰命名转换
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # SQL日志
  global-config:
    db-config:
      id-type: auto  # 主键自增
      logic-delete-field: deleted  # 逻辑删除字段
```

## 开发规范

### 1. 命名规范
- 类名：大驼峰（PascalCase）
- 方法名：小驼峰（camelCase）
- 常量：全大写下划线分隔
- 包名：全小写

### 2. 注释规范
- 类和接口需要添加 JavaDoc 注释
- 方法需要说明功能、参数和返回值
- 复杂逻辑需要添加行内注释

### 3. 异常处理
- 使用全局异常处理器
- 抛出有意义的异常信息
- 避免空指针异常

### 4. 日志规范
- 使用 SLF4J 日志框架
- 合理设置日志级别
- 记录关键操作日志

## 常见问题

### 1. 端口被占用
修改 `application.yml` 中的端口号：
```yaml
server:
  port: 8080  # 修改为其他端口
```

### 2. 数据库连接失败
- 检查 MySQL 是否启动
- 检查用户名密码是否正确
- 检查数据库是否存在

### 3. JWT Token 验证失败
- 检查 Token 是否过期
- 检查请求头格式是否正确
- 检查 secret 配置是否一致

## 许可证

MIT License

