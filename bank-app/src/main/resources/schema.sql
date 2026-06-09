create table if not exists accounts (
    id varchar(64) primary key,
    balance decimal(19, 2) not null,
    version bigint not null
);

create table if not exists outbox_events (
    event_id varchar(64) primary key,
    aggregate_id varchar(64) not null,
    event_type varchar(64) not null,
    payload clob not null,
    occurred_at timestamp not null,
    published_at timestamp,
    attempts int not null default 0,
    last_error varchar(1024)
);

create index if not exists idx_outbox_events_unpublished
    on outbox_events (published_at, occurred_at);
