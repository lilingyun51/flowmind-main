SET NAMES utf8mb4;

-- Align management-side menu paths with RuoYi dynamic route conventions.
-- This script is idempotent and uses menu_id instead of Chinese menu_name to avoid charset mismatch.
-- menu_id 2412 is used for management template add to avoid colliding with expert review submit 2411.

UPDATE sys_menu
SET path = 'traffic-project',
    component = '',
    route_name = 'TrafficProject',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2397;

UPDATE sys_menu
SET path = 'approval',
    component = '',
    route_name = 'ApprovalProjectInit',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2398;

UPDATE sys_menu
SET path = 'board',
    component = 'approval/management/board/index',
    route_name = 'ApprovalManagementBoard',
    perms = 'DigitProj-Management:board:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2399;

UPDATE sys_menu
SET path = 'template',
    component = 'approval/management/template/index',
    route_name = 'ApprovalManagementTemplate',
    perms = 'DigitProj-Management:template:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2401;

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2412, '模板新增', 2401, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:template:add', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2412);

UPDATE sys_menu
SET menu_name = '模板新增',
    parent_id = 2401,
    order_num = 1,
    path = '#',
    component = '',
    route_name = '',
    menu_type = 'F',
    visible = '0',
    status = '0',
    perms = 'DigitProj-Management:template:add',
    icon = '#',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2412;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, 2412
FROM sys_role r
WHERE r.role_key = 'DigitProj-Management'
  AND NOT EXISTS (
      SELECT 1
      FROM sys_role_menu rm
      WHERE rm.role_id = r.role_id
        AND rm.menu_id = 2412
  );

SELECT menu_id, menu_name, parent_id, path, component, route_name, perms
FROM sys_menu
WHERE menu_id IN (2397, 2398, 2399, 2401, 2412)
ORDER BY menu_id;
