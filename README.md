# 商户群组推荐系统

基于群组推荐算法的商户推荐系统，前后端分离，含消费者端与后台管理端。

## 技术栈

- **前端**: Vue 3 + Vite + Element Plus + Vue Router + Pinia + Axios
- **后端**: Spring Boot 3.x + MyBatis-Plus + Spring Security + JWT + MySQL 8
- **算法 Mock**: Python FastAPI（端口 8001）

## 快速启动

### 1. 数据库

创建库并导入数据（MySQL 8）：

```bash
mysql -u root -p < sql/init.sql
```

或登录 MySQL 后执行 `sql/init.sql` 中的语句。默认库名：`rec_system`。  
后端首次启动会将管理员密码设为 `admin123`、普通用户密码设为 `user123`。

### 2. 后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库账号密码
mvn spring-boot:run
```

默认端口：8080。

### 3. Mock 算法服务

```bash
cd mock-algorithm
pip install -r requirements.txt
uvicorn main:app --reload --port 8001
```

若在 macOS 上出现 `SSL: CERTIFICATE_VERIFY_FAILED`，可改用（临时信任 PyPI 域名）：

```bash
pip install --trusted-host pypi.org --trusted-host files.pythonhosted.org -r requirements.txt
```

### 4. 前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问：http://localhost:5173

## 默认账号

| 角色     | 用户名   | 密码     |
|----------|----------|----------|
| 管理员   | admin    | admin123 |
| 普通用户 | zhangsan | user123  |

（其他示例用户密码均为 `user123`。）

## 路由说明

- `/`、`/home`：消费者首页（推荐列表，需登录）
- `/search`：商户搜索
- `/item/:itemId`：商户详情
- `/profile/*`：个人中心（历史足迹、收藏夹等，需登录）
- `/login`、`/register`：登录、注册
- `/admin/*`：后台管理（看板、用户管理、商户管理，仅管理员）

## 项目结构

```
rec-system/
├── frontend/     # Vue 3 前端
├── backend/      # Spring Boot 后端
├── mock-algorithm/  # 推荐算法 Mock 服务
├── sql/
│   └── init.sql # 数据库建表与示例数据
└── README.md
```
