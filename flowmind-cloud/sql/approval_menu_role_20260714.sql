-- ------------------------------------------------------------
-- Traffic information project approval menu and role migration.
-- This script is idempotent.
--
-- Notes:
-- 1. Management role key is DigitProj-Management.
-- 2. Existing user passwords are not updated.
-- 3. Page-level menu permissions stay short to fit older sys_menu.perms length.
-- 4. menu_id 2411 is reserved for expert review submit; management template add uses 2412.
-- ------------------------------------------------------------

SET NAMES utf8mb4;

SET @name_management := CONVERT(0xe4bfa1e681afe58c96e9a1b9e79bae2de58e85e4b8bbe7aea1 USING utf8mb4);
SET @name_construction := CONVERT(0xe4bfa1e681afe58c96e9a1b9e79bae2de5bbbae8aebee58d95e4bd8d USING utf8mb4);
SET @name_expert := CONVERT(0xe4bfa1e681afe58c96e9a1b9e79bae2de4b893e5aeb6 USING utf8mb4);
SET @menu_traffic := CONVERT(0xe4baa4e9809ae4bfa1e681afe58c96e9a1b9e79baee7aea1e79086 USING utf8mb4);
SET @menu_approval := CONVERT(0xe9a1b9e79baee7ab8be9a1b9e7aea1e79086 USING utf8mb4);
SET @menu_board := CONVERT(0xe9a1b9e79baee7bbbce59088e79c8be69dbf USING utf8mb4);
SET @menu_todo := CONVERT(0xe68891e79a84e5be85e58a9e USING utf8mb4);
SET @menu_template := CONVERT(0xe6a8a1e69dbfe9858de7bdae USING utf8mb4);
SET @menu_statistics := CONVERT(0xe7bb9fe8aea1e58886e69e90 USING utf8mb4);
SET @menu_myproject := CONVERT(0xe68891e79a84e9a1b9e79baee5ba93 USING utf8mb4);
SET @menu_apply := CONVERT(0xe9a1b9e79baee794b3e68aa5 USING utf8mb4);
SET @menu_notice := CONVERT(0xe68891e79a84e68f90e98692 USING utf8mb4);
SET @menu_document := CONVERT(0xe8b584e69699e4b8ade5bf83 USING utf8mb4);
SET @menu_reviewtodo := CONVERT(0xe8af84e5aea1e5be85e58a9e USING utf8mb4);
SET @menu_reviewtool := CONVERT(0xe8af84e5aea1e5b7a5e585b7e7aeb1 USING utf8mb4);
SET @menu_reviewhistory := CONVERT(0xe58e86e58fb2e58a9ee79086 USING utf8mb4);
SET @menu_reviewtodo_view := CONCAT(@menu_reviewtodo, CONVERT(0xe69fa5e79c8b USING utf8mb4));
SET @menu_reviewtool_submit := CONCAT(@menu_reviewtool, CONVERT(0xe68f90e4baa4 USING utf8mb4));
SET @menu_template_add := CONCAT(@menu_template, CONVERT(0xe696b0e5a29e USING utf8mb4));

-- Normalize legacy management role, user, and permission strings.
UPDATE sys_role
SET role_name = @name_management,
    role_key = 'DigitProj-Management',
    data_scope = '1',
    update_by = 'admin',
    update_time = NOW(),
    remark = 'Management role for information project approval'
WHERE role_key = 'DigitProj-admin';

UPDATE sys_user
SET user_name = 'DigitProj-Management',
    nick_name = @name_management,
    update_by = 'admin',
    update_time = NOW()
WHERE user_name = 'DigitProj-admin';

UPDATE sys_menu
SET perms = REPLACE(perms, 'DigitProj-admin:', 'DigitProj-Management:'),
    update_by = 'admin',
    update_time = NOW()
WHERE perms LIKE 'DigitProj-admin:%';

-- Backfill roles when the old project init script has not been executed.
INSERT INTO sys_role (role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
SELECT @name_management, 'DigitProj-Management', 3, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, 'Management role for information project approval'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'DigitProj-Management');

