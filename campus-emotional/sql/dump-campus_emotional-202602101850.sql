-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: campus_emotional
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `dialogue_record`
--

DROP TABLE IF EXISTS `dialogue_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dialogue_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID',
  `user_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户ID',
  `dialogue_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT 'general' COMMENT '对话类型：emergency/resource/daily',
  `input_content` text COLLATE utf8mb4_unicode_ci COMMENT '用户输入',
  `ai_response` text COLLATE utf8mb4_unicode_ci COMMENT 'AI回复',
  `scene_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '场景类型',
  `emotion_score` int DEFAULT NULL COMMENT '情绪分数',
  `response_time_ms` int DEFAULT NULL COMMENT '响应时间(毫秒)',
  `is_safety_passed` tinyint DEFAULT '1' COMMENT '是否通过安全检查',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_dialogue_type` (`dialogue_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dialogue_record`
--

LOCK TABLES `dialogue_record` WRITE;
/*!40000 ALTER TABLE `dialogue_record` DISABLE KEYS */;
INSERT INTO `dialogue_record` VALUES (1,'DLG001','U001','emergency','我现在感觉特别焦虑，晚上睡不着怎么办？','我理解你现在的焦虑感受。失眠确实让人很困扰。可以尝试4-7-8呼吸法：吸气4秒，屏气7秒，呼气8秒，重复几次。另外建议白天适当运动，睡前避免使用手机。如果持续失眠，可以联系心理咨询中心。','exam_stress',2,1250,1,'2026-02-10 18:06:15'),(2,'DLG002','U002','resource','最近压力大，有什么可以放松的地方推荐吗？','校园里有几个不错的放松场所：1. 图书馆3层西区开放学习区，环境舒适；2. 心理咨询中心提供专业支持；3. 周五有情绪管理工作坊可以参加。你可以根据自己的需要选择。','daily',4,980,1,'2026-02-10 18:06:15'),(3,'DLG003','U003','daily','今天心情很好，分享一下喜悦！','听到你心情很好，真为你高兴！😊 好心情是宝贵的财富。你可以把这份好心情记录下来，或者做点让自己更开心的事。记住这种感觉，在心情低落时可以回忆起来。','general',8,850,1,'2026-02-10 18:06:15');
/*!40000 ALTER TABLE `dialogue_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `emergency_flow`
--

