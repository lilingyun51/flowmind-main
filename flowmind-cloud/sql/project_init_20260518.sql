-- =============================================
-- 交通信息化项目管理系统初始化SQL脚本
-- 完全基于你本地导出的数据，仅修正必要字段
-- 权限字符：单横杠（DigitProj-admin）
-- 执行时间：2026-05-18
-- =============================================

-- 1. 插入3个角色数据（保留单横杠权限字符）
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`, `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
(100, '信息化项目-厅主管', 'DigitProj-admin', 3, '1', 1, 1, '0', '0', 'admin', '2026-05-18 16:35:09', 'admin', '2026-05-18 17:31:18', '全省项目标准制定、流程审核、全域监管'),
(101, '信息化项目-建设单位', 'DigitProj-ConsUnit', 4, '1', 1, 1, '0', '0', 'admin', '2026-05-18 16:35:53', 'admin', '2026-05-18 17:32:24', '本单位项目申报、执行、月报填报'),
(102, '信息化项目-专家', 'DigitProj-Expert', 5, '1', 1, 1, '0', '0', 'admin', '2026-05-18 16:36:17', 'admin', '2026-05-18 17:33:10', '外部评审专家，参与技术论证与文档评审');

-- 2. 插入所有菜单数据（补充路由名称、组件路径和单横杠权限字符）
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
(2397, '交通信息化项目管理', 0, 0, '/traffic-project', '', '', 'TrafficProject', 1, 0, 'M', '0', '0', '', 'tree-table', 'admin', '2026-05-18 16:49:16', '', NULL, ''),
(2398, '项目立项管理', 2397, 1, '/approval', '', '', 'Approval', 1, 0, 'M', '0', '0', '', 'form', 'admin', '2026-05-18 16:50:49', '', NULL, ''),
(2399, '项目综合看板', 2398, 1, '/approval/board', 'approval/board/index', '', 'ApprovalBoard', 1, 0, 'C', '0', '0', 'DigitProj-admin:board:list', 'dashboard', 'admin', NOW(), '', NULL, ''),
(2400, '我的待办', 2398, 2, '/approval/todo', 'approval/todo/index', '', 'ApprovalTodo', 1, 0, 'C', '0', '0', 'DigitProj-admin:todo:list', 'message', 'admin', NOW(), '', NULL, ''),
(2401, '模板配置', 2398, 3, '/approval/template', 'approval/template/index', '', 'ApprovalTemplate', 1, 0, 'C', '0', '0', 'DigitProj-admin:template:list,add,edit,delete,export', 'edit', 'admin', NOW(), '', NULL, ''),
(2402, '统计分析', 2398, 4, '/approval/statistics', 'approval/statistics/index', '', 'ApprovalStatistics', 1, 0, 'C', '0', '0', 'DigitProj-admin:statistics:list,export', 'chart', 'admin', NOW(), '', NULL, ''),
(2403, '我的项目库', 2398, 5, '/approval/myproject', 'approval/myproject/index', '', 'ApprovalMyProject', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:myproject:list,view', 'list', 'admin', NOW(), '', NULL, ''),
(2404, '项目申报', 2398, 6, '/approval/apply', 'approval/apply/index', '', 'ApprovalApply', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:apply:list,add,edit,submit', 'add', 'admin', NOW(), '', NULL, ''),
(2405, '我的提醒', 2398, 7, '/approval/notice', 'approval/notice/index', '', 'ApprovalNotice', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:notice:list,read', 'bell', 'admin', NOW(), '', NULL, ''),
(2406, '资料中心', 2398, 8, '/approval/document', 'approval/document/index', '', 'ApprovalDocument', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:document:list,upload,download,delete', 'folder', 'admin', NOW(), '', NULL, ''),
(2407, '评审待办', 2398, 9, '/approval/reviewtodo', 'approval/reviewtodo/index', '', 'ApprovalReviewTodo', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtodo:list,view', 'check', 'admin', NOW(), '', NULL, ''),
(2408, '评审工具箱', 2398, 10, '/approval/reviewtool', 'approval/reviewtool/index', '', 'ApprovalReviewTool', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtool:list,submit', 'tool', 'admin', NOW(), '', NULL, ''),
(2409, '历史办理', 2398, 11, '/approval/reviewhistory', 'approval/reviewhistory/index', '', 'ApprovalReviewHistory', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewhistory:list,view', 'history', 'admin', NOW(), '', NULL, '');

-- 3. 插入角色-菜单权限关联数据（完全保留你导出的关联关系）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) 
VALUES 
(100, 2397),
(100, 2398),
(100, 2399),
(100, 2400),
(100, 2401),
(100, 2402),
(100, 2403),
(100, 2404),
(100, 2405),
(100, 2406),
(100, 2407),
(100, 2408),
(100, 2409),
(101, 2397),
(101, 2398),
(101, 2403),
(101, 2404),
(101, 2405),
(101, 2406),
(102, 2397),
(102, 2398),
(102, 2407),
(102, 2408),
(102, 2409);

-- 4. 插入3个测试用户数据（完全保留你导出的密码和信息）
INSERT INTO `sys_user` (`user_id`, `dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
(100, 100, 'DigitProj-admin', '信息化项目-厅主管', '00', '', '', '0', '', '$2a$10$mtivNPj5/8cxWYBunpuhxuiTEOeR2thxd5BC9Upqachsyi/8iP3YC', '0', '0', '127.0.0.1', '2026-05-18 17:35:57', NULL, 'admin', '2026-05-18 16:19:21', 'admin', '2026-05-18 16:40:17', NULL),
(101, 100, 'DigitProj-ConsUnit', '信息化项目-建设单位', '00', '', '', '0', '', '$2a$10$j9ttCI5TqLqJP86FABeZFOrkmysSK7eOn1SK/UrVuwUtWS9ZMTt4O', '0', '0', '127.0.0.1', '2026-05-18 17:38:11', NULL, 'admin', '2026-05-18 16:39:28', 'admin', '2026-05-18 16:40:13', NULL),
(102, 100, 'DigitProj-Expert', '信息化项目-专家', '00', '', '', '0', '', '$2a$10$D12qLFEC/77cxwcD4uVRSeHQQNEemureDfNmxrQmQpeHTInjL3Z2u', '0', '0', '127.0.0.1', '2026-05-18 17:39:15', NULL, 'admin', '2026-05-18 16:39:57', 'admin', '2026-05-18 16:40:10', NULL);

-- 5. 插入用户-角色关联数据（完全保留你导出的关联关系）
INSERT INTO `sys_user_role` (`user_id`, `role_id`) 
VALUES 
(100, 100),
(101, 101),
(102, 102);