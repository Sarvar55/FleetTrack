create or replace function reject_permission_change_log_modification()
returns trigger
language plpgsql
as $$
begin
    raise exception 'permission_change_logs is append-only';
end;
$$;

create trigger trg_permission_change_logs_append_only
before update or delete on permission_change_logs
for each row
execute function reject_permission_change_log_modification();