DROP TABLE IF EXISTS `emergency_flow`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `emergency_flow` (
  `flow_id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID',
  `user_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `current_step` int DEFAULT '1' COMMENT '当前步骤：1-情绪选择，2-详情追问，3-生成方案',
  `selected_emotion` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '选择的情绪类型',
  `emotion_details` text COLLATE utf8mb4_unicode_ci COMMENT '情绪详情',
  `user_responses` json DEFAULT NULL COMMENT '用户回答记录',
  `is_completed` tinyint DEFAULT '0' COMMENT '是否完成：0-进行中，1-已完成',
  `start_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `total_duration` int DEFAULT NULL COMMENT '总用时(秒)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`flow_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_completed` (`is_completed`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='急救流程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `emergency_flow`
--

LOCK TABLES `emergency_flow` WRITE;
/*!40000 ALTER TABLE `emergency_flow` DISABLE KEYS */;
INSERT INTO `emergency_flow` VALUES (1,'EMG001','U001',3,'考试焦虑','最近要期末考试了，感觉压力很大，晚上睡不好','{\"1\": \"考试焦虑\", \"2\": \"期末复习压力大，担心挂科\", \"3\": \"尝试过深呼吸但效果不明显\"}',1,'2026-02-08 14:15:00','2026-02-08 14:20:00',300,'2026-02-10 18:23:35','2026-02-10 18:23:45'),(2,'EMG002','U002',3,'情绪低落','最近和室友关系紧张，感觉特别孤独','{\"1\": \"情绪低落\", \"2\": \"宿舍矛盾导致心情不好\", \"3\": \"想找人说说话但不知道找谁\"}',1,'2026-02-09 21:05:00','2026-02-09 21:10:00',300,'2026-02-10 18:23:35','2026-02-10 18:23:45'),(3,'EMG003','U001',1,'焦虑',NULL,NULL,0,'2026-02-10 14:00:00',NULL,NULL,'2026-02-10 18:23:35','2026-02-10 18:23:45'),(4,'EMG_1770719978376_a7ec8a10','U001',1,NULL,NULL,NULL,0,'2026-02-10 18:39:38',NULL,NULL,'2026-02-10 18:39:38','2026-02-10 18:39:38');
/*!40000 ALTER TABLE `emergency_flow` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `micro_exercise`
--

DROP TABLE IF EXISTS `micro_exercise`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `micro_exercise` (
  `exercise_id` bigint NOT NULL AUTO_INCREMENT,
  `exercise_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '练习类型：mindfulness/breathing/cognitive',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '练习标题',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '练习描述',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '练习内容',
  `estimated_minutes` int DEFAULT '5' COMMENT '预计时长(分钟)',
  `suitable_scenes` json DEFAULT NULL COMMENT '适用场景',
  `suitable_moods` json DEFAULT NULL COMMENT '适用情绪',
  `difficulty_level` int DEFAULT '1' COMMENT '难度等级：1-5',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `completed_count` int DEFAULT '0' COMMENT '完成次数',
  `is_recommended` tinyint DEFAULT '0' COMMENT '是否推荐',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`exercise_id`),
  KEY `idx_exercise_type` (`exercise_type`),
  KEY `idx_difficulty` (`difficulty_level`),
  KEY `idx_recommended` (`is_recommended`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='微练习表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `micro_exercise`
--

LOCK TABLES `micro_exercise` WRITE;
/*!40000 ALTER TABLE `micro_exercise` DISABLE KEYS */;
INSERT INTO `micro_exercise` VALUES (1,'cognitive','识别\"灾难化\"思维','当遇到挫折时，我们容易把后果想象得非常严重','1. 回想一件让你焦虑的事\r\n2. 问自己：这件事最坏的结果是什么？\r\n3. 评估：这个结果发生的概率有多高？\r\n4. 思考：即使最坏情况发生，我能应对吗？\r\n5. 写下更现实的评估结果',5,NULL,'[\"anxiety\", \"stress\"]',1,0,0,0,'2026-02-09 12:40:04'),(2,'breathing','1分钟深呼吸放松','快速缓解焦虑的呼吸练习','1. 找个安静的地方坐下\r\n2. 闭上眼睛，深吸气4秒\r\n3. 屏住呼吸7秒\r\n4. 缓慢呼气8秒\r\n5. 重复5次',2,NULL,'[\"anxiety\", \"anger\", \"stress\"]',1,0,0,0,'2026-02-09 12:40:04'),(3,'mindfulness','正念观察练习','培养当下觉察能力的练习','1. 选择一个小物件（如笔、杯子）\r\n2. 花2分钟仔细观察它\r\n3. 注意它的颜色、形状、质地\r\n4. 感受它在手中的感觉\r\n5. 把注意力完全放在这个观察上',5,NULL,'[\"confusion\", \"restlessness\"]',1,0,0,0,'2026-02-09 12:40:04'),(4,'breathing','4-7-8呼吸法','快速缓解焦虑的神奇呼吸法','1. 找个舒适的位置坐下或躺下\r\n2. 用舌头抵住上颚，保持在整个练习中\r\n3. 完全用嘴呼气，发出\"呼\"的声音\r\n4. 闭嘴，用鼻子吸气，心中默数4秒\r\n5. 屏住呼吸，心中默数7秒\r\n6. 用嘴完全呼气，心中默数8秒\r\n7. 重复这个循环4次',3,'[\"睡前\", \"考试前\", \"紧张时\"]','[\"anxiety\", \"stress\", \"insomnia\"]',2,85,230,1,'2026-02-10 18:06:15'),(5,'mindfulness','身体扫描冥想','放松身体，平静心灵的练习','1. 平躺或舒服地坐着\r\n2. 从脚趾开始，把注意力带到脚趾\r\n3. 注意脚趾的感觉（温度、触感等）\r\n4. 然后缓慢地将注意力移动到脚背、脚踝\r\n5. 依次向上扫描：小腿、膝盖、大腿\r\n6. 继续扫描腹部、胸部、背部\r\n7. 最后到手指、手臂、肩膀、颈部、头部\r\n8. 感受整个身体的存在感',8,'[\"睡前\", \"休息时\", \"身体紧张时\"]','[\"tension\", \"fatigue\", \"restlessness\"]',3,120,180,1,'2026-02-10 18:06:15'),(6,'cognitive','思维重构练习','改变负面思维模式','1. 记录一个让你困扰的自动想法\r\n2. 评估这个想法的证据（支持/反对的证据）\r\n3. 思考其他可能的解释\r\n4. 想象如果是朋友遇到这个情况，你会怎么说\r\n5. 写下更平衡、更现实的想法\r\n6. 评估重构后的情绪变化',10,'[\"情绪低落时\", \"自我怀疑时\", \"遇到挫折时\"]','[\"depression\", \"self_doubt\", \"frustration\"]',4,65,95,0,'2026-02-10 18:06:15');
/*!40000 ALTER TABLE `micro_exercise` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mood_record`
--

DROP TABLE IF EXISTS `mood_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mood_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `record_date` date NOT NULL COMMENT '记录日期',
  `record_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  `mood_score` int NOT NULL COMMENT '心情分数：1-5分',
  `mood_label` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '心情标签：糟糕/低落/平淡/不错/超棒',
  `mood_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '心情记录',
  `trigger_event` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '触发事件',
  `location` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '记录位置',
  `is_offline` tinyint DEFAULT '0' COMMENT '是否离线记录：0-在线，1-离线',
  `is_synced` tinyint DEFAULT '1' COMMENT '是否已同步：0-未同步，1-已同步',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`),
  KEY `idx_user_date` (`user_id`,`record_date`),
  KEY `idx_mood_score` (`mood_score`),
  KEY `idx_offline_status` (`is_offline`,`is_synced`),
  KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='情绪日记表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mood_record`
--

LOCK TABLES `mood_record` WRITE;
/*!40000 ALTER TABLE `mood_record` DISABLE KEYS */;
INSERT INTO `mood_record` VALUES (1,'U001','2026-02-08','2026-02-10 18:06:15',3,'糟糕','今天考试没考好，感觉很沮丧','考试失利','图书馆',0,1,'2026-02-10 18:06:15'),(2,'U001','2026-02-09','2026-02-10 18:06:15',4,'低落','和同学讨论问题时意见不合，有点不开心','小组讨论矛盾','教学楼',0,1,'2026-02-10 18:06:15'),(3,'U002','2026-02-08','2026-02-10 18:06:15',2,'糟糕','室友晚上很吵，影响休息，心情很差','室友矛盾','宿舍',0,1,'2026-02-10 18:06:15'),(4,'U002','2026-02-09','2026-02-10 18:06:15',3,'糟糕','论文进展缓慢，压力很大','学业压力','自习室',0,1,'2026-02-10 18:06:15'),(5,'U003','2026-02-08','2026-02-10 18:06:15',5,'超棒','今天小组展示很成功，得到了老师的表扬','展示成功','教室',0,1,'2026-02-10 18:06:15'),(6,'U003','2026-02-09','2026-02-10 18:06:15',4,'不错','和朋友一起吃饭聊天，心情不错','社交活动','食堂',0,1,'2026-02-10 18:06:15');
/*!40000 ALTER TABLE `mood_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `resource_card`
--

DROP TABLE IF EXISTS `resource_card`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resource_card` (
  `card_id` bigint NOT NULL AUTO_INCREMENT,
  `resource_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源类型：study_room/lecture/career/psychology',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源标题',
  `subtitle` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '副标题',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '详细描述',
  `location_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '位置名称',
  `location_lat` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `location_lng` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `distance` int DEFAULT NULL COMMENT '距离(米)',
  `opening_hours` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开放时间',
  `contact_info` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系方式',
  `tags` json DEFAULT NULL COMMENT '标签数组',
  `badges` json DEFAULT NULL COMMENT '徽章数组',
  `action_buttons` json DEFAULT NULL COMMENT '操作按钮',
  `is_hot` tinyint DEFAULT '0' COMMENT '是否热门',
  `is_available` tinyint DEFAULT '1' COMMENT '是否可用',
  `view_count` int DEFAULT '0' COMMENT '查看次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`card_id`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_location` (`location_lat`,`location_lng`),
  KEY `idx_is_hot` (`is_hot`),
  FULLTEXT KEY `ft_title_desc` (`title`,`description`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源卡片表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `resource_card`
--

LOCK TABLES `resource_card` WRITE;
/*!40000 ALTER TABLE `resource_card` DISABLE KEYS */;
INSERT INTO `resource_card` VALUES (1,'study_room','A栋教学楼301','32座自习室','安静的自习环境，配备电源插座和WiFi','A栋教学楼3楼',NULL,NULL,NULL,'08:00-22:30',NULL,'\"[\\\"自习室\\\", \\\"教学楼\\\", \\\"安静\\\"]\"','\"[\\\"32座\\\", \\\"电源\\\", \\\"WiFi\\\"]\"',NULL,0,1,1,'2026-02-09 12:40:04','2026-02-09 12:40:04'),(2,'study_room','图书馆3层西区','开放学习区','开放式学习空间，适合小组讨论','图书馆3层',NULL,NULL,NULL,'07:00-23:00',NULL,'[\"图书馆\", \"开放区\", \"讨论\"]','[\"开放区\", \"可讨论\", \"宽敞\"]',NULL,0,1,0,'2026-02-09 12:40:04','2026-02-09 12:40:04'),(3,'lecture','互联网大厂秋招宣讲','计算机及设计类专场','腾讯、阿里等大厂HR现场宣讲，接收简历，有直通卡机会','活动中心2号厅',NULL,NULL,NULL,'19:00-21:00',NULL,'[\"招聘\", \"宣讲\", \"互联网\"]','[\"接收简历\", \"直通卡\", \"现场面试\"]',NULL,0,1,0,'2026-02-09 12:40:04','2026-02-09 12:40:04'),(4,'psychology','心理咨询中心','专业心理支持','提供一对一心理咨询、团体辅导、心理测评等服务','心理健康中心',NULL,NULL,NULL,'周一至周五 9:00-17:00',NULL,'[\"心理\", \"咨询\", \"支持\"]','[\"专业\", \"保密\", \"免费\"]',NULL,0,1,0,'2026-02-09 12:40:04','2026-02-09 12:40:04'),(5,'psychology','24小时心理援助热线','随时可拨打的求助电话','提供7×24小时专业心理咨询服务，当你感到焦虑、抑郁或需要倾诉时，随时可以拨打','校园心理健康中心',39.904200,116.407400,600,'24小时','电话：400-123-4567','\"[\\\"心理援助\\\", \\\"电话咨询\\\", \\\"紧急支持\\\"]\"','\"[\\\"24小时\\\", \\\"专业\\\", \\\"保密\\\"]\"','\"[{\\\"text\\\": \\\"立即拨打\\\", \\\"type\\\": \\\"emergency\\\", \\\"phone\\\": \\\"4001234567\\\", \\\"action\\\": \\\"call\\\"}]\"',1,1,451,'2026-02-10 18:06:15','2026-02-10 18:06:15'),(6,'career','校园招聘信息网','最新实习和工作机会','汇集各大企业校园招聘信息，提供简历指导、面试技巧和职业规划服务','就业指导中心',39.905000,116.408000,800,'周一至周五 9:00-17:00','网站：career.university.edu','\"[\\\"就业\\\", \\\"招聘\\\", \\\"实习\\\", \\\"职业规划\\\"]\"','\"[\\\"官方\\\", \\\"全面\\\", \\\"免费\\\"]\"','\"[{\\\"url\\\": \\\"https://career.university.edu\\\", \\\"text\\\": \\\"访问网站\\\", \\\"type\\\": \\\"primary\\\", \\\"action\\\": \\\"link\\\"}]\"',1,1,321,'2026-02-10 18:06:15','2026-02-10 18:06:15'),(7,'lecture','情绪管理工作坊','学会与情绪相处','本周五下午的情绪管理工作坊，教你识别和管理情绪的技巧','学生活动中心',39.903800,116.406500,700,'周五 14:00-16:00','报名：学生处网站','\"[\\\"工作坊\\\", \\\"情绪管理\\\", \\\"心理成长\\\"]\"','\"[\\\"互动\\\", \\\"实用\\\", \\\"免费\\\"]\"','\"[{\\\"url\\\": \\\"/register/workshop\\\", \\\"text\\\": \\\"立即报名\\\", \\\"type\\\": \\\"primary\\\", \\\"action\\\": \\\"register\\\"}]\"',1,1,281,'2026-02-10 18:06:15','2026-02-10 18:06:15');
/*!40000 ALTER TABLE `resource_card` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `scene_rule`
--

DROP TABLE IF EXISTS `scene_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `scene_rule` (
  `rule_id` int NOT NULL AUTO_INCREMENT,
  `scene_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '场景代码',
  `scene_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '场景名称',
  `keywords` json DEFAULT NULL COMMENT '触发关键词',
  `priority` int DEFAULT '1' COMMENT '优先级',
  `prompt_template` text COLLATE utf8mb4_unicode_ci COMMENT 'Prompt模板',
  `emotion_mapping` json DEFAULT NULL COMMENT '情绪映射',
  `response_template` json DEFAULT NULL COMMENT '响应模板',
  `is_active` tinyint DEFAULT '1' COMMENT '是否启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`rule_id`),
  KEY `idx_scene_code` (`scene_code`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `scene_rule`
--

LOCK TABLES `scene_rule` WRITE;
/*!40000 ALTER TABLE `scene_rule` DISABLE KEYS */;
INSERT INTO `scene_rule` VALUES (1,'exam_stress','考试压力','[\"考试\", \"期末\", \"挂科\", \"复习\", \"考题\", \"成绩\", \"焦虑\"]',1,'你是一名大学心理辅导员，用户正面临考试压力。请提供：1. 共情理解 2. 实用备考建议 3. 减压技巧。避免空洞安慰，给出具体可操作的建议。',NULL,NULL,1,'2026-02-09 12:40:04'),(2,'group_conflict','小组冲突','[\"小组\", \"队友\", \"合作\", \"分工\", \"矛盾\", \"冲突\", \"不负责任\"]',1,'用户遇到小组合作问题。请帮助分析：1. 沟通问题根源 2. 提供解决策略 3. 情绪调节方法。注重实际解决方案。',NULL,NULL,1,'2026-02-09 12:40:04'),(3,'career_anxiety','求职焦虑','[\"工作\", \"简历\", \"面试\", \"招聘\", \"实习\", \"未来\", \"迷茫\"]',1,'用户对求职感到焦虑。请提供：1. 职业规划思路 2. 简历面试技巧 3. 压力管理方法。结合校园资源给出建议。',NULL,NULL,1,'2026-02-09 12:40:04'),(4,'relationship_issue','人际关系','[\"朋友\", \"室友\", \"吵架\", \"矛盾\", \"孤独\", \"不合群\"]',1,'用户遇到人际关系问题。请帮助：1. 理解双方立场 2. 沟通技巧指导 3. 自我调节方法。保持中立客观。',NULL,NULL,1,'2026-02-09 12:40:04'),(5,'sleep_issue','睡眠问题','[\"失眠\", \"睡不着\", \"熬夜\", \"睡眠质量\", \"做梦\"]',2,'用户遇到睡眠问题。请提供：1. 睡眠卫生建议 2. 放松技巧 3. 何时需要专业帮助。避免药物建议，强调行为调整。','{\"insomnia\": \"焦虑\", \"nightmare\": \"恐惧\", \"sleep_quality\": \"疲劳\"}','{\"greeting\": \"我理解睡眠问题的困扰\", \"resource\": \"心理咨询中心\", \"suggestion\": [\"建立固定作息\", \"创造舒适睡眠环境\", \"睡前放松练习\"]}',1,'2026-02-10 18:06:15'),(6,'loneliness','孤独感','[\"孤独\", \"一个人\", \"没朋友\", \"寂寞\", \"不合群\"]',2,'用户感到孤独。请提供：1. 理解孤独感的普遍性 2. 社交建议 3. 自我陪伴的方法。避免强行社交建议，尊重个人选择。','{\"isolation\": \"抑郁\", \"friendless\": \"自卑\", \"loneliness\": \"低落\"}','{\"greeting\": \"感到孤独是很多人都会有的体验\", \"resource\": \"学生社团\", \"suggestion\": [\"参加兴趣小组\", \"主动与人交流\", \"享受独处时光\"]}',1,'2026-02-10 18:06:15'),(7,'time_management','时间管理','[\"拖延\", \"时间不够\", \"效率低\", \"计划\", \"deadline\"]',3,'用户面临时间管理问题。请提供：1. 时间管理技巧 2. 拖延应对策略 3. 压力管理。给出具体可操作的方法。','{\"busy\": \"压力\", \"inefficient\": \"挫败\", \"procrastination\": \"焦虑\"}','{\"greeting\": \"时间管理是现代人的重要课题\", \"resource\": \"学习技巧工作坊\", \"suggestion\": [\"番茄工作法\", \"任务优先级排序\", \"合理休息\"]}',1,'2026-02-10 18:06:15');
/*!40000 ALTER TABLE `scene_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_info`
--

DROP TABLE IF EXISTS `user_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_info` (
  `user_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID（设备ID生成）',
  `device_id` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备标识',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '小情绪' COMMENT '用户昵称',
  `avatar_url` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `register_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `last_login` datetime DEFAULT NULL COMMENT '最后登录时间',
  `emotion_score_avg` decimal(4,2) DEFAULT '0.00' COMMENT '情绪平均分(0-10)',
  `current_mood` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'neutral' COMMENT '当前情绪状态',
  `stress_level` int DEFAULT '0' COMMENT '压力等级(0-10)',
  `last_emergency_time` datetime DEFAULT NULL COMMENT '上次使用急救时间',
  `status` tinyint DEFAULT '1' COMMENT '状态：1-正常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `device_id` (`device_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_last_login` (`last_login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_info`
--

LOCK TABLES `user_info` WRITE;
/*!40000 ALTER TABLE `user_info` DISABLE KEYS */;
INSERT INTO `user_info` VALUES ('demo_user_001','device_001','小情绪同学',NULL,'2026-02-09 12:40:04',NULL,0.00,'neutral',0,NULL,1,'2026-02-09 12:40:04','2026-02-09 12:40:04'),('demo_user_002','device_002','阳光学子',NULL,'2026-02-09 12:40:04',NULL,0.00,'neutral',0,NULL,1,'2026-02-09 12:40:04','2026-02-09 12:40:04'),('demo_user_003','device_003','奋斗青年',NULL,'2026-02-09 12:40:04',NULL,0.00,'neutral',0,NULL,1,'2026-02-09 12:40:04','2026-02-09 12:40:04');
/*!40000 ALTER TABLE `user_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'campus_emotional'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-02-10 18:50:47
