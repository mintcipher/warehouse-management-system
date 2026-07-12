# 物料管理系统 (Material Management System)

基于 Spring Boot 2.6.13 构建的企业级物料管理系统，提供完整的物料采购、库存管理、领用审批等功能。

## 技术栈

| 分类 | 技术 | 版本 |
| :--- | :--- | :--- |
| 语言 | Java | 17 |
| 框架 | Spring Boot | 2.6.13 |
| ORM | MyBatis-Plus | 3.5.3 |
| 数据库 | MySQL | 8.0+ |
| 认证 | JWT (自定义) | - |
| 工具 | Lombok | 1.18.36 |

## 项目结构

```
backend/
├── src/main/java/com/example/materialsystem/
│   ├── annotation/          # 自定义注解（权限控制）
│   ├── common/              # 通用类（Result 统一响应）
│   ├── config/              # 配置类（CORS、MyBatis-Plus、JWT 等）
│   ├── controller/          # 控制层（REST API）
│   ├── dto/                 # 数据传输对象
│   ├── entity/              # 实体类（数据库映射）
│   ├── enums/               # 枚举类
│   ├── interceptor/         # 拦截器（JWT 认证、权限校验）
│   ├── mapper/              # 数据访问层（MyBatis-Plus）
│   ├── service/             # 服务层（业务逻辑）
│   ├── util/                # 工具类（JWT 工具）
│   ├── vo/                  # 视图对象
│   ├── AppLauncher.java     # 应用启动器
│   └── MaterialSystemApplication.java  # Spring Boot 启动类
├── src/main/resources/
│   ├── static/              # 前端打包后的静态资源（生产环境）
│   ├── application.properties  # 应用配置
│   └── material_db.sql      # 数据库初始化脚本
└── pom.xml                  # Maven 配置
```

## 功能模块

| 模块 | 功能说明 | 权限标识 |
| :--- | :--- | :--- |
| **物料管理** | 物料的增删改查、图片上传 | `menu:material` |
| **供应商管理** | 供应商信息管理 | `menu:supplier` |
| **采购管理** | 采购单创建、审核、入库 | `menu:purchase` |
| **库存管理** | 库存查询、流水记录 | `menu:stock` |
| **领用管理** | 领用申请、审批流程 | `menu:issue` |
| **用户管理** | 用户信息管理、密码重置 | `menu:user` |
| **角色管理** | 角色定义、权限分配 | `menu:role` |

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE material_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本：
```bash
mysql -u root -p material_db < src/main/resources/material_db.sql
```

### 配置文件

修改 `src/main/resources/application.properties`：

```properties
# 数据库连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/material_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_p

# JWT 配置
jwt.secret=your_secret_key
jwt.expiration=86400000
```

### 启动方式

**开发态运行：**
```bash
cd backend
mvn spring-boot:run
```

**打包构建：**
```bash
cd backend
mvn clean package
```

**运行打包后的 Jar：**
```bash
java -jar target/material-system-0.0.1-SNAPSHOT.jar
```

### 访问地址

- **后端接口**: http://localhost:8080
- **前端页面**: http://localhost:8080/index.html

## API 接口

### 认证接口

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/auth/login` | 用户登录 | 公开 |
| POST | `/api/auth/register` | 用户注册 | 公开 |
| POST | `/api/auth/logout` | 用户登出 | 登录 |
| POST | `/api/auth/refresh` | 刷新 Token | 登录 |

### 物料管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/material/page` | 分页查询物料列表 | material:view |
| GET | `/api/material/detail/{id}` | 获取物料详情 | material:view |
| POST | `/api/material/add` | 新增物料 | material:add |
| PUT | `/api/material/update` | 更新物料 | material:edit |
| DELETE | `/api/material/delete/{id}` | 删除物料 | material:delete |
| POST | `/api/material/upload` | 上传物料图片 | 登录 |

### 供应商管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/supplier/page` | 分页查询供应商列表 | ADMIN, BUYER |
| POST | `/api/supplier/add` | 新增供应商 | ADMIN, BUYER |
| PUT | `/api/supplier/update` | 更新供应商 | ADMIN, BUYER |
| DELETE | `/api/supplier/delete/{id}` | 删除供应商 | ADMIN, BUYER |

### 采购管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/purchase/page` | 分页查询采购单列表 | 登录 |
| GET | `/api/purchase/get/{id}` | 获取采购单详情 | 登录 |
| POST | `/api/purchase/create` | 创建采购单 | ADMIN, BUYER |
| PUT | `/api/purchase/approve/{id}` | 审核采购单 | ADMIN |
| PUT | `/api/purchase/receive/{id}` | 采购入库 | ADMIN, STORE_KEEPER |
| PUT | `/api/purchase/cancel/{id}` | 取消采购单 | ADMIN |
| DELETE | `/api/purchase/delete/{id}` | 删除采购单 | ADMIN |

