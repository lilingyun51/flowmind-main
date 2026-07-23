-- Expert round 3: review history menu and permissions.
SET @role_expert_id := (SELECT role_id FROM sys_role WHERE role_key = 'DigitProj-Expert' LIMIT 1);

UPDATE sys_menu
SET path = 'expert/reviewhistory',
    component = 'approval/expert/reviewhistory/index',
    route_name = 'ApprovalExpertReviewHistory',
    perms = 'DigitProj-Expert:history:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2409;

INSERT INTO sys_menu (
    menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
    is_frame, is_cache, menu_type, visible, status, perms, icon,
    create_by, create_time, update_by, update_time, remark
)
SELECT 2427, '专家历史详情查看', 2409, 1, '#', '', '', '',
       1, 0, 'F', '0', '0', 'DigitProj-Expert:history:view', '#',
       'admin', NOW(), '', NULL, ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2427);

UPDATE sys_menu
SET menu_name = '专家历史详情查看',
    parent_id = 2409,
    order_num = 1,
    path = '#',
    component = '',
    route_name = '',
    menu_type = 'F',
    visible = '0',
    status = '0',
    perms = 'DigitProj-Expert:history:view',
    icon = '#',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2427;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_expert_id, 2409
WHERE @role_expert_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_menu
      WHERE role_id = @role_expert_id AND menu_id = 2409
  );

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT @role_expert_id, 2427
WHERE @role_expert_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_menu
      WHERE role_id = @role_expert_id AND menu_id = 2427
  );
