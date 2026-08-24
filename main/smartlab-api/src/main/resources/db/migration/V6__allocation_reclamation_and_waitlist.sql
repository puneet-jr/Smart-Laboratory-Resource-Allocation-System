-- Phase 2-3 reproducibility and grace-period recovery state.
alter table booking_requests drop constraint if exists booking_requests_no_confirmed_overlap;
alter table booking_requests add constraint booking_requests_no_active_overlap
    exclude using gist (
        resource_item_id with =,
        tstzrange(requested_start, requested_end, '[)') with &&
    ) where (status in ('CONFIRMED', 'CHECKED_IN'));

create table waitlist_entries (
    id uuid primary key,
    booking_request_id uuid not null unique references booking_requests(id) on delete cascade,
    priority integer not null,
    created_at timestamp with time zone not null,
    offered_at timestamp with time zone,
    offer_expires_at timestamp with time zone
);
create index idx_waitlist_resource_priority on waitlist_entries (priority desc, created_at asc);

create table notifications (
    id uuid primary key,
    user_id uuid not null references users(id) on delete cascade,
    message varchar(500) not null,
    created_at timestamp with time zone not null,
    read_at timestamp with time zone
);

create table allocation_runs (
    id uuid primary key,
    strategy varchar(40) not null,
    seed bigint not null,
    policy_json text not null,
    workload_json text not null,
    result_json text not null,
    created_at timestamp with time zone not null
);
