-- V1__create_order_schema.sql

create table if not exists customer_order (
    id bigserial not null primary key,
    reference varchar(255) not null unique,
    total_amount numeric(38, 2) not null,
    payment_method varchar(255) not null,
    customer_id varchar(255) not null,
    created_date timestamp not null,
    last_modified_date timestamp
);

create table if not exists order_line (
    id bigserial not null primary key,
    order_id bigint not null,
    product_id bigint not null,
    quantity double precision not null,
    constraint order_line_order_fk foreign key (order_id) references customer_order(id)
);