### 库存管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/stock/page` | 分页查询库存列表 | 登录 |
| GET | `/api/stock/list` | 查询所有库存 | 登录 |
| GET | `/api/stock/{materialId}` | 获取物料库存 | 登录 |
| POST | `/api/stock/flow/page` | 查询库存流水 | 登录 |

### 领用管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/issue/page` | 分页查询领用记录 | 登录 |
| POST | `/api/issue/submit` | 提交出库申请 | 登录 |
| POST | `/api/issue/create` | 创建出入库申请 | 登录 |
| PUT | `/api/issue/approve/{id}` | 审批通过 | ADMIN, WAREHOUSE_ADMIN |
| PUT | `/api/issue/approve` | 审批通过（Body参数） | ADMIN, WAREHOUSE_ADMIN |
| PUT | `/api/issue/reject/{id}` | 拒绝申请 | ADMIN, WAREHOUSE_ADMIN |

### 用户管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/user/page` | 分页查询用户列表 | user:view |
| POST | `/api/user/add` | 新增用户 | user:add |
| PUT | `/api/user/update` | 更新用户 | user:edit |
| DELETE | `/api/user/delete/{id}` | 删除用户 | user:delete |
| PUT | `/api/user/resetPwd/{id}` | 重置密码 | user:edit |
| PUT | `/api/user/toggleStatus/{id}` | 启用/禁用用户 | user:edit |
| GET | `/api/user/current` | 获取当前用户信息 | 登录 |
| PUT | `/api/user/changePwd` | 修改自己的密码 | 登录 |
| PUT | `/api/user/updateProfile` | 修改个人信息 | 登录 |

### 角色管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| POST | `/api/role/page` | 分页查询角色列表 | 登录 |
| GET | `/api/role/list` | 查询所有角色 | 登录 |
| POST | `/api/role/add` | 新增角色 | 登录 |
| PUT | `/api/role/update` | 更新角色 | 登录 |
| DELETE | `/api/role/delete/{id}` | 删除角色 | 登录 |

### 权限管理

| 方法 | 路径 | 描述 | 权限 |
| :--- | :--- | :--- | :--- |
| GET | `/api/permission/my-permissions` | 获取当前用户权限列表 | 登录 |
| GET | `/api/permission/my-codes` | 获取当前用户权限标识集合 | 登录 |
| GET | `/api/permission/my-menus` | 获取当前用户菜单权限 | 登录 |

## 数据库表结构

| 表名 | 说明 |
| :--- | :--- |
| `user` | 用户表 |
| `role` | 角色表 |
| `permission` | 权限表 |
| `user_role` | 用户角色关联表 |
| `role_permission` | 角色权限关联表 |
| `material` | 物料表 |
| `supplier` | 供应商表 |
| `purchase_order` | 采购单表 |
| `stock` | 库存表 |
| `stock_flow` | 库存流水表 |
| `issue_record` | 领用记录表 |

## 默认用户

系统初始化时创建以下测试用户：

| 用户名 | 密码 | 角色 | 描述 |
| :--- | :--- | :--- | :--- |
| `admin` | `123456` | 超级管理员 | 拥有所有权限 |
| `warehouse` | `123456` | 仓库管理员 | 负责仓库管理、出入库审批 |
| `user` | `123456` | 普通用户 | 可查询库存、发起出入库申请 |

## 角色权限说明

| 角色 | 权限范围 |
| :--- | :--- |
| **超级管理员 (ADMIN)** | 所有菜单和操作权限，用户管理，角色管理 |
| **仓库管理员 (WAREHOUSE_ADMIN)** | 出入库登记、审批、库存管理、物料管理 |
| **普通用户 (USER)** | 查询库存、查询出入库信息、发起出入库申请、修改密码 |

## 安全特性

- **JWT 认证**: 使用 JSON Web Token 进行无状态认证
- **权限拦截**: 通过 `@RequireRole` 和 `@RequirePermission` 注解实现细粒度权限控制
- **密码加密**: 使用 BCrypt 加密存储用户密码
- **CORS 配置**: 支持跨域请求
- **RBAC 模型**: 基于角色的访问控制（用户-角色-权限）

## 开发说明

### 代码规范

- 遵循 Spring Boot 最佳实践
- 使用 Lombok 简化代码
- 使用 MyBatis-Plus 实现数据访问
- 异常统一处理（GlobalExceptionHandler）
- 统一响应格式（Result 类）

### 扩展开发

1. **新增实体**: 在 `entity/` 目录创建实体类
2. **新增Mapper**: 在 `mapper/` 目录创建 Mapper 接口
3. **新增Service**: 在 `service/` 目录创建服务接口和实现类
4. **新增Controller**: 在 `controller/` 目录创建控制器

## License

MIT License

## 联系方式

如有问题或建议，请联系开发团队。