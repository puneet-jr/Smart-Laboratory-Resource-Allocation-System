create table booking_decision_audits (
    id uuid primary key,
    booking_request_id uuid not null references booking_requests(id),
    decided_by uuid not null references users(id),
    action varchar(30) not null,
    outcome varchar(30) not null,
    reason varchar(500) not null,
    occurred_at timestamp with time zone not null
);

alter table booking_requests add constraint booking_requests_no_confirmed_overlap
    exclude using gist (
        resource_item_id with =,
        tstzrange(requested_start, requested_end, '[)') with &&
    ) where (status = 'CONFIRMED');
