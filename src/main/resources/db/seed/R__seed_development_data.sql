insert into users (username, email, password)
values
    ('admin', 'admin@policygate.local',
     '{bcrypt}$2y$10$0UCwDF/ncaZHtguJi8uHS.lUkdUGruWRh5Y/yObQCGT5pdcybgj8W'),
    ('auditor', 'auditor@policygate.local',
     '{bcrypt}$2y$10$/YI75BGzh50XAjMLOSsBQ.O7BVplvBFJqA4GwE1NOLtSemYzGdj3y')
on conflict (email) do update
set password = excluded.password,
    updated_at = current_timestamp;

insert into roles (name, description, created_by, updated_by)
select seed.name, seed.description, admin_user.id, admin_user.id
from (
    values
        ('SECURITY_ADMIN', 'Manages roles, permissions, and security assignments'),
        ('AUDITOR', 'Reads RBAC configuration and permission change history')
) as seed(name, description)
cross join (
    select id from users where email = 'admin@policygate.local'
) as admin_user
where true
on conflict (name) do nothing;

insert into permissions (code, description, created_by, updated_by)
select seed.code, seed.description, admin_user.id, admin_user.id
from (
    values
        ('ROLE_CREATE', 'Create roles'),
        ('ROLE_UPDATE', 'Update roles'),
        ('ROLE_READ', 'Read roles'),
        ('PERMISSION_CREATE', 'Create permissions'),
        ('PERMISSION_UPDATE', 'Update permissions'),
        ('PERMISSION_READ', 'Read permissions'),
        ('USER_ROLE_ASSIGN', 'Assign roles to users'),
        ('USER_ROLE_REVOKE', 'Revoke roles from users'),
        ('ROLE_PERMISSION_ASSIGN', 'Assign permissions to roles'),
        ('ROLE_PERMISSION_REVOKE', 'Revoke permissions from roles'),
        ('AUDIT_LOG_READ', 'Read permission change history')
) as seed(code, description)
cross join (
    select id from users where email = 'admin@policygate.local'
) as admin_user
where true
on conflict (code) do nothing;

insert into user_role_assignments (user_id, role_id, created_by, updated_by)
select target_user.id, target_role.id, admin_user.id, admin_user.id
from (
    values
        ('admin@policygate.local', 'SECURITY_ADMIN'),
        ('auditor@policygate.local', 'AUDITOR')
) as seed(email, role_name)
join users target_user on target_user.email = seed.email
join roles target_role on target_role.name = seed.role_name
cross join users admin_user
where admin_user.email = 'admin@policygate.local'
  and not exists (
      select 1
      from user_role_assignments existing
      where existing.user_id = target_user.id
        and existing.role_id = target_role.id
  );

insert into role_permission_assignments (role_id, permission_id, created_by, updated_by)
select security_admin.id, permission.id, admin_user.id, admin_user.id
from roles security_admin
cross join permissions permission
cross join users admin_user
where security_admin.name = 'SECURITY_ADMIN'
  and admin_user.email = 'admin@policygate.local'
  and not exists (
      select 1
      from role_permission_assignments existing
      where existing.role_id = security_admin.id
        and existing.permission_id = permission.id
  );

insert into role_permission_assignments (role_id, permission_id, created_by, updated_by)
select auditor_role.id, permission.id, admin_user.id, admin_user.id
from roles auditor_role
join permissions permission
    on permission.code in ('ROLE_READ', 'PERMISSION_READ', 'AUDIT_LOG_READ')
cross join users admin_user
where auditor_role.name = 'AUDITOR'
  and admin_user.email = 'admin@policygate.local'
  and not exists (
      select 1
      from role_permission_assignments existing
      where existing.role_id = auditor_role.id
        and existing.permission_id = permission.id
  );
