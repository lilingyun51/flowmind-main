-- ------------------------------------------------------------
-- Construction unit first-round page route alignment.
-- Keep this script idempotent; run it after the approval menu
-- baseline when the database still points to the older flat pages.
-- ------------------------------------------------------------

UPDATE `sys_menu`
SET `path` = 'traffic-project',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `menu_id` = 2397;

UPDATE `sys_menu`
SET `path` = 'approval',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `menu_id` = 2398;

UPDATE `sys_menu`
SET `path` = 'construction/myproject',
    `component` = 'approval/construction/myproject/index',
    `route_name` = 'ApprovalConstructionMyProject',
    `perms` = 'DigitProj-ConsUnit:myproject:list,DigitProj-ConsUnit:myproject:view',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `menu_id` = 2403;

UPDATE `sys_menu`
SET `path` = 'construction/apply',
    `component` = 'approval/construction/apply/index',
    `route_name` = 'ApprovalConstructionApply',
    `perms` = 'DigitProj-ConsUnit:apply:list,DigitProj-ConsUnit:apply:add,DigitProj-ConsUnit:apply:edit,DigitProj-ConsUnit:apply:submit',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `menu_id` = 2404;

UPDATE `sys_menu`
SET `perms` = 'DigitProj-ConsUnit:document:list,DigitProj-ConsUnit:document:upload,DigitProj-ConsUnit:document:download,DigitProj-ConsUnit:document:delete',
    `update_by` = 'admin',
    `update_time` = NOW()
WHERE `menu_id` = 2406;
