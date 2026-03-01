-- 商户群组推荐系统 - 数据库初始化脚本
-- MySQL 8.x

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS rec_system DEFAULT CHARACTER SET utf8mb4;
USE rec_system;

-- 用户表（表名用反引号避免保留字）
CREATE TABLE IF NOT EXISTS `user` (
    user_id       VARCHAR(32)  PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(128)  NOT NULL,
    role          TINYINT      NOT NULL DEFAULT 0 COMMENT '0: 注册用户, 1: 后台管理员',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1: 正常, 0: 禁用',
    preference_tags JSON,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商户表
CREATE TABLE IF NOT EXISTS item (
    item_id         VARCHAR(32)  PRIMARY KEY,
    item_name       VARCHAR(128) NOT NULL,
    category        VARCHAR(64),
    address         VARCHAR(256),
    avg_rating      DECIMAL(4,3) DEFAULT 0.000,
    is_active       TINYINT      NOT NULL DEFAULT 1,
    source_platform VARCHAR(32),
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    review_id   VARCHAR(32)  PRIMARY KEY,
    user_id     VARCHAR(32)  NOT NULL,
    item_id     VARCHAR(32)  NOT NULL,
    rating      DECIMAL(4,3) NOT NULL,
    review_text TEXT,
    review_date DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted  TINYINT      NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (item_id) REFERENCES item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 社交关系表
CREATE TABLE IF NOT EXISTS user_friendship (
    friendship_id BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id      VARCHAR(32) NOT NULL,
    friend_id    VARCHAR(32) NOT NULL,
    UNIQUE KEY uq_friendship (user_id, friend_id),
    FOREIGN KEY (user_id)   REFERENCES `user`(user_id),
    FOREIGN KEY (friend_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    favorite_id BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id     VARCHAR(32) NOT NULL,
    item_id     VARCHAR(32) NOT NULL,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_favorite (user_id, item_id),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (item_id) REFERENCES item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 历史足迹表
CREATE TABLE IF NOT EXISTS user_history (
    history_id BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id    VARCHAR(32) NOT NULL,
    item_id    VARCHAR(32) NOT NULL,
    visited_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (item_id) REFERENCES item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 推荐日志表
CREATE TABLE IF NOT EXISTS recommendation_log (
    log_id         BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id        VARCHAR(32) NOT NULL,
    item_id        VARCHAR(32) NOT NULL,
    recommended_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_clicked    TINYINT     NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (item_id) REFERENCES item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== 示例数据 ==========
-- 密码为 BCrypt 加密，后端启动时会用 BCrypt("admin123") / BCrypt("user123") 覆盖
INSERT INTO `user` (user_id, username, password_hash, role, status) VALUES
('u_admin', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 1),
('u_001', 'zhangsan', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_002', 'lisi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_003', 'wangwu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 0),
('u_004', 'zhaoliu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_005', 'sunqi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_006', 'zhouba', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_007', 'wujiu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_008', 'zhengshi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_009', 'chenyi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1),
('u_010', 'liuer', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, 1)
ON DUPLICATE KEY UPDATE username=VALUES(username);

-- 商户（20+ 条）
INSERT INTO item (item_id, item_name, category, address, avg_rating, is_active, source_platform) VALUES
('i_001', '川味小厨', '中餐', '北京市朝阳区建国路88号', 0.850, 1, 'Yelp'),
('i_002', '樱之味日料', '日料', '上海市浦东新区陆家嘴路100号', 0.920, 1, 'Yelp'),
('i_003', '星语咖啡', '咖啡', '广州市天河区体育西路101号', 0.780, 1, 'Foursquare'),
('i_004', '麦香烘焙坊', '烘焙', '深圳市南山区科技园南路200号', 0.880, 1, 'Yelp'),
('i_005', '海底捞火锅', '火锅', '杭州市西湖区文三路500号', 0.910, 1, 'Foursquare'),
('i_006', '西堤牛排', '西餐', '成都市武侯区天府大道666号', 0.860, 1, 'Yelp'),
('i_007', '江南小馆', '中餐', '南京市鼓楼区中山北路200号', 0.820, 1, 'Foursquare'),
('i_008', '居酒屋一番', '日料', '北京市海淀区中关村大街1号', 0.750, 1, 'Yelp'),
('i_009', '蓝山咖啡', '咖啡', '上海市静安区南京西路300号', 0.830, 1, 'Foursquare'),
('i_010', '甜蜜时光', '烘焙', '广州市越秀区北京路50号', 0.790, 1, 'Yelp'),
('i_011', '巴奴毛肚火锅', '火锅', '武汉市洪山区光谷大道100号', 0.870, 1, 'Foursquare'),
('i_012', '意式餐厅', '西餐', '西安市雁塔区高新路88号', 0.840, 1, 'Yelp'),
('i_013', '湘味轩', '中餐', '长沙市岳麓区麓山南路200号', 0.810, 1, 'Foursquare'),
('i_014', '松坂日料', '日料', '天津市和平区南京路150号', 0.890, 1, 'Yelp'),
('i_015', '研磨时光', '咖啡', '青岛市市南区香港中路80号', 0.760, 1, 'Foursquare'),
('i_016', '法式烘焙', '烘焙', '大连市中山区人民路60号', 0.900, 1, 'Yelp'),
('i_017', '小龙坎火锅', '火锅', '重庆市渝中区解放碑步行街', 0.880, 1, 'Foursquare'),
('i_018', '爵士西餐', '西餐', '厦门市思明区鹭江道100号', 0.820, 1, 'Yelp'),
('i_019', '粤味居', '中餐', '珠海市香洲区情侣路200号', 0.850, 1, 'Foursquare'),
('i_020', '深夜食堂', '日料', '苏州市姑苏区观前街50号', 0.770, 1, 'Yelp')
ON DUPLICATE KEY UPDATE item_name=VALUES(item_name);

-- 评价（50+ 条，rating 在 [0,1]）
INSERT INTO review (review_id, user_id, item_id, rating, review_text) VALUES
('r_001', 'u_001', 'i_001', 0.85, '味道不错，推荐'),
('r_002', 'u_002', 'i_001', 0.80, '环境一般'),
('r_003', 'u_003', 'i_002', 0.95, '非常好吃'),
('r_004', 'u_004', 'i_002', 0.88, '刺身新鲜'),
('r_005', 'u_005', 'i_003', 0.75, '咖啡还行'),
('r_006', 'u_001', 'i_003', 0.82, '拿铁好喝'),
('r_007', 'u_006', 'i_004', 0.90, '面包很香'),
('r_008', 'u_002', 'i_004', 0.85, '蛋糕不错'),
('r_009', 'u_007', 'i_005', 0.92, '服务好'),
('r_010', 'u_003', 'i_005', 0.88, '锅底正宗'),
('r_011', 'u_008', 'i_006', 0.86, '牛排嫩'),
('r_012', 'u_004', 'i_006', 0.84, '价格适中'),
('r_013', 'u_009', 'i_007', 0.78, '家常菜'),
('r_014', 'u_005', 'i_007', 0.82, '分量足'),
('r_015', 'u_010', 'i_008', 0.72, '一般'),
('r_016', 'u_001', 'i_008', 0.76, '烧鸟可以'),
('r_017', 'u_002', 'i_009', 0.85, '手冲不错'),
('r_018', 'u_006', 'i_009', 0.80, '环境安静'),
('r_019', 'u_007', 'i_010', 0.78, '甜点好吃'),
('r_020', 'u_003', 'i_010', 0.82, '推荐泡芙'),
('r_021', 'u_008', 'i_011', 0.88, '毛肚新鲜'),
('r_022', 'u_004', 'i_011', 0.85, '辣度合适'),
('r_023', 'u_009', 'i_012', 0.83, '意面好吃'),
('r_024', 'u_005', 'i_012', 0.86, '披萨不错'),
('r_025', 'u_010', 'i_013', 0.79, '湘菜正宗'),
('r_026', 'u_001', 'i_013', 0.81, '辣'),
('r_027', 'u_002', 'i_014', 0.90, '刺身品质高'),
('r_028', 'u_006', 'i_014', 0.87, '环境好'),
('r_029', 'u_007', 'i_015', 0.74, '普通'),
('r_030', 'u_003', 'i_015', 0.77, '位置方便'),
('r_031', 'u_008', 'i_016', 0.92, '可颂绝了'),
('r_032', 'u_004', 'i_016', 0.88, '法棍好吃'),
('r_033', 'u_009', 'i_017', 0.86, '牛油锅底香'),
('r_034', 'u_005', 'i_017', 0.90, '排队久但值'),
('r_035', 'u_010', 'i_018', 0.81, '牛排可以'),
('r_036', 'u_001', 'i_018', 0.83, '氛围好'),
('r_037', 'u_002', 'i_019', 0.84, '粤式正宗'),
('r_038', 'u_006', 'i_019', 0.86, '煲仔饭好吃'),
('r_039', 'u_007', 'i_020', 0.75, '宵夜不错'),
('r_040', 'u_003', 'i_020', 0.73, '拉面一般'),
('r_041', 'u_008', 'i_001', 0.82, '回锅肉好吃'),
('r_042', 'u_004', 'i_003', 0.79, '美式不错'),
('r_043', 'u_009', 'i_005', 0.91, '番茄锅推荐'),
('r_044', 'u_010', 'i_007', 0.80, '小炒肉好吃'),
('r_045', 'u_001', 'i_009', 0.84, '澳白好喝'),
('r_046', 'u_002', 'i_011', 0.86, '菌汤锅也好'),
('r_047', 'u_006', 'i_013', 0.78, '剁椒鱼头'),
('r_048', 'u_007', 'i_016', 0.89, '马卡龙甜'),
('r_049', 'u_003', 'i_017', 0.87, '酥肉必点'),
('r_050', 'u_008', 'i_019', 0.85, '烧鹅好吃')
ON DUPLICATE KEY UPDATE rating=VALUES(rating);

-- 收藏
INSERT INTO user_favorite (user_id, item_id) VALUES
('u_001', 'i_001'), ('u_001', 'i_002'), ('u_001', 'i_005'),
('u_002', 'i_004'), ('u_002', 'i_009'),
('u_004', 'i_006'), ('u_004', 'i_011'),
('u_005', 'i_003'), ('u_005', 'i_010'),
('u_006', 'i_007'), ('u_006', 'i_014'),
('u_007', 'i_016'), ('u_008', 'i_012'),
('u_009', 'i_017'), ('u_010', 'i_019')
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

-- 历史足迹
INSERT INTO user_history (user_id, item_id, visited_at) VALUES
('u_001', 'i_001', '2024-02-01 12:00:00'), ('u_001', 'i_002', '2024-02-02 18:00:00'), ('u_001', 'i_005', '2024-02-05 19:00:00'),
('u_002', 'i_004', '2024-02-03 14:00:00'), ('u_002', 'i_009', '2024-02-04 10:00:00'),
('u_004', 'i_006', '2024-02-06 12:30:00'), ('u_004', 'i_011', '2024-02-07 18:00:00'),
('u_005', 'i_003', '2024-02-08 09:00:00'), ('u_005', 'i_010', '2024-02-09 15:00:00'),
('u_006', 'i_007', '2024-02-10 12:00:00'), ('u_006', 'i_014', '2024-02-11 19:00:00')
ON DUPLICATE KEY UPDATE visited_at=VALUES(visited_at);

-- 推荐日志（30+ 条，is_clicked 随机 0/1）
INSERT INTO recommendation_log (user_id, item_id, is_clicked, recommended_at) VALUES
('u_001', 'i_001', 1, '2024-02-01 11:00:00'), ('u_001', 'i_002', 1, '2024-02-01 11:00:00'), ('u_001', 'i_003', 0, '2024-02-01 11:00:00'),
('u_001', 'i_004', 1, '2024-02-01 11:00:00'), ('u_001', 'i_005', 1, '2024-02-01 11:00:00'),
('u_002', 'i_002', 0, '2024-02-02 10:00:00'), ('u_002', 'i_004', 1, '2024-02-02 10:00:00'), ('u_002', 'i_006', 0, '2024-02-02 10:00:00'),
('u_002', 'i_008', 1, '2024-02-02 10:00:00'), ('u_002', 'i_009', 1, '2024-02-02 10:00:00'),
('u_003', 'i_001', 1, '2024-02-03 09:00:00'), ('u_003', 'i_005', 0, '2024-02-03 09:00:00'), ('u_003', 'i_007', 1, '2024-02-03 09:00:00'),
('u_004', 'i_006', 1, '2024-02-04 12:00:00'), ('u_004', 'i_010', 0, '2024-02-04 12:00:00'), ('u_004', 'i_011', 1, '2024-02-04 12:00:00'),
('u_005', 'i_003', 1, '2024-02-05 14:00:00'), ('u_005', 'i_009', 1, '2024-02-05 14:00:00'), ('u_005', 'i_012', 0, '2024-02-05 14:00:00'),
('u_006', 'i_007', 0, '2024-02-06 11:00:00'), ('u_006', 'i_014', 1, '2024-02-06 11:00:00'), ('u_006', 'i_016', 1, '2024-02-06 11:00:00'),
('u_007', 'i_005', 1, '2024-02-07 18:00:00'), ('u_007', 'i_016', 1, '2024-02-07 18:00:00'), ('u_007', 'i_017', 0, '2024-02-07 18:00:00'),
('u_008', 'i_006', 1, '2024-02-08 12:00:00'), ('u_008', 'i_012', 1, '2024-02-08 12:00:00'), ('u_008', 'i_018', 0, '2024-02-08 12:00:00'),
('u_009', 'i_011', 0, '2024-02-09 19:00:00'), ('u_009', 'i_017', 1, '2024-02-09 19:00:00'), ('u_010', 'i_019', 1, '2024-02-10 13:00:00')
ON DUPLICATE KEY UPDATE is_clicked=VALUES(is_clicked);
