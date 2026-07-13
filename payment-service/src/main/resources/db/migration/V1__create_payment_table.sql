-- V1__create_payment_table.sql

create table if not exists payment (
    id bigserial not null primary key,
    amount numeric(38, 2) not null,
    payment_method varchar(255) not null,
    order_id bigint not null,
    created_date timestamp not null,
    last_modified_date timestamp
);
