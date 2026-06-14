# 外卖订餐管理系统

这是一个基于 Spring Boot 框架开发的外卖订餐管理系统，提供完整的餐饮业务解决方案。

## 项目简介

本系统是一款功能完善的外卖订餐管理平台，支持后台管理系统和用户端小程序双端应用。系统采用前后端分离架构，后端使用 Spring Boot + MyBatis + MySQL 技术栈，并集成了 Redis 缓存、微信支付、阿里 OSS 对象存储等能力。

## 技术栈

| 分类 | 技术 |
|------|------|
| 框架 | Spring Boot 2.7 |
| 数据库 | MySQL |
| 缓存 | Redis |
| ORM | MyBatis Plus |
| 安全 | JWT |
| 文件存储 | 阿里云 OSS |
| 支付 | 微信支付 |
| 实时通信 | WebSocket |

## 模块说明

```
sky-take-out
├── sky-common          # 公共模块（常量、异常、工具类、配置属性）
├── sky-pojo            # 实体类模块（Entity、DTO、VO）
└── sky-server         # 服务模块（Controller、Service、Mapper）
```

### sky-common 公共模块

- **constant**: 系统常量定义
- **context**: 上下文工具类
- **enumeration**: 枚举类型
- **exception**: 自定义异常
- **json**: JSON 处理
- **properties**: 配置属性类
- **result**: 统一返回结果
- **utils**: 工具类

### sky-pojo 实体模块

- **dto**: 数据传输对象
- **entity**: 数据实体
- **vo**: 视图对象

### sky-server 服务模块

- **controller**: 控制器层（admin/user 双端）
- **service**: 业务逻辑层
- **mapper**: 数据访问层
- **config**: 配置类
- **interceptor**: JWT 拦截器
- **task**: 定时任务
- **websocket**: WebSocket 通信

## 核心功能

### 后台管理端

- 员工管理（登录、增删改查）
- 菜品管理（菜品口味、分类）
- 套餐管理
- 分类管理
- 订单管理（接单、拒单、派送、完成）
- 数据报表（营业额、订单量、用户统计）
- 工作台数据概览

### 用户端

- 微信登录
- 菜品/套餐浏览
- 购物车
- 下单支付
- 订单管理
- 地址簿管理
- 催单提醒

## 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Redis 5.0+

## 配置说明

在 `application.yml` 中配置以下关键参数：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sky_take_out
    username: root
    password: root
  
  redis:
    host: localhost
    port: 6379

sky:
  jwt:
    admin-secret-key: your-secret-key
    admin-ttl: 7200000
    user-secret-key: your-secret-key
    user-ttl: 604800000
  
  alioss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key
    access-key-secret: your-secret
    bucket-name: your-bucket
  
  wechat:
    appid: your-appid
    secret: your-secret
    mchid: your-mchid
```

## 运行说明

1. 导入数据库脚本
2. 修改配置文件中的数据库、Redis 等连接信息
3. 执行 Maven 打包：
   ```bash
   mvn clean package
   ```
4. 启动应用：
   ```bash
   java -jar sky-server.jar
   ```

## 接口文档

系统提供完整的 RESTful API 接口，使用 Swagger2 生成接口文档。

| 模块 | 后台管理端 | 用户端 |
|------|-----------|--------|
| 分类 | `/admin/category` | `/user/category` |
| 菜品 | `/admin/dish` | `/user/dish` |
| 套餐 | `/admin/setmeal` | `/user/setmeal` |
| 订单 | `/admin/order` | `/user/order` |
| 购物车 | - | `/user/shoppingCart` |
| 地址簿 | - | `/user/addressBook` |
| 用户 | - | `/user/user` |

## 目录结构

```
src/main/java/com/sky/
├── SkyApplication.java          # 启动类
├── annotation/                  # 自定义注解
├── aspect/                       # AOP 切面
├── config/                       # 配置类
├── constant/                    # 常量定义
├── context/                     # 上下文
├── controller/
│   ├── admin/                   # 后台管理端控制器
│   └── user/                    # 用户端控制器
├── exception/                    # 异常处理
├── interceptor/                 # 拦截器
├── mapper/                      # 数据访问层
├── properties/                  # 配置属性
├── result/                      # 返回结果
├── service/                     # 业务接口
│   └── impl/                    # 业务实现
├── task/                        # 定时任务
├── utils/                       # 工具类
└── websocket/                   # WebSocket
```

## 许可证

MIT License