# 基于SpringBoot+Vue的校园智能报修系统的设计与实现

**项目编号** `A-157`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-157，基于SpringBoot+Vue的校园智能报修系统的设计与实现」。具体材料以回复为准。

## 项目简介

为管理员提供报修、Biz、仪表盘、用户、认证、角色等后台管理能力，保证基础数据可维护、业务记录可追溯。

以 16 张数据表承载业务实体，保证sys_user、sys_role、sys_menu、sys_user_role之间的关联关系在数据库层面有明确约束。

在部署上只依赖 JDK 运行环境与 MySQL，不引入 Redis、消息队列等中间件，保证在单机上可完整运行。

#### 适用角色

- **权限模型**　用户 ←→ 角色 ←→ 菜单（RBAC），登录后菜单按角色动态返回。
- 增删改角色，角色分配菜单（树形勾选）。

#### 核心功能

**注册登录**

- **字段**　学号、姓名、班级、宿舍、手机号、密码（BCrypt）。
- **登录页背景**　商业风渐变 + SVG 校园建筑剪影。

**报修申请**

- **字段**　报修标题、故障地点（楼宇+房间）、故障类型（一/二级分类）、详细描述、上传图片（多张）、紧急程度。
- **AI 图像识别**　上传图片后调用百度通用图像识别返回设备类型，自动填充故障类型。
- 提交后生成工单号，状态置为「待派单」。

**我的报修**

- **列表**　工单号、标题、类型、状态、提交时间、维修员、操作。
- **详情页**　流程时间轴（待派单→已派单→维修中→已完成→已评价）。

五星评分 + 文字评价 + 标签（响应快、态度好等）。

**工作台**

待接单列表（分页、可筛选区域/类型）。今日完成数 / 本月完成数 / 平均评分。

- **拒单**　填写理由，回退到「待派单」。

维修过程描述、维修材料、维修前/后图片上传、耗时。

AI 识别使用次数 & 准确率（双轴）。

**用户管理**

- **列表**　账号、姓名、角色、手机、状态、创建时间。
- **搜索**　账号、姓名、角色（下拉 180px）。

- **维修员档案**　技能标签、所属区域、最大并发任务数、当前负载。

**报修工单管理**

- 全量工单查看、强制派单、关闭、删除。
- **AI 智能派单**　Score = 0.4×距离 + 0.3×技能匹配 + 0.3×(1-当前任务/最大负载)。

楼宇编号、名称、坐标（用于距离计算）。

发布公告，学生/维修员端首页展示。

查看所有评价、屏蔽不当评价。

增删改菜单（目录/菜单/按钮三类），权限标识。

统一封装 BaiduAiService，含 access_token 缓存（30天）、失败兜底、调用日志入库。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　账号(学号/工号) / BCrypt密码 / 姓名 / 手机 / 邮箱 / 头像路径 / 0未知 1男 2女 / 班级(学生)。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/03.jpg)
[![校园报修工作台](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/04.jpg)

[![楼宇管理](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/05.jpg)
[![故障分类](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/06.jpg)

[![楼宇管理新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/07.jpg)
[![校园统一登录](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/08.jpg)

[![师生账号注册](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/76556a03ab461a61ffa8a176f7b9234a8b2a00a7/assets/project-details/a-157/09.jpg)

图片来自项目原始截图、演示视频截帧、本地运行截图（演示数据）。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-157」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
