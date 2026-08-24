alter table users add column if not exists email varchar(255);
alter table users add column if not exists role varchar(30);
update users set email = lower(username || '@smartlab.local') where email is null;
update users set role = coalesce((select ur.role from user_roles ur where ur.user_id = users.id limit 1), 'STUDENT') where role is null;
alter table users alter column email set not null;
alter table users alter column role set not null;
alter table users add constraint users_email_unique unique (email);

alter table resources add column if not exists prerequisites text not null default '';
alter table resources add column if not exists status varchar(30) not null default 'AVAILABLE';
update resources set status = case when active then 'AVAILABLE' else 'RETIRED' end;

create table booking_requests (
    id uuid primary key,
    user_id uuid not null references users(id),
    resource_item_id uuid not null references resources(id),
    requested_start timestamp with time zone not null,
    requested_end timestamp with time zone not null,
    priority_class varchar(30) not null,
    purpose varchar(500) not null,
    status varchar(30) not null,
    version bigint not null default 0,
    constraint booking_requests_valid_interval check (requested_end > requested_start)
);

create table maintenance_logs (
    id uuid primary key,
    resource_item_id uuid not null references resources(id),
    description varchar(500) not null,
    scheduled_start timestamp with time zone not null,
    scheduled_end timestamp with time zone not null,
    constraint maintenance_logs_valid_interval check (scheduled_end > scheduled_start)
);

create table usage_logs (
    id uuid primary key,
    booking_request_id uuid not null references booking_requests(id),
    check_in_time timestamp with time zone,
    check_out_time timestamp with time zone
);
