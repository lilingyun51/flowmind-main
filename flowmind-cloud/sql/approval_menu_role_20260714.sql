-- ------------------------------------------------------------
-- Traffic information project approval menu and role migration.
-- Normalizes the management role from DigitProj-admin to
-- DigitProj-Management and backfills missing initial data.
-- This script is idempotent.
-- ------------------------------------------------------------

-- Normalize legacy management role, user, and permission strings.
UPDATE `sys_role`
SET `role_name` = '信息化项目-厅主管',
    `role_key` = 'DigitProj-Management',
    `data_scope` = '1',
    `update_by` = 'admin',
    `update_time` = NOW(),
    `remark` = '全省项目标准制定、流程审核、全域监管'
WHERE `role_key` = 'DigitProj-admin';

UPDATE `sys_user`
SET `user_name` = 'DigitProj-Management',
    `nick_name` = '信息化项目-厅主管',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `user_name` = 'DigitProj-admin';

UPDATE `sys_menu`
SET `perms` = REPLACE(`perms`, 'DigitProj-admin:', 'DigitProj-Management:'),
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `perms` LIKE 'DigitProj-admin:%';

-- Backfill roles when the old project init script has not been executed.
INSERT INTO `sys_role` (`role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`, `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT '信息化项目-厅主管', 'DigitProj-Management', 3, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '全省项目标准制定、流程审核、全域监管'
WHERE NOT EXISTS (SELECT 1 FROM `sys_role` WHERE `role_key` = 'DigitProj-Management');

INSERT INTO `sys_role` (`role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`, `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT '信息化项目-建设单位', 'DigitProj-ConsUnit', 4, '3', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '本单位项目申报、执行与月报填报'
WHERE NOT EXISTS (SELECT 1 FROM `sys_role` WHERE `role_key` = 'DigitProj-ConsUnit');

INSERT INTO `sys_role` (`role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`, `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT '信息化项目-专家', 'DigitProj-Expert', 5, '5', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '外部评审专家，参与技术论证与文档评审'
WHERE NOT EXISTS (SELECT 1 FROM `sys_role` WHERE `role_key` = 'DigitProj-Expert');

-- Ensure role data scopes are aligned with the phase-one contract.
UPDATE `sys_role`
SET `role_name` = '信息化项目-厅主管',
    `data_scope` = '1',
    `update_by` = 'admin',
    `update_time` = NOW(),
    `remark` = '全省项目标准制定、流程审核、全域监管'
WHERE `role_key` = 'DigitProj-Management';

UPDATE `sys_role`
SET `role_name` = '信息化项目-建设单位',
    `data_scope` = '3',
    `update_by` = 'admin',
    `update_time` = NOW(),
    `remark` = '本单位项目申报、执行与月报填报'
WHERE `role_key` = 'DigitProj-ConsUnit';

UPDATE `sys_role`
SET `role_name` = '信息化项目-专家',
    `data_scope` = '5',
    `update_by` = 'admin',
    `update_time` = NOW(),
    `remark` = '外部评审专家，参与技术论证与文档评审'
WHERE `role_key` = 'DigitProj-Expert';

-- Backfill menu tree and dynamic route component paths.
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2397, '交通信息化项目管理', 0, 0, 'traffic-project', '', '', 'TrafficProject', 1, 0, 'M', '0', '0', '', 'tree-table', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2397);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2398, '项目立项管理', 2397, 1, 'approval', '', '', 'Approval', 1, 0, 'M', '0', '0', '', 'form', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2398);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2399, '项目综合看板', 2398, 1, '/approval/board', 'approval/board/index', '', 'ApprovalBoard', 1, 0, 'C', '0', '0', 'DigitProj-Management:board:list', 'dashboard', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2399);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2400, '我的待办', 2398, 2, '/approval/todo', 'approval/todo/index', '', 'ApprovalTodo', 1, 0, 'C', '0', '0', 'DigitProj-Management:todo:list', 'message', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2400);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2401, '模板配置', 2398, 3, '/approval/template', 'approval/template/index', '', 'ApprovalTemplate', 1, 0, 'C', '0', '0', 'DigitProj-Management:template:list,add,edit,delete,export', 'edit', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2401);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2402, '统计分析', 2398, 4, '/approval/statistics', 'approval/statistics/index', '', 'ApprovalStatistics', 1, 0, 'C', '0', '0', 'DigitProj-Management:statistics:list,export', 'chart', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2402);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2403, '我的项目库', 2398, 5, '/approval/myproject', 'approval/myproject/index', '', 'ApprovalMyProject', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:myproject:list,view', 'list', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2403);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2404, '项目申报', 2398, 6, '/approval/apply', 'approval/apply/index', '', 'ApprovalApply', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:apply:list,add,edit,submit', 'add', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2404);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2405, '我的提醒', 2398, 7, '/approval/notice', 'approval/notice/index', '', 'ApprovalNotice', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:notice:list,read', 'bell', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2405);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2406, '资料中心', 2398, 8, '/approval/document', 'approval/document/index', '', 'ApprovalDocument', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:document:list,upload,download,delete', 'folder', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2406);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2407, '评审待办', 2398, 9, 'expert/reviewtodo', 'approval/expert/reviewtodo/index', '', 'ApprovalExpertReviewTodo', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtodo:list', 'check', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2407);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2408, '评审工具箱', 2398, 10, 'expert/reviewtool', 'approval/expert/reviewtool/index', '', 'ApprovalExpertReviewTool', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtool:list', 'tool', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2408);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2409, '历史办理', 2398, 11, 'expert/reviewhistory', 'approval/expert/reviewtodo/index', '', 'ApprovalExpertReviewHistory', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewhistory:list,view', 'history', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2409);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2410, '评审待办查看', 2407, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtodo:view', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2410);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `route_name`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2411, '评审工具箱提交', 2408, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtool:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2411);

-- Normalize menu records when they already exist.
UPDATE `sys_menu` SET `menu_name` = '交通信息化项目管理', `parent_id` = 0, `order_num` = 0, `path` = 'traffic-project', `component` = '', `route_name` = 'TrafficProject', `menu_type` = 'M', `visible` = '0', `status` = '0', `perms` = '', `icon` = 'tree-table', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2397;
UPDATE `sys_menu` SET `menu_name` = '项目立项管理', `parent_id` = 2397, `order_num` = 1, `path` = 'approval', `component` = '', `route_name` = 'Approval', `menu_type` = 'M', `visible` = '0', `status` = '0', `perms` = '', `icon` = 'form', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2398;
UPDATE `sys_menu` SET `menu_name` = '项目综合看板', `parent_id` = 2398, `order_num` = 1, `path` = '/approval/board', `component` = 'approval/board/index', `route_name` = 'ApprovalBoard', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Management:board:list', `icon` = 'dashboard', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2399;
UPDATE `sys_menu` SET `menu_name` = '我的待办', `parent_id` = 2398, `order_num` = 2, `path` = '/approval/todo', `component` = 'approval/todo/index', `route_name` = 'ApprovalTodo', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Management:todo:list', `icon` = 'message', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2400;
UPDATE `sys_menu` SET `menu_name` = '模板配置', `parent_id` = 2398, `order_num` = 3, `path` = '/approval/template', `component` = 'approval/template/index', `route_name` = 'ApprovalTemplate', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Management:template:list,add,edit,delete,export', `icon` = 'edit', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2401;
UPDATE `sys_menu` SET `menu_name` = '统计分析', `parent_id` = 2398, `order_num` = 4, `path` = '/approval/statistics', `component` = 'approval/statistics/index', `route_name` = 'ApprovalStatistics', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Management:statistics:list,export', `icon` = 'chart', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2402;
UPDATE `sys_menu` SET `menu_name` = '我的项目库', `parent_id` = 2398, `order_num` = 5, `path` = '/approval/myproject', `component` = 'approval/myproject/index', `route_name` = 'ApprovalMyProject', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-ConsUnit:myproject:list,view', `icon` = 'list', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2403;
UPDATE `sys_menu` SET `menu_name` = '项目申报', `parent_id` = 2398, `order_num` = 6, `path` = '/approval/apply', `component` = 'approval/apply/index', `route_name` = 'ApprovalApply', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-ConsUnit:apply:list,add,edit,submit', `icon` = 'add', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2404;
UPDATE `sys_menu` SET `menu_name` = '我的提醒', `parent_id` = 2398, `order_num` = 7, `path` = '/approval/notice', `component` = 'approval/notice/index', `route_name` = 'ApprovalNotice', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-ConsUnit:notice:list,read', `icon` = 'bell', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2405;
UPDATE `sys_menu` SET `menu_name` = '资料中心', `parent_id` = 2398, `order_num` = 8, `path` = '/approval/document', `component` = 'approval/document/index', `route_name` = 'ApprovalDocument', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-ConsUnit:document:list,upload,download,delete', `icon` = 'folder', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2406;
UPDATE `sys_menu` SET `menu_name` = '评审待办', `parent_id` = 2398, `order_num` = 9, `path` = 'expert/reviewtodo', `component` = 'approval/expert/reviewtodo/index', `route_name` = 'ApprovalExpertReviewTodo', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Expert:reviewtodo:list', `icon` = 'check', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2407;
UPDATE `sys_menu` SET `menu_name` = '评审工具箱', `parent_id` = 2398, `order_num` = 10, `path` = 'expert/reviewtool', `component` = 'approval/expert/reviewtool/index', `route_name` = 'ApprovalExpertReviewTool', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Expert:reviewtool:list', `icon` = 'tool', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2408;
UPDATE `sys_menu` SET `menu_name` = '历史办理', `parent_id` = 2398, `order_num` = 11, `path` = 'expert/reviewhistory', `component` = 'approval/expert/reviewtodo/index', `route_name` = 'ApprovalExpertReviewHistory', `menu_type` = 'C', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Expert:reviewhistory:list,view', `icon` = 'history', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2409;
UPDATE `sys_menu` SET `menu_name` = '评审待办查看', `parent_id` = 2407, `order_num` = 1, `path` = '#', `component` = '', `route_name` = '', `menu_type` = 'F', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Expert:reviewtodo:view', `icon` = '#', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2410;
UPDATE `sys_menu` SET `menu_name` = '评审工具箱提交', `parent_id` = 2408, `order_num` = 1, `path` = '#', `component` = '', `route_name` = '', `menu_type` = 'F', `visible` = '0', `status` = '0', `perms` = 'DigitProj-Expert:reviewtool:submit', `icon` = '#', `update_by` = 'admin', `update_time` = NOW() WHERE `menu_id` = 2411;

-- Backfill test users. Existing password hashes are preserved by the updates above.
INSERT INTO `sys_user` (`dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 100, 'DigitProj-Management', '信息化项目-厅主管', '00', '', '', '0', '', '$2a$10$mtivNPj5/8cxWYBunpuhxuiTEOeR2thxd5BC9Upqachsyi/8iP3YC', '0', '0', '127.0.0.1', NOW(), NULL, 'admin', NOW(), '', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` WHERE `user_name` = 'DigitProj-Management');

INSERT INTO `sys_user` (`dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 100, 'DigitProj-ConsUnit', '信息化项目-建设单位', '00', '', '', '0', '', '$2a$10$j9ttCI5TqLqJP86FABeZFOrkmysSK7eOn1SK/UrVuwUtWS9ZMTt4O', '0', '0', '127.0.0.1', NOW(), NULL, 'admin', NOW(), '', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` WHERE `user_name` = 'DigitProj-ConsUnit');

INSERT INTO `sys_user` (`dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 100, 'DigitProj-Expert', '信息化项目-专家', '00', '', '', '0', '', '$2a$10$D12qLFEC/77cxwcD4uVRSeHQQNEemureDfNmxrQmQpeHTInjL3Z2u', '0', '0', '127.0.0.1', NOW(), NULL, 'admin', NOW(), '', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` WHERE `user_name` = 'DigitProj-Expert');

-- Resolve role and user IDs after normalization/backfill.
SET @role_management_id := (SELECT `role_id` FROM `sys_role` WHERE `role_key` = 'DigitProj-Management' LIMIT 1);
SET @role_construction_id := (SELECT `role_id` FROM `sys_role` WHERE `role_key` = 'DigitProj-ConsUnit' LIMIT 1);
SET @role_expert_id := (SELECT `role_id` FROM `sys_role` WHERE `role_key` = 'DigitProj-Expert' LIMIT 1);
SET @user_management_id := (SELECT `user_id` FROM `sys_user` WHERE `user_name` = 'DigitProj-Management' LIMIT 1);
SET @user_construction_id := (SELECT `user_id` FROM `sys_user` WHERE `user_name` = 'DigitProj-ConsUnit' LIMIT 1);
SET @user_expert_id := (SELECT `user_id` FROM `sys_user` WHERE `user_name` = 'DigitProj-Expert' LIMIT 1);

-- Consolidate duplicate management users if both legacy and new accounts existed before migration.
SET @user_management_keep_id := (SELECT MIN(`user_id`) FROM `sys_user` WHERE `user_name` = 'DigitProj-Management');

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT DISTINCT @user_management_keep_id, ur.`role_id`
FROM `sys_user_role` ur
JOIN `sys_user` u ON u.`user_id` = ur.`user_id`
WHERE @user_management_keep_id IS NOT NULL
  AND u.`user_name` = 'DigitProj-Management'
  AND u.`user_id` <> @user_management_keep_id
  AND NOT EXISTS (
    SELECT 1
    FROM `sys_user_role` keep_ur
    WHERE keep_ur.`user_id` = @user_management_keep_id
      AND keep_ur.`role_id` = ur.`role_id`
  );

DELETE ur
FROM `sys_user_role` ur
JOIN `sys_user` u ON u.`user_id` = ur.`user_id`
WHERE @user_management_keep_id IS NOT NULL
  AND u.`user_name` = 'DigitProj-Management'
  AND u.`user_id` <> @user_management_keep_id;

UPDATE `sys_user`
SET `user_name` = CONCAT('merged-DPM-', `user_id`),
    `nick_name` = '厅主管-已合并',
    `status` = '1',
    `del_flag` = '2',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE @user_management_keep_id IS NOT NULL
  AND `user_name` = 'DigitProj-Management'
  AND `user_id` <> @user_management_keep_id;

SET @user_management_id := @user_management_keep_id;

-- Remove legacy over-broad role-menu bindings within the project approval menu range.
DELETE FROM `sys_role_menu`
WHERE `role_id` = @role_management_id
  AND `menu_id` BETWEEN 2397 AND 2411
  AND `menu_id` NOT IN (2397, 2398, 2399, 2400, 2401, 2402);

DELETE FROM `sys_role_menu`
WHERE `role_id` = @role_construction_id
  AND `menu_id` BETWEEN 2397 AND 2411
  AND `menu_id` NOT IN (2397, 2398, 2403, 2404, 2405, 2406);

DELETE FROM `sys_role_menu`
WHERE `role_id` = @role_expert_id
  AND `menu_id` BETWEEN 2397 AND 2411
  AND `menu_id` NOT IN (2397, 2398, 2407, 2408, 2409, 2410, 2411);

-- Ensure user-role relations.
INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT @user_management_id, @role_management_id
WHERE @user_management_id IS NOT NULL AND @role_management_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `sys_user_role` WHERE `user_id` = @user_management_id AND `role_id` = @role_management_id);

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT @user_construction_id, @role_construction_id
WHERE @user_construction_id IS NOT NULL AND @role_construction_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `sys_user_role` WHERE `user_id` = @user_construction_id AND `role_id` = @role_construction_id);

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT @user_expert_id, @role_expert_id
WHERE @user_expert_id IS NOT NULL AND @role_expert_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `sys_user_role` WHERE `user_id` = @user_expert_id AND `role_id` = @role_expert_id);

-- Ensure role-menu relations.
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_management_id, m.`menu_id`
FROM `sys_menu` m
WHERE @role_management_id IS NOT NULL
  AND m.`menu_id` IN (2397, 2398, 2399, 2400, 2401, 2402)
  AND NOT EXISTS (SELECT 1 FROM `sys_role_menu` rm WHERE rm.`role_id` = @role_management_id AND rm.`menu_id` = m.`menu_id`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_construction_id, m.`menu_id`
FROM `sys_menu` m
WHERE @role_construction_id IS NOT NULL
  AND m.`menu_id` IN (2397, 2398, 2403, 2404, 2405, 2406)
  AND NOT EXISTS (SELECT 1 FROM `sys_role_menu` rm WHERE rm.`role_id` = @role_construction_id AND rm.`menu_id` = m.`menu_id`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_expert_id, m.`menu_id`
FROM `sys_menu` m
WHERE @role_expert_id IS NOT NULL
  AND m.`menu_id` IN (2397, 2398, 2407, 2408, 2409, 2410, 2411)
  AND NOT EXISTS (SELECT 1 FROM `sys_role_menu` rm WHERE rm.`role_id` = @role_expert_id AND rm.`menu_id` = m.`menu_id`);