INSERT INTO sys_role (role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
SELECT @name_construction, 'DigitProj-ConsUnit', 4, '3', 1, 1, '0', '0', 'admin', NOW(), '', NULL, 'Construction unit role for information project approval'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'DigitProj-ConsUnit');

INSERT INTO sys_role (role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
SELECT @name_expert, 'DigitProj-Expert', 5, '5', 1, 1, '0', '0', 'admin', NOW(), '', NULL, 'Expert role for information project approval'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'DigitProj-Expert');

UPDATE sys_role
SET role_name = @name_management, data_scope = '1', update_by = 'admin', update_time = NOW(), remark = 'Management role for information project approval'
WHERE role_key = 'DigitProj-Management';

UPDATE sys_role
SET role_name = @name_construction, data_scope = '3', update_by = 'admin', update_time = NOW(), remark = 'Construction unit role for information project approval'
WHERE role_key = 'DigitProj-ConsUnit';

UPDATE sys_role
SET role_name = @name_expert, data_scope = '5', update_by = 'admin', update_time = NOW(), remark = 'Expert role for information project approval'
WHERE role_key = 'DigitProj-Expert';

-- Backfill menu tree and dynamic route component paths.
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2397, @menu_traffic, 0, 0, 'traffic-project', NULL, '', 'TrafficProject', 1, 0, 'M', '0', '0', '', 'tree-table', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2397);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2398, @menu_approval, 2397, 1, 'approval', NULL, '', 'ApprovalProjectInit', 1, 0, 'M', '0', '0', '', 'form', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2398);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2399, @menu_board, 2398, 1, 'board', 'approval/management/board/index', '', 'ApprovalManagementBoard', 1, 0, 'C', '0', '0', 'DigitProj-Management:board:list', 'dashboard', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2399);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2400, @menu_todo, 2398, 2, 'todo', 'approval/todo/index', '', 'ApprovalTodo', 1, 0, 'C', '0', '0', 'DigitProj-Management:todo:list', 'message', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2400);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2401, @menu_template, 2398, 3, 'template', 'approval/management/template/index', '', 'ApprovalManagementTemplate', 1, 0, 'C', '0', '0', 'DigitProj-Management:template:list', 'edit', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2401);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2412, @menu_template_add, 2401, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:template:add', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2412);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2402, @menu_statistics, 2398, 4, 'statistics', 'approval/statistics/index', '', 'ApprovalStatistics', 1, 0, 'C', '0', '0', 'DigitProj-Management:statistics:list', 'chart', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2402);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2403, @menu_myproject, 2398, 5, 'myproject', 'approval/construction/myproject/index', '', 'ApprovalConstructionMyProject', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:myproject:list', 'list', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2403);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2404, @menu_apply, 2398, 6, 'apply', 'approval/construction/apply/index', '', 'ApprovalConstructionApply', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:apply:list', 'add', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2404);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2405, @menu_notice, 2398, 7, 'notice', 'approval/construction/notice/index', '', 'ApprovalConstructionNotice', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:notice:list', 'bell', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2405);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2406, @menu_document, 2398, 8, 'document', 'approval/construction/document/index', '', 'ApprovalConstructionDocument', 1, 0, 'C', '0', '0', 'DigitProj-ConsUnit:document:list', 'folder', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2406);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2407, @menu_reviewtodo, 2398, 9, 'expert/reviewtodo', 'approval/expert/reviewtodo/index', '', 'ApprovalExpertReviewTodo', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtodo:list', 'check', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2407);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2408, @menu_reviewtool, 2398, 10, 'expert/reviewtool', 'approval/expert/reviewtool/index', '', 'ApprovalExpertReviewTool', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewtool:list', 'tool', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2408);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2409, @menu_reviewhistory, 2398, 11, 'expert/reviewhistory', 'approval/expert/reviewtodo/index', '', 'ApprovalExpertReviewHistory', 1, 0, 'C', '0', '0', 'DigitProj-Expert:reviewhistory:list', 'history', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2409);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2410, @menu_reviewtodo_view, 2407, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtodo:view', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2410);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2411, @menu_reviewtool_submit, 2408, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtool:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2411);

