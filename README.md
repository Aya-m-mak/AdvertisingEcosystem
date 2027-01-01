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

### 期末版角色认证配置（本机演示）

首次启动或升级前，先确保四个 PostgreSQL 模块已有各自不受 Git 跟踪的 application.properties，数据库连接保持原样。Windows PowerShell（项目根目录）执行：

    powershell -ExecutionPolicy Bypass -File .\scripts\setup-demo.ps1

输入 y 后脚本生成四个不同的随机演示密码，写入各自忽略的本地配置文件；不会改数据库密码。管理员可在 ad-platform 的本地 application.properties 中查看 ECOSYSTEM_ADMIN_PASSWORD、ECOSYSTEM_SHOP_PASSWORD、ECOSYSTEM_NEWS_PASSWORD、ECOSYSTEM_VIDEO_PASSWORD。请勿提交或分享这些密码。每次运行脚本会更新演示密码；不必重复运行。

| 账号 | 角色 | 本地密码配置项 |
|---|---|---|
| admin-demo | 系统管理员 | ECOSYSTEM_ADMIN_PASSWORD |
| shop-demo | 广告投放商 / 商城商家 | ECOSYSTEM_SHOP_PASSWORD |
| news-demo | 新闻媒体广告位提供者 | ECOSYSTEM_NEWS_PASSWORD |
| video-demo | 视频媒体广告位提供者 | ECOSYSTEM_VIDEO_PASSWORD |

使用 `http://localhost:8082/manage.html` 登录不同账号，查阅各自权限。商家后台 `http://localhost:8081/merchant.html` 使用 shop-demo。
非 Windows 用户可以手动设置四个本地属性；平台模块需要全部四项，商城仅设置 SHOP，新闻仅设置 NEWS，视频仅设置 VIDEO；对应密码必须一致。平台和商城分别使用不同会话 cookie 名称。原本地 SQL 数据无需清空；平台启动自动追加所需表和列。

## 六、启动顺序

1. AdApplication
2. ShopApplication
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


## 九、期末功能验证（升级版）

1. 商城首页选择测试用户 demo-004，勾选同意上报测试浏览行为，进入一个商品详情。看到“浏览行为已上报”，点击“查看新闻推荐”或“查看视频推荐”，对应商品/类别广告优先显示。换一个类别浏览后再刷新媒体推荐。后台管理员可查看商品浏览记录和兴趣档案。demo-004 未预置兴趣；初次打开时为普通推荐。仅使用虚拟标识，取消勾选后不再上报浏览。
2. 商家后台添加及修改测试商品，选择商品、填写素材图片 URL、广告文案及预算，提交广告。广告平台 shop-demo 登录后可查看自己的广告、审核状态、展示及点击统计、预算和已用金额。
3. 管理员登录广告平台，查看待审核广告；通过或驳回，并可填写审核备注。未审核和被驳回广告不参与推荐。管理员可添加/停用电商及媒体会员、修改显示名称，维护测试用户兴趣档案。管理员的老版推荐测试入口仍保留。
4. 新闻/视频站点由各自媒体账号通过 HTTP Basic 调用平台 REST API；带测试用户标识请求推荐，媒体标识由认证账号决定，不能由浏览器请求指定。通过页面展示及点击继续记录事件。
5. 演示费用按展示 0.05 元/次、点击 0.50 元/次结算。广告预算不足时停止有费事件和后续展示；费用与事件在同一事务中记录。媒体账号只查看本站点结算数据，商家只查看自有广告，管理员查看全局。历史事件保留且不补收费，管理员推荐测试不计费；因此历史 CTR 不能作为实际广告效果。
6. 角色越权检查：退出后进入工作台应跳至登录页；媒体账户不能访问会员、审核、其他媒体结算及商家后台。管理界面使用会话、角色权限和 CSRF 防护，跨服务使用独立账号。演示账号密码不存入源码。
7. 商城、广告、新闻、视频仍有独立 PostgreSQL 数据库；商城浏览和广告提交只通过 HTTP 访问广告平台；媒体不直接访问广告库。学生登录模块独立保留，不作为广告平台的角色认证。

### 仅供本地课程演示

当前提供虚拟用户、演示素材、演示费用，不进行真实支付。媒体客户端的访客事件入口仅用于受控的本地课程演示，并未实现公网级防作弊、HTTPS、真实用户单点登录或跨站跟踪。实际部署需进一步完成安全和隐私评估。

## PostgreSQL 独立账号权限配置

如果商城使用独立数据库账号 shop_app，请在 shop_db 中由数据库管理员执行：

    GRANT USAGE ON SCHEMA public TO shop_app;
    GRANT SELECT, INSERT, UPDATE ON TABLE public.shop_users TO shop_app;
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.products TO shop_app;
    GRANT USAGE, SELECT ON SEQUENCE public.shop_users_id_seq, public.products_id_seq TO shop_app;

如使用其他数据库账号，请替换为实际账号。

## Docker 容器化部署（课程演示）

使用根目录 `compose.yaml` 运行商城、广告平台、新闻、视频及学生登录五个独立应用容器。
数据库 PostgreSQL 单独部署，包含五个业务数据库和独立账号；Nginx 统一转发各站点端口。
启动、环境配置、安全限制以及检查步骤见 [Docker 部署说明](docs/docker-deployment.md)。

## 云端在线演示
- 优选商城：https://47.86.24.135:8081/
- 精准广告投放平台：https://47.86.24.135:8082/
- 知新资讯：https://47.86.24.135:8083/
- 映知视频：https://47.86.24.135:8084/
- 学生登录系统：https://47.86.24.135:8085/
项目部署于阿里云 ECS，使用 Docker Compose、Nginx、Caddy 和 PostgreSQL。测试账号密码单独提供，不上传至 GitHub。
