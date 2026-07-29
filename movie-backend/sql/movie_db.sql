/*
 Navicat Premium Data Transfer

 Source Server         : dxy
 Source Server Type    : MySQL
 Source Server Version : 80017
 Source Host           : localhost:3306
 Source Schema         : movie_db

 Target Server Type    : MySQL
 Target Server Version : 80017
 File Encoding         : 65001

 Date: 12/05/2026 13:04:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for actor
-- ----------------------------
DROP TABLE IF EXISTS `actor`;
CREATE TABLE `actor`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '演员姓名',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `bio` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '简介',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '演员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of actor
-- ----------------------------

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `rating_id` int(11) NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_rating`(`user_id`, `rating_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_rating_id`(`rating_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment_like
-- ----------------------------
INSERT INTO `comment_like` VALUES (2, 2, 17, '2026-05-12 13:02:42');
INSERT INTO `comment_like` VALUES (3, 2, 18, '2026-05-12 13:02:59');

-- ----------------------------
-- Table structure for favorites
-- ----------------------------
DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `movie_id` int(11) NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_movie`(`user_id`, `movie_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_movie_id`(`movie_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorites
-- ----------------------------
INSERT INTO `favorites` VALUES (1, 1, 2, '2026-05-08 17:15:28');

-- ----------------------------
-- Table structure for movie
-- ----------------------------
DROP TABLE IF EXISTS `movie`;
CREATE TABLE `movie`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `director` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `year` int(11) NOT NULL,
  `poster_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of movie
-- ----------------------------
INSERT INTO `movie` VALUES (1, '肖申克的救赎', '剧情', '弗兰克德拉邦特', 1994, '/image/1.webp', '两个被囚禁在肖申克监狱的囚犯在多年的监禁中建立了深厚的友谊，通过共同的希望和梦想找到了救赎。');
INSERT INTO `movie` VALUES (2, '阿甘正传', '剧情', '罗伯特泽米吉斯', 1994, '/image/2.webp', '一个智商不高但心地善良的男子经历了美国历史上几个重要时期，他的纯真和善良感动了无数人。');
INSERT INTO `movie` VALUES (3, '泰坦尼克号', '爱情', '詹姆斯卡梅隆', 1997, '/image/3.webp', '在泰坦尼克号首航中，一个贵族少女和一个贫穷画家坠入爱河，但他们的爱情面临着阶级差异和灾难的考验。');
INSERT INTO `movie` VALUES (4, '盗梦空间', '科幻', '克里斯托弗诺兰', 2010, '/image/4.webp', '一群盗贼进入人们的梦境窃取机密，但这次他们面临的任务是在目标人物的潜意识中植入一个想法。');
INSERT INTO `movie` VALUES (5, '星际穿越', '科幻', '克里斯托弗诺兰', 2014, '/image/5.webp', '一群探险家利用新发现的虫洞穿越银河系，为人类寻找新的家园。');
INSERT INTO `movie` VALUES (6, '教父', '犯罪', '弗朗西斯福特科波拉', 1972, '/image/6.webp', '一个黑手党家族的故事，展现了权力、家庭和背叛的复杂关系。');
INSERT INTO `movie` VALUES (7, '这个杀手不太冷', '动作', '吕克贝松', 1994, '/image/7.webp', '一个职业杀手与一个小女孩之间不寻常的友谊故事。');
INSERT INTO `movie` VALUES (8, '千与千寻', '动画', '宫崎骏', 2001, '/image/8.webp', '一个小女孩在神秘的世界中冒险，寻找解救父母的方法。');
INSERT INTO `movie` VALUES (9, '美丽人生', '剧情', '罗伯托贝尼尼', 1997, '/image/9.webp', '一个犹太父亲在集中营中保护儿子，用游戏的方式让儿子相信他们正在参加一场比赛。');
INSERT INTO `movie` VALUES (10, '辛德勒的名单', '历史', '史蒂文斯皮尔伯格', 1993, '/image/10.webp', '一个德国商人拯救了上千名犹太人的真实故事。');
INSERT INTO `movie` VALUES (11, '霸王别姬', '剧情', '陈凯歌', 1993, '/image/11.webp', '两个京剧演员跨越半个世纪的友谊和爱情故事。');
INSERT INTO `movie` VALUES (12, '大话西游', '喜剧', '刘镇伟', 1995, '/image/12.webp', '一个关于爱情、命运和选择的奇幻故事。');

-- ----------------------------
-- Table structure for movie_actor
-- ----------------------------
DROP TABLE IF EXISTS `movie_actor`;
CREATE TABLE `movie_actor`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `movie_id` int(11) NOT NULL,
  `actor_id` int(11) NOT NULL,
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '饰演角色',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_movie_actor`(`movie_id`, `actor_id`) USING BTREE,
  INDEX `idx_movie_id`(`movie_id`) USING BTREE,
  INDEX `idx_actor_id`(`actor_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '电影演员关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of movie_actor
-- ----------------------------

-- ----------------------------
-- Table structure for movie_tag
-- ----------------------------
DROP TABLE IF EXISTS `movie_tag`;
CREATE TABLE `movie_tag`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `movie_id` int(11) NOT NULL,
  `tag_id` int(11) NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_movie_tag`(`movie_id`, `tag_id`) USING BTREE,
  INDEX `idx_movie_id`(`movie_id`) USING BTREE,
  INDEX `idx_tag_id`(`tag_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '电影标签关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of movie_tag
-- ----------------------------

-- ----------------------------
-- Table structure for rating
-- ----------------------------
DROP TABLE IF EXISTS `rating`;
CREATE TABLE `rating`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `movie_id` int(11) NOT NULL,
  `score` int(11) NULL DEFAULT NULL,
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `rating_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `unique_user_movie`(`user_id`, `movie_id`) USING BTREE,
  INDEX `movie_id`(`movie_id`) USING BTREE,
  CONSTRAINT `rating_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `rating_ibfk_2` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of rating
-- ----------------------------
INSERT INTO `rating` VALUES (1, 2, 1, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (2, 2, 2, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (3, 2, 3, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (4, 2, 4, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (5, 2, 5, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (6, 3, 1, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (7, 3, 2, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (8, 3, 3, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (9, 3, 6, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (10, 3, 7, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (11, 4, 4, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (12, 4, 5, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (13, 4, 6, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (14, 4, 8, 4, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (15, 4, 9, 5, NULL, '2026-04-17 11:10:25');
INSERT INTO `rating` VALUES (16, 1, 3, 5, NULL, '2026-04-28 10:57:21');
INSERT INTO `rating` VALUES (17, 1, 12, 4, '11111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111', '2026-04-28 11:51:26');
INSERT INTO `rating` VALUES (18, 1, 2, 5, '很励志的神作', '2026-05-08 17:15:49');

-- ----------------------------
-- Table structure for tag
-- ----------------------------
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签名称',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tag
-- ----------------------------
INSERT INTO `tag` VALUES (1, '感人', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (2, '搞笑', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (3, '悬疑', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (4, '惊悚', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (5, '动作', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (6, '科幻', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (7, '爱情', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (8, '动画', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (9, '冒险', '2026-05-12 12:36:40');
INSERT INTO `tag` VALUES (10, '奇幻', '2026-05-12 12:36:40');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'user',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'admin', '2026-04-17 10:06:05');
INSERT INTO `user` VALUES (2, 'user1', 'e10adc3949ba59abbe56e057f20f883e', '用户1', 'user', '2026-04-17 10:06:05');
INSERT INTO `user` VALUES (3, 'user2', 'e10adc3949ba59abbe56e057f20f883e', '用户2', 'user', '2026-04-17 10:06:05');
INSERT INTO `user` VALUES (4, 'user3', 'e10adc3949ba59abbe56e057f20f883e', '用户3', 'user', '2026-04-17 10:06:05');

SET FOREIGN_KEY_CHECKS = 1;
