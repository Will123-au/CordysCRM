-- 自定义模块：设备库存权限，默认给组织管理员
SET SESSION innodb_lock_wait_timeout = 7200;

INSERT INTO sys_role_permission (id, role_id, permission_id)
VALUES (UUID_SHORT(), 'org_admin', 'INVENTORY:READ'),
       (UUID_SHORT(), 'org_admin', 'INVENTORY:ADD'),
       (UUID_SHORT(), 'org_admin', 'INVENTORY:UPDATE'),
       (UUID_SHORT(), 'org_admin', 'INVENTORY:DELETE');

SET SESSION innodb_lock_wait_timeout = DEFAULT;
