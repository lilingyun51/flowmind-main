-- ------------------------------------------------------------
-- Construction unit round 3 menu and permission alignment.
-- Execute against flowmind_cloud after the approval construction menu exists.
-- ------------------------------------------------------------

UPDATE sys_menu
SET path = 'construction/notice',
    component = 'approval/construction/notice/index',
    route_name = 'ApprovalConstructionNotice',
    perms = 'DigitProj-ConsUnit:notice:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2405;

UPDATE sys_menu
SET path = 'construction/document',
    component = 'approval/construction/document/index',
    route_name = 'ApprovalConstructionDocument',
    perms = 'DigitProj-ConsUnit:document:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2406;

INSERT INTO sys_menu (
    menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
    is_frame, is_cache, menu_type, visible, status, perms, icon,
    create_by, create_time, update_by, update_time, remark
)
SELECT 2417, '我的提醒已读', 2405, 1, '#', '', '', '',
       1, 0, 'F', '0', '0', 'DigitProj-ConsUnit:notice:read', '#',
       'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE menu_id = 2417 OR perms = 'DigitProj-ConsUnit:notice:read'
);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
JOIN sys_menu m ON m.menu_id IN (2405, 2406, 2417)
WHERE r.role_key = 'DigitProj-ConsUnit'
  AND NOT EXISTS (
      SELECT 1
      FROM sys_role_menu rm
      WHERE rm.role_id = r.role_id
        AND rm.menu_id = m.menu_id
  );
