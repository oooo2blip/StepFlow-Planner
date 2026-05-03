# 步骤流规划器 (Step Flow Planner)

一个前后端分离的项目步骤流规划器，用于管理目标和步骤，支持依赖关系和状态自动推进。

## 技术栈

- **前端**: Vue 3 + Vite + Axios
- **后端**: Spring Boot 3 + Spring Data JPA
- **数据库**: SQLite

## 核心功能

### 1. 目标管理
- 创建/编辑/删除目标
- 显示目标进度条
- 进度自动计算

### 2. 步骤系统
- 每个目标包含多个步骤
- 步骤有 4 种状态：
  - **未开始 (NOT_STARTED)** - 灰色
  - **可执行 (READY)** - 绿色
  - **进行中 (IN_PROGRESS)** - 蓝色
  - **已完成 (COMPLETED)** - 深绿色

### 3. 依赖关系
- 支持步骤之间的前置依赖
- 前置步骤完成后自动解锁后续步骤
- 防止循环依赖

### 4. 状态推进
- 自动更新步骤状态
- 完成步骤后自动解锁依赖它的步骤
- 驱动流程自动推进

### 5. 下一步推荐
- 自动找出当前可执行步骤
- 突出显示推荐的下一步操作

## 项目结构

```
StepFlow-Planner/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/stepflow/planner/
│   │   ├── config/            # 配置类
│   │   │   ├── CorsConfig.java           # CORS 跨域配置
│   │   │   ├── DataDirConfig.java        # 数据目录配置 (核心)
│   │   │   └── DataSourceConfig.java     # 数据源配置
│   │   ├── controller/        # REST API 控制器
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── enums/             # 枚举 (步骤状态)
│   │   ├── exception/         # 异常处理
│   │   ├── repository/        # 数据访问层
│   │   └── service/           # 业务逻辑层
│   ├── src/main/resources/
│   │   └── application.yml    # 应用配置 (详细注释)
│   ├── data/                   # 旧数据目录 (已废弃)
│   └── pom.xml                # Maven 依赖
├── frontend/                   # Vue 前端
│   ├── src/
│   │   ├── api/               # API 调用封装
│   │   ├── components/        # 可复用组件
│   │   ├── styles/            # 全局样式
│   │   ├── views/             # 页面视图
│   │   ├── App.vue            # 根组件
│   │   └── main.js            # 入口文件
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── readme.md
```

## 快速开始

### 环境要求

- JDK 17+
- Node.js 16+
- Maven

### 启动后端

```bash
cd backend

# 编译并运行
mvn spring-boot:run

# 或者先打包再运行
mvn clean package
java -jar target/planner-1.0.0.jar
```

后端服务将在 `http://localhost:8080` 启动。

### 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动。

### 访问应用

打开浏览器访问 `http://localhost:5173`

## API 接口

### 目标管理
- `GET /api/goals` - 获取所有目标
- `GET /api/goals/{id}` - 获取目标详情
- `POST /api/goals` - 创建目标
- `PUT /api/goals/{id}` - 更新目标
- `DELETE /api/goals/{id}` - 删除目标

### 步骤管理
- `GET /api/steps/goal/{goalId}` - 获取目标的所有步骤
- `GET /api/steps/{id}` - 获取步骤详情
- `POST /api/steps` - 创建步骤
- `PUT /api/steps/{id}` - 更新步骤
- `DELETE /api/steps/{id}` - 删除步骤

### 依赖管理
- `POST /api/steps/{stepId}/dependencies` - 添加依赖
- `DELETE /api/steps/{stepId}/dependencies/{prerequisiteStepId}` - 移除依赖

### 推荐接口
- `GET /api/steps/executable/goal/{goalId}` - 获取可执行步骤
- `GET /api/steps/recommended/goal/{goalId}` - 获取推荐步骤

## 使用说明

1. **创建目标**: 点击"创建新目标"按钮，输入目标名称和描述
2. **添加步骤**: 进入目标详情页，点击"添加步骤"按钮
3. **设置依赖**: 创建步骤时可以选择前置依赖步骤
4. **推进流程**: 
   - 点击"开始"将步骤状态从 READY 变为 IN_PROGRESS
   - 点击"完成"将步骤状态从 IN_PROGRESS 变为 COMPLETED
5. **查看推荐**: 在目标详情页顶部会显示推荐的下一步操作

## 数据库配置

SQLite 数据库文件默认存储在 `backend/data/stepflow.db`，会自动创建。

如需修改数据库路径，编辑 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:sqlite:./data/stepflow.db
```

## 状态流转

```
NOT_STARTED (未开始)
      ↓ (前置步骤全部完成)
    READY (可执行)
      ↓ (点击"开始")
IN_PROGRESS (进行中)
      ↓ (点击"完成")
  COMPLETED (已完成)
```

## 构建生产环境

### 后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/planner-1.0.0.jar
```

### 前端

```bash
cd frontend
npm run build
```

构建产物在 `frontend/dist` 目录，可以部署到任意静态服务器。

## 许可证

MIT License