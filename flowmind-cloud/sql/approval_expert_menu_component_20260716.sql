-- Expert-side menu component path alignment.
-- Execute against flowmind_cloud after approval_menu_role_20260714.sql.

UPDATE sys_menu
SET path = 'expert/reviewtodo',
    component = 'approval/expert/reviewtodo/index',
    route_name = 'ApprovalExpertReviewTodo',
    perms = 'DigitProj-Expert:reviewtodo:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2407
   OR perms = 'DigitProj-Expert:reviewtodo:list,view';

UPDATE sys_menu
SET path = 'expert/reviewtool',
    component = 'approval/expert/reviewtool/index',
    route_name = 'ApprovalExpertReviewTool',
    perms = 'DigitProj-Expert:reviewtool:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2408
   OR perms = 'DigitProj-Expert:reviewtool:list,submit';

UPDATE sys_menu
SET path = 'expert/reviewhistory',
    component = 'approval/expert/reviewtodo/index',
    route_name = 'ApprovalExpertReviewHistory',
    update_by = 'admin',
    update_time = NOW()
WHERE perms = 'DigitProj-Expert:reviewhistory:list,view';

UPDATE sys_menu
SET path = 'traffic-project',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2397;

UPDATE sys_menu
SET path = 'approval',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2398;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2410, '评审待办查看', 2407, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtodo:view', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2410);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2411, '评审工具箱提交', 2408, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:reviewtool:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2411);

UPDATE sys_menu
SET menu_name = '评审待办查看',
    parent_id = 2407,
    order_num = 1,
    path = '#',
    component = '',
    route_name = '',
    menu_type = 'F',
    visible = '0',
    status = '0',
    perms = 'DigitProj-Expert:reviewtodo:view',
    icon = '#',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2410;

UPDATE sys_menu
SET menu_name = '评审工具箱提交',
    parent_id = 2408,
    order_num = 1,
    path = '#',
    component = '',
    route_name = '',
    menu_type = 'F',
    visible = '0',
    status = '0',
    perms = 'DigitProj-Expert:reviewtool:submit',
    icon = '#',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2411;

SET @role_expert_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Expert' LIMIT 1);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_expert_id, m.menu_id
FROM sys_menu m
WHERE @role_expert_id IS NOT NULL
  AND m.menu_id IN (2407, 2408, 2410, 2411)
  AND NOT EXISTS (
    SELECT 1
    FROM sys_role_menu rm
    WHERE rm.role_id = @role_expert_id
      AND rm.menu_id = m.menu_id
  );

SELECT menu_id, path, component, perms
FROM sys_menu
WHERE perms LIKE 'DigitProj-Expert:%';
