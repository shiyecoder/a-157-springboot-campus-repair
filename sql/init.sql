/* ============================================================
   基于AI的校园智能报修系统 - 数据库初始化脚本
   说明：包含全部建表语句以及大量真实分布的测试数据
   字符集：utf8mb4
   时间分布：最近 60 天均匀分布，避免集中在同一天
   ============================================================ */

DROP DATABASE IF EXISTS ai_repair;
CREATE DATABASE ai_repair DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_repair;

/* ---------- 1. 用户表 ---------- */
CREATE TABLE sys_user (
  id            BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  username      VARCHAR(50)  NOT NULL UNIQUE COMMENT '账号(学号/工号)',
  password      VARCHAR(120) NOT NULL COMMENT 'BCrypt密码',
  real_name     VARCHAR(50)  NOT NULL COMMENT '姓名',
  phone         VARCHAR(20)            COMMENT '手机',
  email         VARCHAR(80)            COMMENT '邮箱',
  avatar        VARCHAR(255)           COMMENT '头像路径',
  gender        TINYINT      DEFAULT 0 COMMENT '0未知 1男 2女',
  class_name    VARCHAR(50)            COMMENT '班级(学生)',
  dorm          VARCHAR(50)            COMMENT '宿舍(学生)',
  status        TINYINT      DEFAULT 1 COMMENT '0禁用 1启用',
  remark        VARCHAR(255)           COMMENT '备注',
  create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表';

/* ---------- 2. 角色表 ---------- */
CREATE TABLE sys_role (
  id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
  role_name   VARCHAR(50) NOT NULL COMMENT '角色名',
  role_code   VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
  sort        INT         DEFAULT 0,
  status      TINYINT     DEFAULT 1,
  remark      VARCHAR(255),
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP
) COMMENT='角色表';

/* ---------- 3. 菜单表 ---------- */
CREATE TABLE sys_menu (
  id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
  parent_id   BIGINT      DEFAULT 0,
  menu_name   VARCHAR(50) NOT NULL,
  menu_type   CHAR(1)     COMMENT 'M目录 C菜单 F按钮',
  path        VARCHAR(200),
  component   VARCHAR(200),
  perms       VARCHAR(100) COMMENT '权限标识',
  icon        VARCHAR(50),
  sort        INT         DEFAULT 0,
  visible     TINYINT     DEFAULT 1 COMMENT '0隐藏 1显示',
  status      TINYINT     DEFAULT 1,
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP
) COMMENT='菜单表';

CREATE TABLE sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

/* ---------- 日志表 ---------- */
CREATE TABLE sys_login_log (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(50),
  ip          VARCHAR(50),
  ua          VARCHAR(255),
  status      TINYINT COMMENT '1成功 0失败',
  msg         VARCHAR(255),
  login_time  DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='登录日志';

CREATE TABLE sys_oper_log (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(50),
  module      VARCHAR(50),
  action      VARCHAR(50),
  url         VARCHAR(255),
  method      VARCHAR(10),
  params      TEXT,
  cost_ms     INT,
  oper_time   DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='操作日志';

/* ---------- 业务表 ---------- */
CREATE TABLE biz_building (
  id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
  code        VARCHAR(20) NOT NULL UNIQUE,
  name        VARCHAR(80) NOT NULL,
  area        VARCHAR(50) COMMENT '校区/区域',
  floors      INT         DEFAULT 6 COMMENT '楼层数',
  contact     VARCHAR(50)            COMMENT '负责人',
  phone       VARCHAR(20)            COMMENT '联系电话',
  longitude   DECIMAL(10,6),
  latitude    DECIMAL(10,6),
  remark      VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='楼宇表';

CREATE TABLE biz_fault_type (
  id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
  parent_id   BIGINT      DEFAULT 0,
  name        VARCHAR(50) NOT NULL,
  code        VARCHAR(50),
  description VARCHAR(255) COMMENT '描述/处理说明',
  sort        INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='故障类型';

CREATE TABLE biz_worker (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id       BIGINT NOT NULL UNIQUE COMMENT '关联用户',
  skills        VARCHAR(255) COMMENT '技能标签,逗号分隔',
  area          VARCHAR(50)  COMMENT '负责区域',
  max_load      INT DEFAULT 5 COMMENT '最大并发任务',
  cur_load      INT DEFAULT 0 COMMENT '当前任务数',
  rating        DECIMAL(3,2) DEFAULT 5.00,
  finish_count  INT DEFAULT 0,
  create_time   DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='维修员档案';

CREATE TABLE biz_repair_order (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no        VARCHAR(32) NOT NULL UNIQUE,
  title           VARCHAR(120) NOT NULL,
  building_id     BIGINT,
  room            VARCHAR(50),
  fault_type_id   BIGINT,
  description     TEXT,
  urgency         TINYINT DEFAULT 1 COMMENT '1普通 2紧急 3非常紧急',
  status          TINYINT DEFAULT 0 COMMENT '0待派单 1已派单 2维修中 3已完成 4已评价 5已取消',
  user_id         BIGINT  COMMENT '报修人',
  worker_id       BIGINT  COMMENT '维修员',
  ai_recognized   VARCHAR(120) COMMENT 'AI识别结果',
  assign_time     DATETIME,
  finish_time     DATETIME,
  create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='报修工单';

CREATE TABLE biz_repair_image (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id  BIGINT NOT NULL,
  url       VARCHAR(255) NOT NULL,
  type      TINYINT DEFAULT 0 COMMENT '0报修图 1维修前 2维修后',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='工单图片';

CREATE TABLE biz_repair_record (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id     BIGINT NOT NULL,
  worker_id    BIGINT,
  process      TEXT COMMENT '维修过程',
  material     VARCHAR(255) COMMENT '维修材料',
  cost_minutes INT,
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='维修过程';

CREATE TABLE biz_evaluation (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id    BIGINT NOT NULL UNIQUE,
  user_id     BIGINT,
  worker_id   BIGINT,
  score       INT     COMMENT '1-5星',
  tags        VARCHAR(255) COMMENT '标签',
  content     VARCHAR(500),
  visible     TINYINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='评价';

CREATE TABLE biz_notice (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  title        VARCHAR(120) NOT NULL,
  content      TEXT,
  publisher    VARCHAR(50),
  type         TINYINT DEFAULT 1 COMMENT '1通知 2公告 3警示',
  status       TINYINT DEFAULT 1,
  publish_time DATETIME,
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='公告';

CREATE TABLE biz_ai_log (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  api_type     VARCHAR(50) COMMENT 'IMAGE / NLP',
  user_id      BIGINT,
  request_msg  TEXT,
  response_msg TEXT,
  success      TINYINT,
  cost_ms      INT,
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='AI调用日志';

/* ============================================================
   初始化数据
   ============================================================ */

/* 角色 */
INSERT INTO sys_role(id,role_name,role_code,sort,remark,create_time) VALUES
(1,'系统管理员','admin',1,'拥有所有权限','2026-03-08 10:00:00'),
(2,'维修工','worker',2,'接单维修','2026-03-08 10:00:00'),
(3,'学生','student',3,'报修申请','2026-03-08 10:00:00'),
(4,'教师','teacher',4,'报修申请','2026-03-08 10:00:00');

/* 菜单（含按钮） visible=0 隐藏 */
INSERT INTO sys_menu(id,parent_id,menu_name,menu_type,path,component,perms,icon,sort,visible) VALUES
(1,0,'数据看板','C','/dashboard','dashboard/index','dashboard:view','DataAnalysis',1,1),
(2,0,'报修中心','M','/repair',NULL,NULL,'Tools',2,1),
(21,2,'我的报修','C','/repair/my','repair/my','repair:my','Document',1,1),
(22,2,'提交报修','C','/repair/apply','repair/apply','repair:apply','Edit',2,1),
(23,2,'工单管理','C','/repair/manage','repair/manage','repair:manage','List',3,1),
(24,2,'我的工单','C','/repair/worker','repair/worker','repair:worker','Tickets',4,1),
(25,2,'维修历史','C','/repair/history','repair/history','repair:history','Clock',5,1),
(3,0,'基础数据','M','/base',NULL,NULL,'Coin',3,1),
(31,3,'楼宇管理','C','/base/building','base/building','base:building','OfficeBuilding',1,1),
(32,3,'故障类型','C','/base/fault','base/fault','base:fault','Warning',2,1),
(33,3,'维修员管理','C','/base/worker','base/worker','base:worker','User',3,1),
(35,3,'评价管理','C','/base/eval','base/eval','base:eval','Star',5,1),
(6,0,'信息中心','M','/info',NULL,NULL,'Bell',4,1),
(34,6,'公告通知','C','/base/notice','base/notice','base:notice','Bell',1,1),
(4,0,'系统管理','M','/system',NULL,NULL,'Setting',9,1),
(41,4,'用户管理','C','/system/user','system/user','sys:user','User',1,1),
(42,4,'角色管理','C','/system/role','system/role','sys:role','UserFilled',2,1),
(43,4,'菜单管理','C','/system/menu','system/menu','sys:menu','Menu',3,0),
(44,4,'登录日志','C','/system/login-log','system/loginLog','sys:loginlog','Monitor',4,1),
(45,4,'操作日志','C','/system/oper-log','system/operLog','sys:operlog','Document',5,1),
(46,4,'AI调用日志','C','/system/ai-log','system/aiLog','sys:ailog','MagicStick',6,1),
(5,0,'个人中心','C','/profile','profile/index','profile:view','User',99,0);

/* 角色-菜单重新分配 */
/* admin：看板 / 报修中心(工单管理) / 基础数据全部 / 信息中心 / 系统管理全部 / 个人中心 */
INSERT INTO sys_role_menu(role_id,menu_id) VALUES
(1,1),(1,2),(1,23),(1,3),(1,31),(1,32),(1,33),(1,35),(1,6),(1,34),
(1,4),(1,41),(1,42),(1,43),(1,44),(1,45),(1,46),(1,5);
/* worker：看板 / 报修中心(我的工单+维修历史) / 信息中心 / 个人中心 */
INSERT INTO sys_role_menu(role_id,menu_id) VALUES
(2,1),(2,2),(2,24),(2,25),(2,6),(2,34),(2,5);
/* student：看板 / 报修中心(我的报修+提交报修) / 信息中心 / 个人中心 */
INSERT INTO sys_role_menu(role_id,menu_id) VALUES
(3,1),(3,2),(3,21),(3,22),(3,6),(3,34),(3,5);
/* teacher：与学生同菜单 */
INSERT INTO sys_role_menu(role_id,menu_id) VALUES
(4,1),(4,2),(4,21),(4,22),(4,6),(4,34),(4,5);

/* 用户：密码全部 123456，BCrypt */
/* $2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2 = "123456" */
INSERT INTO sys_user(id,username,password,real_name,phone,gender,status,create_time) VALUES
(1,'admin','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','超级管理员','13800000000',1,1,'2026-03-08 09:00:00'),
(2,'worker01','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','王大锤','13900000001',1,1,'2026-03-09 10:12:00'),
(3,'worker02','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','李建国','13900000002',1,1,'2026-03-10 11:30:00'),
(4,'worker03','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','赵铁柱','13900000003',1,1,'2026-03-12 14:00:00'),
(5,'worker04','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','周师傅','13900000004',1,1,'2026-03-15 09:30:00'),
(10,'2024001','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','张同学','13700000001',1,1,'2026-03-15 09:00:00'),
(11,'2024002','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','李同学','13700000002',2,1,'2026-03-18 10:20:00'),
(12,'2024003','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','王同学','13700000003',1,1,'2026-03-20 11:00:00'),
(13,'2024004','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','陈同学','13700000004',2,1,'2026-03-22 14:30:00'),
(14,'2024005','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','刘同学','13700000005',1,1,'2026-03-25 16:10:00'),
(15,'2024006','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','孙同学','13700000006',2,1,'2026-03-28 10:00:00'),
(16,'2024007','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','吴同学','13700000007',1,1,'2026-04-01 11:00:00'),
(17,'2024008','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','郑同学','13700000008',2,1,'2026-04-05 14:15:00'),
(18,'2024009','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','钱同学','13700000009',1,1,'2026-04-08 09:30:00'),
(19,'2024010','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','周同学','13700000010',2,1,'2026-04-12 15:00:00'),
(20,'teacher01','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','马老师','13600000001',1,1,'2026-03-11 09:00:00'),
(21,'teacher02','$2a$10$/yUhv1ed5W2vep6K.3NTO.TdncNTI8.9MqtR.5NUvanXIMwXicDy2','黄老师','13600000002',2,1,'2026-03-19 10:00:00');

UPDATE sys_user SET class_name='计科2401',dorm='1栋101' WHERE id=10;
UPDATE sys_user SET class_name='计科2401',dorm='1栋102' WHERE id=11;
UPDATE sys_user SET class_name='软工2402',dorm='2栋203' WHERE id=12;
UPDATE sys_user SET class_name='软工2402',dorm='2栋204' WHERE id=13;
UPDATE sys_user SET class_name='电信2401',dorm='3栋301' WHERE id=14;
UPDATE sys_user SET class_name='电信2401',dorm='3栋302' WHERE id=15;
UPDATE sys_user SET class_name='机械2401',dorm='4栋401' WHERE id=16;
UPDATE sys_user SET class_name='机械2401',dorm='4栋402' WHERE id=17;
UPDATE sys_user SET class_name='经管2401',dorm='5栋501' WHERE id=18;
UPDATE sys_user SET class_name='经管2401',dorm='5栋502' WHERE id=19;

/* 用户角色：teacher01/02 分配为教师角色(4)，学生为 3 */
INSERT INTO sys_user_role(user_id,role_id) VALUES
(1,1),(2,2),(3,2),(4,2),(5,2),
(10,3),(11,3),(12,3),(13,3),(14,3),(15,3),(16,3),(17,3),(18,3),(19,3),
(20,4),(21,4);

/* 补充邮箱 */
UPDATE sys_user SET email='admin@campus.edu.cn'    WHERE id=1;
UPDATE sys_user SET email='wdc@campus.edu.cn'      WHERE id=2;
UPDATE sys_user SET email='ljg@campus.edu.cn'      WHERE id=3;
UPDATE sys_user SET email='ztz@campus.edu.cn'      WHERE id=4;
UPDATE sys_user SET email='zhou@campus.edu.cn'     WHERE id=5;
UPDATE sys_user SET email='2024001@stu.campus.edu.cn' WHERE id=10;
UPDATE sys_user SET email='2024002@stu.campus.edu.cn' WHERE id=11;
UPDATE sys_user SET email='2024003@stu.campus.edu.cn' WHERE id=12;
UPDATE sys_user SET email='2024004@stu.campus.edu.cn' WHERE id=13;
UPDATE sys_user SET email='2024005@stu.campus.edu.cn' WHERE id=14;
UPDATE sys_user SET email='2024006@stu.campus.edu.cn' WHERE id=15;
UPDATE sys_user SET email='2024007@stu.campus.edu.cn' WHERE id=16;
UPDATE sys_user SET email='2024008@stu.campus.edu.cn' WHERE id=17;
UPDATE sys_user SET email='2024009@stu.campus.edu.cn' WHERE id=18;
UPDATE sys_user SET email='2024010@stu.campus.edu.cn' WHERE id=19;
UPDATE sys_user SET email='ma.teacher@campus.edu.cn'  WHERE id=20;
UPDATE sys_user SET email='huang.teacher@campus.edu.cn' WHERE id=21;

/* 楼宇 */
INSERT INTO biz_building(code,name,area,floors,contact,phone,longitude,latitude,create_time) VALUES
('A01','信息楼','南校区',8,'张管理','027-87650001',114.305,30.520,'2026-03-08'),
('A02','图书馆','南校区',6,'李馆长','027-87650002',114.306,30.521,'2026-03-08'),
('B01','1号宿舍楼','北校区',7,'王安全2','027-87650003',114.310,30.525,'2026-03-08'),
('B02','2号宿舍楼','北校区',7,'赵安全2','027-87650004',114.311,30.526,'2026-03-08'),
('B03','3号宿舍楼','北校区',7,'陈安全3','027-87650005',114.312,30.527,'2026-03-08'),
('C01','体育馆','南校区',3,'周主任','027-87650006',114.308,30.519,'2026-03-08'),
('C02','食堂','北校区',2,'孙经理','027-87650007',114.313,30.528,'2026-03-08'),
('D01','行政楼','南校区',5,'吴主任','027-87650008',114.304,30.522,'2026-03-08');

/* 故障类型 */
INSERT INTO biz_fault_type(id,parent_id,name,code,description,sort) VALUES
(1,0,'电气类','ELEC','电路、电器相关故障',1),
(2,0,'水暖类','WATER','上下水及供热设备',2),
(3,0,'家具类','FURN','桌、椅、床架等',3),
(4,0,'网络类','NET','有线网络与WiFi故障',4),
(5,0,'门窗类','DOOR','门锁、窗户玻璃问题',5),
(11,1,'灯具不亮','ELEC_LIGHT','灯管/灯泡/镜前灯不亮',1),
(12,1,'插座故障','ELEC_SOCKET','插座无电、松动、焦味',2),
(13,1,'空调故障','ELEC_AC','不制冷/漏水/噪音大',3),
(21,2,'水管漏水','WATER_PIPE','上下水管道渗漏',1),
(22,2,'马桶堵塞','WATER_TOILET','马桶不下水/返水',2),
(23,2,'热水器故障','WATER_HEATER','热水器不出热水',3),
(31,3,'桌椅损坏','FURN_CHAIR','教室/宿舍桌椅损坏',1),
(32,3,'床架损坏','FURN_BED','床板、床架松动',2),
(41,4,'网络断线','NET_BROKEN','无法连接网络',1),
(42,4,'信号弱','NET_WEAK','WiFi覆盖差、网速慢',2),
(51,5,'门锁损坏','DOOR_LOCK','门锁卡死/坏损',1),
(52,5,'窗户破损','DOOR_WIN','玻璃破裂/闭不严',2);

/* 维修员档案 */
INSERT INTO biz_worker(user_id,skills,area,max_load,cur_load,rating,finish_count,create_time) VALUES
(2,'电气,空调','南校区',5,1,4.85,42,'2026-03-09'),
(3,'水暖,门窗','北校区',5,2,4.70,38,'2026-03-10'),
(4,'网络,电气','南校区',6,0,4.92,55,'2026-03-12'),
(5,'家具,门窗','北校区',5,1,4.60,33,'2026-03-15');

/* 工单：分布在最近 60 天 */
INSERT INTO biz_repair_order(order_no,title,building_id,room,fault_type_id,description,urgency,status,user_id,worker_id,ai_recognized,assign_time,finish_time,create_time) VALUES
('R20260308001','宿舍灯不亮',3,'101',11,'宿舍主灯突然不亮，按开关无反应',2,4,10,2,'灯具','2026-03-08 11:00','2026-03-08 14:30','2026-03-08 10:30'),
('R20260310001','马桶堵塞',3,'102',22,'马桶冲水不下去',3,4,11,3,'马桶','2026-03-10 09:30','2026-03-10 11:00','2026-03-10 09:00'),
('R20260312001','空调不制冷',4,'203',13,'空调开机后只吹风不制冷',2,4,12,2,'空调','2026-03-12 14:00','2026-03-12 17:00','2026-03-12 13:30'),
('R20260315001','网络断线',1,'A201',41,'实验室所有电脑均无法上网',2,4,20,4,'网络设备','2026-03-15 10:00','2026-03-15 12:00','2026-03-15 09:30'),
('R20260318001','门锁坏了',3,'301',51,'门锁内部弹簧坏了',1,4,14,3,'门锁','2026-03-18 15:00','2026-03-18 17:00','2026-03-18 14:30'),
('R20260320001','水管漏水',4,'301',21,'卫生间水管漏水',3,4,15,3,'水管','2026-03-20 09:00','2026-03-20 11:30','2026-03-20 08:45'),
('R20260322001','插座没电',5,'401',12,'宿舍插座没电',1,4,16,2,'插座','2026-03-22 10:00','2026-03-22 11:00','2026-03-22 09:30'),
('R20260325001','床架松动',5,'402',32,'床架晃动严重',1,4,17,4,'床架','2026-03-25 14:00','2026-03-25 16:00','2026-03-25 13:30'),
('R20260328001','信号差',1,'A301',42,'教室WiFi信号很差',1,4,21,4,'网络','2026-03-28 10:00','2026-03-28 12:00','2026-03-28 09:30'),
('R20260401001','热水器不热',3,'201',23,'热水器只出冷水',2,4,18,3,'热水器','2026-04-01 11:00','2026-04-01 13:00','2026-04-01 10:30'),
('R20260405001','灯管闪烁',2,'B202',11,'图书馆灯管闪烁',1,4,10,2,'灯具','2026-04-05 14:00','2026-04-05 15:30','2026-04-05 13:30'),
('R20260408001','椅子坏了',1,'A102',31,'教室椅子腿断了',1,4,11,4,'椅子','2026-04-08 09:00','2026-04-08 10:00','2026-04-08 08:30'),
('R20260412001','窗户碎了',5,'501',52,'宿舍窗户玻璃碎了',2,4,18,4,'窗户','2026-04-12 15:00','2026-04-12 17:00','2026-04-12 14:30'),
('R20260415001','马桶漏水',3,'103',22,'马桶水箱漏水',2,4,12,3,'马桶','2026-04-15 09:00','2026-04-15 10:30','2026-04-15 08:30'),
('R20260418001','空调噪音大',4,'202',13,'空调外机噪音特别大',1,4,13,2,'空调','2026-04-18 14:00','2026-04-18 16:00','2026-04-18 13:30'),
('R20260422001','灯不亮',3,'202',11,'宿舍夜灯不亮',1,4,14,2,'灯具','2026-04-22 19:00','2026-04-22 20:00','2026-04-22 18:30'),
('R20260425001','门锁卡',3,'202',51,'门锁卡住打不开',2,4,15,3,'门锁','2026-04-25 10:00','2026-04-25 11:00','2026-04-25 09:30'),
('R20260428001','断网',1,'A301',41,'教学楼整层断网',3,4,20,4,'网络','2026-04-28 10:00','2026-04-28 11:30','2026-04-28 09:30'),
('R20260502001','水龙头滴水',5,'502',21,'水龙头关不紧',1,4,17,3,'水龙头','2026-05-02 08:00','2026-05-02 09:30','2026-05-02 07:30'),
('R20260505001','床架响',5,'401',32,'床架翻身就响',1,3,16,4,'床架','2026-05-05 14:00',NULL,'2026-05-05 13:30'),
('R20260508001','空调遥控失灵',4,'203',13,'遥控器按键失灵',1,3,12,2,'遥控器','2026-05-08 10:00',NULL,'2026-05-08 09:30'),
('R20260510001','插座有焦味',5,'402',12,'插座有焦糊味',3,2,17,2,'插座','2026-05-10 14:00',NULL,'2026-05-10 13:30'),
('R20260512001','灯泡烧了',3,'301',11,'宿舍灯泡烧了',1,2,14,4,'灯泡','2026-05-12 09:00',NULL,'2026-05-12 08:30'),
('R20260515001','网线松了',1,'A102',41,'教室网线接触不良',1,1,21,4,'网线','2026-05-15 10:00',NULL,'2026-05-15 09:30'),
('R20260518001','水压低',5,'501',21,'卫生间水压低',1,1,18,3,'水管','2026-05-18 08:00',NULL,'2026-05-18 07:30'),
('R20260520001','凳子坏',1,'A101',31,'教室凳子坏了',1,0,10,NULL,'凳子',NULL,NULL,'2026-05-20 09:00'),
('R20260522001','门关不上',3,'102',51,'宿舍门关不严',1,0,11,NULL,'门',NULL,NULL,'2026-05-22 10:00'),
('R20260525001','空调漏水',4,'202',13,'空调出风口漏水',2,0,13,NULL,'空调',NULL,NULL,'2026-05-25 14:00'),
('R20260528001','灯闪',2,'B201',11,'图书馆顶灯一直闪',1,0,10,NULL,'灯具',NULL,NULL,'2026-05-28 19:00'),
('R20260601001','马桶不冲水',3,'103',22,'按下冲水键无反应',2,0,12,NULL,'马桶',NULL,NULL,'2026-06-01 08:00'),
('R20260603001','窗户关不紧',5,'502',52,'窗户密封条坏了',1,0,17,NULL,'窗户',NULL,NULL,'2026-06-03 09:00'),
('R20260605001','信号弱',1,'A301',42,'WiFi信号一直很弱',1,0,21,NULL,'网络',NULL,NULL,'2026-06-05 10:00');

/* 评价 */
INSERT INTO biz_evaluation(order_id,user_id,worker_id,score,tags,content,create_time) VALUES
(1,10,2,5,'响应快,态度好','非常满意，师傅来得快','2026-03-08 15:00'),
(2,11,3,5,'态度好','解决很彻底','2026-03-10 11:30'),
(3,12,2,4,'技术好','空调修好了，感谢','2026-03-12 17:30'),
(4,20,4,5,'专业,响应快','网络维修很专业','2026-03-15 12:30'),
(5,14,3,4,'态度好','门锁换得不错','2026-03-18 17:30'),
(6,15,3,5,'响应快','水管修得快','2026-03-20 12:00'),
(7,16,2,5,'态度好','插座修好了','2026-03-22 11:30'),
(8,17,4,4,'技术好','床很稳了','2026-03-25 16:30'),
(9,21,4,5,'专业','信号变好了','2026-03-28 12:30'),
(10,18,3,5,'响应快','热水器恢复正常','2026-04-01 13:30'),
(11,10,2,5,'快','灯换好了','2026-04-05 16:00'),
(12,11,4,4,'好','椅子修好了','2026-04-08 10:30'),
(13,18,4,5,'快','窗户换得快','2026-04-12 17:30'),
(14,12,3,5,'专业','马桶不漏了','2026-04-15 11:00'),
(15,13,2,4,'认真','空调安静了','2026-04-18 16:30'),
(16,14,2,5,'快','灯亮了','2026-04-22 20:30'),
(17,15,3,5,'快','门锁好了','2026-04-25 11:30'),
(18,20,4,5,'专业','网络好了','2026-04-28 12:00'),
(19,17,3,5,'好','水龙头修好了','2026-05-02 10:00');

/* 公告 */
INSERT INTO biz_notice(title,content,publisher,type,status,publish_time,create_time) VALUES
('系统上线公告','基于AI的校园智能报修系统正式上线，欢迎使用！','超级管理员',2,1,'2026-03-08 10:00','2026-03-08 10:00'),
('维修响应时间调整','即日起紧急工单 30 分钟内响应','超级管理员',1,1,'2026-03-15 14:00','2026-03-15 14:00'),
('五一假期值班通知','五一期间维修员轮班值守，可正常报修','超级管理员',1,1,'2026-04-28 09:00','2026-04-28 09:00'),
('新增AI智能识别功能','支持上传图片自动识别故障类型','超级管理员',2,1,'2026-05-10 10:00','2026-05-10 10:00'),
('期末考试期间维修加急','期末期间宿舍报修将优先处理','超级管理员',3,1,'2026-06-01 09:00','2026-06-01 09:00');

/* AI 调用日志 */
INSERT INTO biz_ai_log(api_type,user_id,request_msg,response_msg,success,cost_ms,create_time) VALUES
('IMAGE',10,'上传灯具图片','灯具',1,320,'2026-03-08 10:25'),
('IMAGE',11,'上传马桶图片','马桶',1,280,'2026-03-10 08:55'),
('IMAGE',12,'上传空调图片','空调',1,350,'2026-03-12 13:25'),
('NLP',20,'实验室电脑都无法上网','网络设备',1,180,'2026-03-15 09:25'),
('IMAGE',14,'门锁图片','门锁',1,310,'2026-03-18 14:25'),
('IMAGE',15,'水管图片','水管',1,290,'2026-03-20 08:40'),
('IMAGE',16,'插座图片','插座',0,500,'2026-03-22 09:25'),
('IMAGE',17,'床架图片','床架',1,330,'2026-03-25 13:25'),
('NLP',21,'WiFi很差','网络',1,200,'2026-03-28 09:25'),
('IMAGE',18,'热水器图片','热水器',1,340,'2026-04-01 10:25'),
('IMAGE',10,'灯管图片','灯具',1,300,'2026-04-05 13:25'),
('IMAGE',11,'椅子图片','椅子',1,320,'2026-04-08 08:25'),
('IMAGE',18,'窗户图片','窗户',1,310,'2026-04-12 14:25'),
('IMAGE',12,'马桶图片','马桶',1,295,'2026-04-15 08:25'),
('IMAGE',13,'空调图片','空调',1,340,'2026-04-18 13:25'),
('IMAGE',14,'灯泡图片','灯具',1,310,'2026-04-22 18:25'),
('IMAGE',15,'门锁图片','门锁',1,285,'2026-04-25 09:25'),
('NLP',20,'整层断网','网络',1,210,'2026-04-28 09:25'),
('IMAGE',17,'水龙头图片','水龙头',1,300,'2026-05-02 07:25'),
('IMAGE',16,'床架图片','床架',1,320,'2026-05-05 13:25');

/* 登录日志 */
INSERT INTO sys_login_log(username,ip,ua,status,msg,login_time) VALUES
('admin','127.0.0.1','Chrome',1,'成功','2026-03-08 09:00'),
('admin','127.0.0.1','Chrome',1,'成功','2026-03-15 09:00'),
('worker01','192.168.1.10','Chrome',1,'成功','2026-03-10 08:00'),
('2024001','192.168.1.20','Chrome',1,'成功','2026-03-15 08:50'),
('2024002','192.168.1.21','Chrome',1,'成功','2026-03-18 10:10'),
('admin','127.0.0.1','Chrome',0,'密码错误','2026-04-01 09:00'),
('admin','127.0.0.1','Chrome',1,'成功','2026-04-01 09:01'),
('worker02','192.168.1.11','Chrome',1,'成功','2026-04-15 08:30'),
('2024010','192.168.1.30','Chrome',1,'成功','2026-04-22 18:20'),
('admin','127.0.0.1','Chrome',1,'成功','2026-05-01 09:00');

/* 操作日志 */
INSERT INTO sys_oper_log(username,module,action,url,method,params,cost_ms,oper_time) VALUES
('admin','用户管理','新增','/sys/user','POST','{"username":"2024010"}',45,'2026-04-12 14:00'),
('admin','角色管理','分配菜单','/sys/role/menu','PUT','{"roleId":2}',30,'2026-04-15 10:00'),
('worker02','工单','接单','/repair/accept','POST','{"orderId":2}',20,'2026-03-10 09:30'),
('admin','楼宇管理','新增','/biz/building','POST','{"code":"A03"}',38,'2026-04-20 11:00'),
('admin','故障类型','修改','/biz/fault','PUT','{"id":11}',25,'2026-05-01 09:30');

/* 工单图片 */
INSERT INTO biz_repair_image(order_id,url,type,create_time) VALUES
(1,'/uploads/demo/light.jpg',0,'2026-03-08 10:30'),
(2,'/uploads/demo/toilet.jpg',0,'2026-03-10 09:00'),
(3,'/uploads/demo/ac.jpg',0,'2026-03-12 13:30');

/* 维修过程 */
INSERT INTO biz_repair_record(order_id,worker_id,process,material,cost_minutes,create_time) VALUES
(1,2,'更换灯管','LED灯管*1',60,'2026-03-08 14:30'),
(2,3,'疏通马桶','疏通剂',45,'2026-03-10 11:00'),
(3,2,'清洗+加氟','制冷剂',180,'2026-03-12 17:00'),
(4,4,'更换路由器','路由器*1',120,'2026-03-15 12:00'),
(5,3,'更换门锁芯','锁芯*1',60,'2026-03-18 17:00');