-- Normalize menu records when they already exist.
UPDATE sys_menu SET menu_name = @menu_traffic, parent_id = 0, order_num = 0, path = 'traffic-project', component = NULL, route_name = 'TrafficProject', menu_type = 'M', visible = '0', status = '0', perms = '', icon = 'tree-table', update_by = 'admin', update_time = NOW() WHERE menu_id = 2397;
UPDATE sys_menu SET menu_name = @menu_approval, parent_id = 2397, order_num = 1, path = 'approval', component = NULL, route_name = 'ApprovalProjectInit', menu_type = 'M', visible = '0', status = '0', perms = '', icon = 'form', update_by = 'admin', update_time = NOW() WHERE menu_id = 2398;
UPDATE sys_menu SET menu_name = @menu_board, parent_id = 2398, order_num = 1, path = 'board', component = 'approval/management/board/index', route_name = 'ApprovalManagementBoard', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Management:board:list', icon = 'dashboard', update_by = 'admin', update_time = NOW() WHERE menu_id = 2399;
UPDATE sys_menu SET menu_name = @menu_todo, parent_id = 2398, order_num = 2, path = 'todo', component = 'approval/todo/index', route_name = 'ApprovalTodo', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Management:todo:list', icon = 'message', update_by = 'admin', update_time = NOW() WHERE menu_id = 2400;
UPDATE sys_menu SET menu_name = @menu_template, parent_id = 2398, order_num = 3, path = 'template', component = 'approval/management/template/index', route_name = 'ApprovalManagementTemplate', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Management:template:list', icon = 'edit', update_by = 'admin', update_time = NOW() WHERE menu_id = 2401;
UPDATE sys_menu SET menu_name = @menu_template_add, parent_id = 2401, order_num = 1, path = '#', component = '', route_name = '', menu_type = 'F', visible = '0', status = '0', perms = 'DigitProj-Management:template:add', icon = '#', update_by = 'admin', update_time = NOW() WHERE menu_id = 2412;
UPDATE sys_menu SET menu_name = @menu_statistics, parent_id = 2398, order_num = 4, path = 'statistics', component = 'approval/statistics/index', route_name = 'ApprovalStatistics', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Management:statistics:list', icon = 'chart', update_by = 'admin', update_time = NOW() WHERE menu_id = 2402;
UPDATE sys_menu SET menu_name = @menu_myproject, parent_id = 2398, order_num = 5, path = 'myproject', component = 'approval/construction/myproject/index', route_name = 'ApprovalConstructionMyProject', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-ConsUnit:myproject:list', icon = 'list', update_by = 'admin', update_time = NOW() WHERE menu_id = 2403;
UPDATE sys_menu SET menu_name = @menu_apply, parent_id = 2398, order_num = 6, path = 'apply', component = 'approval/construction/apply/index', route_name = 'ApprovalConstructionApply', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-ConsUnit:apply:list', icon = 'add', update_by = 'admin', update_time = NOW() WHERE menu_id = 2404;
UPDATE sys_menu SET menu_name = @menu_notice, parent_id = 2398, order_num = 7, path = 'notice', component = 'approval/construction/notice/index', route_name = 'ApprovalConstructionNotice', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-ConsUnit:notice:list', icon = 'bell', update_by = 'admin', update_time = NOW() WHERE menu_id = 2405;
UPDATE sys_menu SET menu_name = @menu_document, parent_id = 2398, order_num = 8, path = 'document', component = 'approval/construction/document/index', route_name = 'ApprovalConstructionDocument', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-ConsUnit:document:list', icon = 'folder', update_by = 'admin', update_time = NOW() WHERE menu_id = 2406;
UPDATE sys_menu SET menu_name = @menu_reviewtodo, parent_id = 2398, order_num = 9, path = 'expert/reviewtodo', component = 'approval/expert/reviewtodo/index', route_name = 'ApprovalExpertReviewTodo', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Expert:reviewtodo:list', icon = 'check', update_by = 'admin', update_time = NOW() WHERE menu_id = 2407;
UPDATE sys_menu SET menu_name = @menu_reviewtool, parent_id = 2398, order_num = 10, path = 'expert/reviewtool', component = 'approval/expert/reviewtool/index', route_name = 'ApprovalExpertReviewTool', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Expert:reviewtool:list', icon = 'tool', update_by = 'admin', update_time = NOW() WHERE menu_id = 2408;
UPDATE sys_menu SET menu_name = @menu_reviewhistory, parent_id = 2398, order_num = 11, path = 'expert/reviewhistory', component = 'approval/expert/reviewtodo/index', route_name = 'ApprovalExpertReviewHistory', menu_type = 'C', visible = '0', status = '0', perms = 'DigitProj-Expert:reviewhistory:list', icon = 'history', update_by = 'admin', update_time = NOW() WHERE menu_id = 2409;
UPDATE sys_menu SET menu_name = @menu_reviewtodo_view, parent_id = 2407, order_num = 1, path = '#', component = '', route_name = '', menu_type = 'F', visible = '0', status = '0', perms = 'DigitProj-Expert:reviewtodo:view', icon = '#', update_by = 'admin', update_time = NOW() WHERE menu_id = 2410;
UPDATE sys_menu SET menu_name = @menu_reviewtool_submit, parent_id = 2408, order_num = 1, path = '#', component = '', route_name = '', menu_type = 'F', visible = '0', status = '0', perms = 'DigitProj-Expert:reviewtool:submit', icon = '#', update_by = 'admin', update_time = NOW() WHERE menu_id = 2411;

