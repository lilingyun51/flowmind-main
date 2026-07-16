SET NAMES utf8mb4;

-- Restore demo approval users and reset their passwords for local testing.
-- Password for all three accounts below is: admin123
SET @demo_password_hash := '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2';

UPDATE sys_user
SET password = @demo_password_hash,
    status = '0',
    del_flag = '0',
    update_by = 'admin',
    update_time = NOW()
WHERE user_name IN (
    'DigitProj-Management',
    'DigitProj-ConsUnit',
    'DigitProj-Expert'
);

-- Keep the merged historical duplicate disabled.
UPDATE sys_user
SET status = '1',
    del_flag = '2',
    update_by = 'admin',
    update_time = NOW()
WHERE user_name = 'merged-DPM-103';

SELECT user_id, user_name, nick_name, status, del_flag
FROM sys_user
WHERE user_name IN (
    'DigitProj-Management',
    'DigitProj-ConsUnit',
    'DigitProj-Expert',
    'merged-DPM-103'
)
ORDER BY user_id;
