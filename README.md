# 智能广告生态系统 AdvertisingEcosystem

## 一、项目简介

本项目为 Web 应用开发课程项目，采用 Spring Boot、RESTful API、PostgreSQL 和 H2 数据库，实现新闻网站、视频网站、广告平台及商品商城之间的协作，并包含独立的学生登录模块。

## 二、模块说明

| 模块 | 端口 | 数据库 |
|---|---|---|
| shop-service | 8081 | shop_db |
| ad-platform | 8082 | ad_db |
| news-site | 8083 | news_db |
| video-site | 8084 | video_db |
| student-login | 8085 | H2 student_db |

## 三、运行环境

- JDK 25（商城模块目标版本为 Java 21）
- Maven
- PostgreSQL 17
- IntelliJ IDEA

## 四、数据库配置

在 PostgreSQL 中创建四个空数据库：

    CREATE DATABASE shop_db;
    CREATE DATABASE ad_db;
    CREATE DATABASE news_db;
    CREATE DATABASE video_db;

首次运行前，在命令行执行商城数据库初始化：

    psql -h localhost -U postgres -d shop_db -v ON_ERROR_STOP=1 -f docs/shop_schema.sql
    psql -h localhost -U postgres -d shop_db -v ON_ERROR_STOP=1 -f docs/shop_products.sql

广告、新闻和视频模块包含 schema.sql 和 data.sql 初始化脚本。学生登录模块使用 H2 内存数据库。

## 五、应用配置

各模块提供 application.properties.example。

首次配置时，将其复制并重命名为 application.properties。
根据本机 PostgreSQL 设置 DB_USER 和 DB_PASSWORD 环境变量，也可以在本地配置文件中填写数据库账号及密码。

请不要将实际密码提交到 GitHub。

## 六、启动顺序

1. ShopApplication
2. AdApplication
3. NewsApplication
4. VideoApplication
5. StudentLoginApplication（独立模块）

确保对应数据库已创建并完成配置。

## 七、访问地址

- 商城：http://localhost:8081/
- 新闻网站：http://localhost:8083/
- 视频网站：http://localhost:8084/
- 广告服务：http://localhost:8082
- 学生登录服务：http://localhost:8085

## 八、功能测试

1. 打开新闻网站或视频网站。
2. 选择不同测试用户，刷新个性化广告推荐。
3. 点击广告，跳转至商城对应商品详情页面。
4. 在 ad_db 中检查广告展示及点击记录。

    SELECT site, ad_id, event_type, COUNT(*)
    FROM ad_events
    GROUP BY site, ad_id, event_type;

本项目使用演示商品及测试用户，不提供真实交易和支付服务。

## 学生登录系统测试说明

启动 StudentLoginApplication 前，在 IntelliJ IDEA 的运行配置中设置环境变量：

- TEST_STUDENT_ID=20260001
- TEST_STUDENT_PASSWORD=自行设置测试密码

启动后访问 http://localhost:8085/，使用上述测试账号和密码登录。
学生登录模块使用 H2 内存数据库。

