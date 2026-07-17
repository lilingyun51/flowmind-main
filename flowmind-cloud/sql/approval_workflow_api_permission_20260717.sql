SET NAMES utf8mb4;

-- Approval workflow 0.5 API permissions.
-- This script is idempotent and only adds button-level permissions.

SET @role_management_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Management' LIMIT 1);
SET @role_construction_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-ConsUnit' LIMIT 1);
SET @role_expert_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Expert' LIMIT 1);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2420, 'Project Submit', 2404, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-ConsUnit:project:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2420);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2421, 'Project Correction', 2404, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-ConsUnit:project:correction', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2421);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2422, 'Management Accept', 2400, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:project:accept', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2422);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2423, 'Start Expert Review', 2400, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:expert-review:start', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2423);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2424, 'Submit Review Summary', 2400, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:review-summary:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2424);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2425, 'Management Decision', 2400, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Management:decision:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2425);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
SELECT 2426, 'Expert Submit Opinion', 2407, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'DigitProj-Expert:review:submit', '#', 'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2426);

UPDATE sys_menu SET menu_name = 'Project Submit', parent_id = 2404, perms = 'DigitProj-ConsUnit:project:submit', update_by = 'admin', update_time = NOW() WHERE menu_id = 2420;
UPDATE sys_menu SET menu_name = 'Project Correction', parent_id = 2404, perms = 'DigitProj-ConsUnit:project:correction', update_by = 'admin', update_time = NOW() WHERE menu_id = 2421;
UPDATE sys_menu SET menu_name = 'Management Accept', parent_id = 2400, perms = 'DigitProj-Management:project:accept', update_by = 'admin', update_time = NOW() WHERE menu_id = 2422;
UPDATE sys_menu SET menu_name = 'Start Expert Review', parent_id = 2400, perms = 'DigitProj-Management:expert-review:start', update_by = 'admin', update_time = NOW() WHERE menu_id = 2423;
UPDATE sys_menu SET menu_name = 'Submit Review Summary', parent_id = 2400, perms = 'DigitProj-Management:review-summary:submit', update_by = 'admin', update_time = NOW() WHERE menu_id = 2424;
UPDATE sys_menu SET menu_name = 'Management Decision', parent_id = 2400, perms = 'DigitProj-Management:decision:submit', update_by = 'admin', update_time = NOW() WHERE menu_id = 2425;
UPDATE sys_menu SET menu_name = 'Expert Submit Opinion', parent_id = 2407, perms = 'DigitProj-Expert:review:submit', update_by = 'admin', update_time = NOW() WHERE menu_id = 2426;

-- Role-specific API permissions.
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_construction_id, m.menu_id
FROM sys_menu m
WHERE @role_construction_id IS NOT NULL
  AND m.menu_id IN (2420, 2421, 2384, 2390)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = @role_construction_id
      AND rm.menu_id = m.menu_id
  );

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_management_id, m.menu_id
FROM sys_menu m
WHERE @role_management_id IS NOT NULL
  AND m.menu_id IN (2422, 2423, 2424, 2425, 2390, 2392, 2395)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = @role_management_id
      AND rm.menu_id = m.menu_id
  );

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_expert_id, m.menu_id
FROM sys_menu m
WHERE @role_expert_id IS NOT NULL
  AND m.menu_id IN (2426, 2390, 2395)
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = @role_expert_id
      AND rm.menu_id = m.menu_id
  );

SELECT role_id, menu_id
FROM sys_role_menu
WHERE menu_id IN (2420, 2421, 2422, 2423, 2424, 2425, 2426, 2384, 2390, 2392, 2395)
ORDER BY role_id, menu_id;
