create extension if not exists btree_gist;

create table users (
    id uuid primary key,
    username varchar(100) not null unique,
    password_hash varchar(100) not null
);

create table user_roles (
    user_id uuid not null references users(id) on delete cascade,
    role varchar(30) not null,
    primary key (user_id, role)
);

create table bookings (
    id uuid primary key,
    resource_id uuid not null,
    requester_id uuid not null,
    starts_at timestamp with time zone not null,
    ends_at timestamp with time zone not null,
    grace_ends_at timestamp with time zone not null,
    status varchar(20) not null,
    allocation_score double precision not null,
    version bigint not null default 0,
    constraint bookings_valid_interval check (ends_at > starts_at)
);

alter table bookings add constraint bookings_no_overlapping_active_intervals
    exclude using gist (
        resource_id with =,
        tstzrange(starts_at, ends_at, '[)') with &&
    ) where (status in ('CONFIRMED', 'CHECKED_IN'));