-- Backfill users only when missing. Existing passwords are untouched.
SET @default_pwd := '$2a$10$5Bffm9qVY0qE38fGX4sXke0DqAJQrBNoH3u1oEbEo.sJ9Q1hjMxZK';

INSERT INTO sys_user (dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, pwd_update_date, create_by, create_time, update_by, update_time, remark)
SELECT 100, 'DigitProj-Management', @name_management, '00', '', '', '0', '', @default_pwd, '0', '0', '', NULL, NULL, 'admin', NOW(), '', NULL, 'Management seed account'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'DigitProj-Management');

INSERT INTO sys_user (dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, pwd_update_date, create_by, create_time, update_by, update_time, remark)
SELECT 100, 'DigitProj-ConsUnit', @name_construction, '00', '', '', '0', '', @default_pwd, '0', '0', '', NULL, NULL, 'admin', NOW(), '', NULL, 'Construction seed account'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'DigitProj-ConsUnit');

INSERT INTO sys_user (dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, login_ip, login_date, pwd_update_date, create_by, create_time, update_by, update_time, remark)
SELECT 100, 'DigitProj-Expert', @name_expert, '00', '', '', '0', '', @default_pwd, '0', '0', '', NULL, NULL, 'admin', NOW(), '', NULL, 'Expert seed account'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'DigitProj-Expert');

-- Keep only the earliest active management account when duplicates were created.
SET @user_management_keep_id := (SELECT MIN(user_id) FROM sys_user WHERE user_name = 'DigitProj-Management' AND del_flag = '0');

INSERT INTO sys_user_role (user_id, role_id)
SELECT DISTINCT @user_management_keep_id, ur.role_id
FROM sys_user_role ur
JOIN sys_user u ON u.user_id = ur.user_id
WHERE @user_management_keep_id IS NOT NULL
  AND u.user_id <> @user_management_keep_id
  AND u.user_name = 'DigitProj-Management'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role keep_ur
    WHERE keep_ur.user_id = @user_management_keep_id
      AND keep_ur.role_id = ur.role_id
  );

DELETE ur
FROM sys_user_role ur
JOIN sys_user u ON u.user_id = ur.user_id
WHERE @user_management_keep_id IS NOT NULL
  AND u.user_id <> @user_management_keep_id
  AND u.user_name = 'DigitProj-Management';

