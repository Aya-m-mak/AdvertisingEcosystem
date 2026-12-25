
-- 初始化广告数据
INSERT INTO ads
(code, title, description, category, target_url)
VALUES
(
    'AD001',
    '轻薄笔记本电脑',
    '高性能处理器，适合学习与办公。',
    '数码电子',
    'http://localhost:8081/'
),
(
    'AD002',
    '无线蓝牙耳机',
    '享受清晰音质与舒适体验。',
    '数码电子',
    'http://localhost:8081/'
),
(
    'AD003',
    '休闲运动鞋',
    '舒适时尚，适合日常运动。',
    '运动服饰',
    'http://localhost:8081/'
),
(
    'AD004',
    '家用咖啡机',
    '轻松开启美好的每一天。',
    '家居生活',
    'http://localhost:8081/'
)
ON CONFLICT (code) DO NOTHING;

-- 初始化测试用户兴趣
INSERT INTO user_interests (user_id, category, score)
VALUES
    ('demo-001', '数码电子', 10),
    ('demo-002', '运动服饰', 10),
    ('demo-003', '家居生活', 10)
ON CONFLICT (user_id, category) DO NOTHING;

-- 更新广告商品链接
UPDATE ads
SET target_url = CASE code
    WHEN 'AD001' THEN 'http://localhost:8081/product.html?id=1'
    WHEN 'AD002' THEN 'http://localhost:8081/product.html?id=2'
    WHEN 'AD003' THEN 'http://localhost:8081/product.html?id=3'
    WHEN 'AD004' THEN 'http://localhost:8081/product.html?id=4'
END
WHERE code IN ('AD001', 'AD002', 'AD003', 'AD004');

-- 为原始演示广告补充商品编号，不重置预算、审核或历史统计
UPDATE ads SET product_id = CASE code
    WHEN 'AD001' THEN 1 WHEN 'AD002' THEN 2 WHEN 'AD003' THEN 3 WHEN 'AD004' THEN 4
END WHERE code IN ('AD001','AD002','AD003','AD004') AND product_id IS NULL;
