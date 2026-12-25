# 期末验收清单（在实际运行环境执行）

本文件是测试计划，不是已通过的测试结果。升级版保留原项目与历史数据。

| 顺序 | 实际测试操作 | 预期结果 |
|---|---|---|
| 1 | 启动广告平台，再启动商城、新闻、视频 | 四个站点启动；不重新建库、不清空旧数据 |
| 2 | 访问商城，选择 demo-004，授权上报，浏览咖啡机 | 商品详情显示浏览行为已上报 |
| 3 | 从详情页进入新闻及视频推荐 | 同一 demo-004 优先推荐咖啡机/家居类别 |
| 4 | 浏览运动鞋，再进入媒体推荐 | 推荐优先类别切换到运动服饰 |
| 5 | 商家登录商城后台，新增测试商品、编辑价格和库存 | 列表和详情显示变化 |
| 6 | 商家选择商品，填标题、素材、预算并提交 | 广告平台商家工作台显示待审核 |
| 7 | 管理员查看素材、驳回或批准 | 只有审核通过的广告可以投放 |
| 8 | 媒体展示并点击获批广告 | 记录站点、展示和点击；每次展示 0.05 元、每次点击 0.50 元 |
| 9 | 使用 news-demo 和 video-demo 分别登录广告平台 | 每个账号仅能看到自己的结算记录 |
| 10 | 管理员停用测试媒体账号再启用 | 停用期间该账号不能获取广告；恢复后正常 |
| 11 | 媒体账号直接访问 /api/manage/members | HTTP 403 |
| 12 | 检查无凭据的 /api/integration/recommend?userId=demo-004 | HTTP 401 |

## 在 ad_db 执行的只读验证 SQL

浏览行为：

```sql
SELECT user_id,product_id,category,site,created_at
FROM product_views ORDER BY id DESC LIMIT 15;
```

广告审核与预算：

```sql
SELECT code,title,review_status,budget,spent,budget-spent AS remaining
FROM ads ORDER BY id;
```

按媒体结算：

```sql
SELECT site,COUNT(*) FILTER(WHERE event_type='IMPRESSION') AS impressions,
COUNT(*) FILTER(WHERE event_type='CLICK') AS clicks,SUM(charge) AS settlement
FROM ad_events GROUP BY site ORDER BY site;
```

原有记录 charge=0，新记录根据事件计费。管理员测试不计费。仅运行测试用户和演示商品；禁止截图或提交实际密码。
