# 电影推荐系统

一个基于 Spring Boot + MyBatis-Plus + Vue 3 的完整电影推荐系统。

## 技术栈

### 后端
- Spring Boot 2.7.x
- Java 1.8
- Maven
- MyBatis-Plus
- MySQL 8.0

### 前端
- Vue 3
- Element Plus
- Vite
- Axios

## 功能特性

1. **用户管理**
   - 用户注册、登录
   - Session 管理

2. **电影管理**
   - 电影列表展示（分页）
   - 按电影名搜索
   - 按类型筛选
   - 电影详情查看

3. **评分系统**
   - 用户可对电影评分（1-5分）
   - 每人每部电影只能评一次，可修改

4. **推荐系统**
   - 基于用户的协同过滤算法
   - 如果用户评分少于3部，则推荐热门电影
   - 个性化电影推荐

5. **后台管理**
   - 管理员可以增删改查电影
   - 固定管理员账号：admin/123456

## 项目结构

```
movie/
├── movie-backend/          # Spring Boot 后端项目
│   ├── src/main/java/com/movie/
│   │   ├── entity/         # 实体类
│   │   ├── mapper/         # MyBatis-Plus Mapper
│   │   ├── service/        # 业务逻辑层
│   │   ├── controller/     # 控制器层
│   │   ├── config/         # 配置类
│   │   └── recommender/    # 推荐算法
│   ├── src/main/resources/
│   │   └── application.yml # 配置文件
│   ├── sql/                # SQL 脚本
│   └── pom.xml             # Maven 配置
└── movie-frontend/         # Vue 3 前端项目
    ├── src/
    │   ├── views/          # 页面组件
    │   ├── router/         # 路由配置
    │   ├── api/            # API 接口
    │   └── utils/          # 工具类
    ├── package.json        # 依赖配置
    └── vite.config.js      # Vite 配置
```

## 数据库设计

### 数据库名：movie_db

#### 用户表 (user)
```sql
id INT AUTO_INCREMENT PRIMARY KEY
username VARCHAR(50) UNIQUE NOT NULL
password VARCHAR(100) NOT NULL
nickname VARCHAR(50) NOT NULL
create_time DATETIME DEFAULT CURRENT_TIMESTAMP
```

#### 电影表 (movie)
```sql
id INT AUTO_INCREMENT PRIMARY KEY
title VARCHAR(200) NOT NULL
type VARCHAR(100) NOT NULL
director VARCHAR(100) NOT NULL
year INT NOT NULL
poster_url VARCHAR(500)
description TEXT
```

#### 评分表 (rating)
```sql
id INT AUTO_INCREMENT PRIMARY KEY
user_id INT NOT NULL
movie_id INT NOT NULL
score INT CHECK (score >= 1 AND score <= 5)
rating_time DATETIME DEFAULT CURRENT_TIMESTAMP
UNIQUE KEY unique_user_movie (user_id, movie_id)
```

## 安装和运行

### 环境要求
- Java 1.8+
- Maven 3.6+
- Node.js 14+
- MySQL 8.0+

### 后端运行步骤

1. **创建数据库**
   ```sql
   -- 执行 movie-backend/sql/movie_db.sql 文件
   -- 或者手动创建数据库和表
   ```

2. **修改数据库配置**
   ```yaml
   # 修改 movie-backend/src/main/resources/application.yml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/movie_db?useSSL=false&serverTimezone=Asia/Shanghai
       username: root
       password: 123456  # 修改为你的MySQL密码
   ```

3. **运行后端**
   ```bash
   cd movie-backend
   mvn clean install
   mvn spring-boot:run
   ```

   后端服务将在 http://localhost:8080 启动

### 前端运行步骤

1. **安装依赖**
   ```bash
   cd movie-frontend
   npm install
   ```

2. **运行前端**
   ```bash
   npm run dev
   ```

   前端服务将在 http://localhost:3000 启动

## 使用说明

### 测试账号
- 管理员账号：admin / 123456
- 普通用户：user1 / 123456
- 普通用户：user2 / 123456
- 普通用户：user3 / 123456

### 主要功能页面

1. **登录页面** (/login)
   - 用户登录和注册

2. **首页** (/home)
   - 电影列表展示
   - 搜索和筛选功能
   - 推荐电影获取

3. **电影详情页** (/movie/:id)
   - 电影详细信息
   - 评分功能

4. **后台管理** (/admin)
   - 电影增删改查（仅管理员可见）

## 推荐算法说明

系统实现了基于用户的协同过滤算法：

1. **数据准备**：查询所有用户对电影的评分记录
2. **矩阵构建**：构建用户-电影评分矩阵
3. **相似度计算**：使用皮尔逊相关系数计算用户相似度
4. **推荐生成**：
   - 如果用户评分少于3部，返回热门电影（按平均评分排序）
   - 否则，选取相似度最高的5个用户，从他们评分的电影中排除当前用户已评分的，按加权评分排序取前10部

## API 接口文档

### 用户相关
- POST /api/user/login - 用户登录
- POST /api/user/register - 用户注册
- GET /api/user/logout - 用户退出
- GET /api/user/current - 获取当前用户信息

### 电影相关
- GET /api/movie/list - 获取电影列表（分页）
- GET /api/movie/{id} - 获取电影详情
- POST /api/movie - 添加电影（管理员）
- PUT /api/movie - 更新电影（管理员）
- DELETE /api/movie/{id} - 删除电影（管理员）

### 评分相关
- POST /api/rating - 用户评分
- GET /api/rating/user/{movieId} - 获取用户对某电影的评分

### 推荐相关
- GET /api/recommend - 获取推荐电影

## 开发说明

### 后端开发
- 使用 MyBatis-Plus 简化数据库操作
- 统一返回结果封装
- 分页插件配置
- 推荐算法独立模块

### 前端开发
- Vue 3 Composition API
- Element Plus UI 组件库
- 路由守卫实现登录验证
- 响应式设计

## 注意事项

1. 确保 MySQL 服务已启动
2. 数据库连接配置需要根据实际情况修改
3. 推荐算法需要一定量的评分数据才能产生有效推荐
4. 系统使用 Session 进行用户状态管理，确保前后端在同一域名下运行

## 扩展建议

1. 可以添加电影收藏功能
2. 实现更复杂的推荐算法（如基于内容的推荐）
3. 添加电影评论功能
4. 实现图片上传功能，替代海报URL
5. 添加数据统计和可视化功能