UPDATE sys_user
SET user_name = CONCAT('merged-DPM-', user_id),
    nick_name = CONCAT(nick_name, '-merged'),
    status = '1',
    del_flag = '2',
    update_by = 'admin',
    update_time = NOW()
WHERE @user_management_keep_id IS NOT NULL
  AND user_id <> @user_management_keep_id
  AND user_name = 'DigitProj-Management';

SET @role_management_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Management' LIMIT 1);
SET @role_construction_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-ConsUnit' LIMIT 1);
SET @role_expert_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Expert' LIMIT 1);
SET @user_management_id := (SELECT user_id FROM sys_user WHERE user_name = 'DigitProj-Management' AND del_flag = '0' LIMIT 1);
SET @user_construction_id := (SELECT user_id FROM sys_user WHERE user_name = 'DigitProj-ConsUnit' AND del_flag = '0' LIMIT 1);
SET @user_expert_id := (SELECT user_id FROM sys_user WHERE user_name = 'DigitProj-Expert' AND del_flag = '0' LIMIT 1);

-- Remove legacy over-broad role-menu bindings within the project approval menu range.
DELETE FROM sys_role_menu
WHERE role_id = @role_management_id
  AND menu_id BETWEEN 2397 AND 2412
  AND menu_id NOT IN (2397, 2398, 2399, 2400, 2401, 2402, 2412);

DELETE FROM sys_role_menu
WHERE role_id = @role_construction_id
  AND menu_id BETWEEN 2397 AND 2412
  AND menu_id NOT IN (2397, 2398, 2403, 2404, 2405, 2406);

DELETE FROM sys_role_menu
WHERE role_id = @role_expert_id
  AND menu_id BETWEEN 2397 AND 2412
  AND menu_id NOT IN (2397, 2398, 2407, 2408, 2409, 2410, 2411);

-- Ensure user-role relations.
INSERT INTO sys_user_role (user_id, role_id)
SELECT @user_management_id, @role_management_id
WHERE @user_management_id IS NOT NULL
  AND @role_management_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_user_role WHERE user_id = @user_management_id AND role_id = @role_management_id);

INSERT INTO sys_user_role (user_id, role_id)
SELECT @user_construction_id, @role_construction_id
WHERE @user_construction_id IS NOT NULL
  AND @role_construction_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_user_role WHERE user_id = @user_construction_id AND role_id = @role_construction_id);

INSERT INTO sys_user_role (user_id, role_id)
SELECT @user_expert_id, @role_expert_id
WHERE @user_expert_id IS NOT NULL
  AND @role_expert_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_user_role WHERE user_id = @user_expert_id AND role_id = @role_expert_id);

-- Assign menus to roles.
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_management_id, m.menu_id
FROM sys_menu m
WHERE @role_management_id IS NOT NULL
  AND m.menu_id IN (2397, 2398, 2399, 2400, 2401, 2402, 2412)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = @role_management_id AND rm.menu_id = m.menu_id);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_construction_id, m.menu_id
FROM sys_menu m
WHERE @role_construction_id IS NOT NULL
  AND m.menu_id IN (2397, 2398, 2403, 2404, 2405, 2406)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = @role_construction_id AND rm.menu_id = m.menu_id);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_expert_id, m.menu_id
FROM sys_menu m
WHERE @role_expert_id IS NOT NULL
  AND m.menu_id IN (2397, 2398, 2407, 2408, 2409, 2410, 2411)
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = @role_expert_id AND rm.menu_id = m.menu_id);

SELECT role_id, role_key, role_name, data_scope
FROM sys_role
WHERE role_key LIKE 'DigitProj%'
ORDER BY role_id;

SELECT user_id, user_name, nick_name, status, del_flag
FROM sys_user
WHERE user_name LIKE 'DigitProj%' OR user_name LIKE 'merged-DPM-%'
ORDER BY user_id;
