# 宠物养成小程序 - 代码规范说明

## 项目结构

```
demo/
├── src/main/java/com/example/demo/
│   ├── common/              # 通用类
│   │   └── Result.java      # 统一响应封装
│   ├── config/              # 配置类
│   │   └── CorsConfig.java  # 跨域配置
│   ├── controller/          # 控制器层
│   │   └── GameController.java
│   ├── model/               # 实体层
│   │   └── Pet.java
│   ├── repository/          # 数据访问层
│   │   └── PetRepository.java
│   ├── service/             # 业务逻辑层
│   │   ├── PetService.java
│   │   └── MinesweeperService.java
│   └── DemoApplication.java # 启动类
└── pet-game-ui/             # 前端项目
```

## 代码规范

### 1. 统一响应格式
使用 `Result<T>` 类封装所有API响应：
```java
return Result.success(data);        // 成功响应
return Result.error(404, "消息");   // 错误响应
```

### 2. 分层架构
- **Controller**: 处理HTTP请求，参数校验，返回响应
- **Service**: 业务逻辑，事务管理（@Transactional）
- **Repository**: 数据访问，继承JpaRepository

### 3. 注释规范
- 类级别：使用Javadoc说明类的职责
- 方法级别：仅对复杂逻辑或公共方法添加注释
- 避免冗余注释（如 `// 设置名称`）

### 4. 事务管理
- Service层方法使用 `@Transactional` 确保数据一致性
- 涉及金币扣减、状态更新的操作必须在事务中执行

### 5. 命名规范
- 类名：大驼峰（PascalCase）
- 方法名：小驼峰（camelCase）
- 常量：全大写+下划线（UPPER_SNAKE_CASE）

## 主要功能

### 后端接口
- `POST /api/pet/create` - 创建宠物
- `GET /api/pet/{id}` - 获取宠物信息
- `POST /api/pet/{id}/feed` - 喂食（消耗20金币）
- `POST /api/pet/{id}/drink` - 喂水（消耗20金币）
- `POST /api/pet/{id}/interact` - 互动
- `POST /api/pet/minesweeper/start` - 开始扫雷
- `POST /api/pet/minesweeper/reveal` - 揭开格子/一键通关

### 业务规则
- 初始金币：100
- 喂食/喂水：消耗20金币，增加对应属性
- 扫雷胜利：奖励40金币
- 状态衰减：每小时饥饿-5，口渴-8

## 启动方式

### 后端
```bash
cd c:\Users\Administrator\Desktop\demo
.\mvnw.cmd spring-boot:run
```

### 前端
```bash
cd c:\Users\Administrator\Desktop\demo\pet-game-ui
npm run dev
```

## 数据库配置
编辑 `src/main/resources/application.properties`：
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pet_game?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=你的密码
spring.jpa.hibernate.ddl-auto=update
```
