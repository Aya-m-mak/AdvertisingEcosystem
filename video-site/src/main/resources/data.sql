INSERT INTO videos
(code, title, category, description, video_url, duration_seconds)
VALUES
('VIDEO001',
 '学习笔记本电脑选购指南',
 '数码电子',
 '了解适合学习和办公的笔记本电脑。',
 '/videos/video001.mp4', 12),

('VIDEO002',
 '无线耳机使用指南',
 '数码电子',
 '体验无线耳机带来的便利。',
 '/videos/video002.mp4', 12),

('VIDEO003',
 '日常跑步运动指南',
 '运动服饰',
 '了解跑步装备的选择方法。',
 '/videos/video003.mp4', 12),

('VIDEO004',
 '舒适运动穿搭',
 '运动服饰',
 '分享实用的运动服饰搭配。',
 '/videos/video004.mp4', 12),

('VIDEO005',
 '家庭咖啡制作',
 '家居生活',
 '体验轻松舒适的家庭咖啡时光。',
 '/videos/video005.mp4', 12),

('VIDEO006',
 '打造温馨的家居空间',
 '家居生活',
 '发现提升生活品质的家居好物。',
 '/videos/video006.mp4', 12)

ON CONFLICT (code) DO NOTHING;
-- Append this UPDATE after the original INSERT in video-site/src/main/resources/data.sql.
-- Update metadata of the six existing videos without changing their IDs,
-- URLs, categories, publication dates, or recommendation data.
UPDATE videos AS v
SET title = d.title,
    description = d.description,
    duration_seconds = d.duration_seconds
FROM (VALUES
    ('VIDEO001', '学习与办公笔记本电脑', '展示笔记本电脑在学习和办公场景中的使用。', 26),
    ('VIDEO002', '头戴式耳机展示', '展示头戴式耳机的外观及细节。', 12),
    ('VIDEO003', '休闲运动鞋展示', '展示运动鞋在动态场景中的穿着效果。', 21),
    ('VIDEO004', '运动服饰与健身训练', '展示运动服饰在健身训练中的穿着效果。', 24),
    ('VIDEO005', '咖啡机制作咖啡', '近距离观看咖啡机制作咖啡的过程。', 13),
    ('VIDEO006', '家居空间与室内设计', '欣赏家居空间的家具搭配与室内布置。', 11)
) AS d(code, title, description, duration_seconds)
WHERE v.code = d.code;
