create table departments (
    id uuid primary key,
    name varchar(120) not null unique
);

alter table users add column display_name varchar(160) not null default 'Unspecified User';
alter table users add column department_id uuid references departments(id);
alter table users add column enabled boolean not null default true;

create table laboratories (
    id uuid primary key,
    department_id uuid not null references departments(id),
    name varchar(160) not null,
    location varchar(200) not null,
    unique (department_id, name)
);

create table certifications (
    id uuid primary key,
    code varchar(50) not null unique,
    name varchar(160) not null
);

create table resources (
    id uuid primary key,
    lab_id uuid not null references laboratories(id),
    name varchar(160) not null,
    resource_type varchar(100) not null,
    capacity integer not null check (capacity > 0),
    active boolean not null default true,
    unique (lab_id, name)
);

create table user_certifications (
    user_id uuid not null references users(id) on delete cascade,
    certification_id uuid not null references certifications(id) on delete cascade,
    primary key (user_id, certification_id)
);

create table resource_certifications (
    resource_id uuid not null references resources(id) on delete cascade,
    certification_id uuid not null references certifications(id) on delete cascade,
    primary key (resource_id, certification_id)
);

create table maintenance_windows (
    id uuid primary key,
    resource_id uuid not null references resources(id) on delete cascade,
    starts_at timestamp with time zone not null,
    ends_at timestamp with time zone not null,
    reason varchar(500) not null,
    constraint maintenance_windows_valid_interval check (ends_at > starts_at)
);

create table refresh_tokens (
    id uuid primary key,
    user_id uuid not null references users(id) on delete cascade,
    token_hash varchar(64) not null unique,
    expires_at timestamp with time zone not null,
    revoked boolean not null default false,
    created_at timestamp with time zone not null
);

create index idx_maintenance_windows_resource_interval on maintenance_windows (resource_id, starts_at, ends_at);
create index idx_refresh_tokens_hash on refresh_tokens (token_hash);
