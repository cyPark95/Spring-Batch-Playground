create table settle_detail
(
    id          bigint auto_increment primary key,
    customer_id bigint null,
    service_id  bigint null,
    count       bigint null,
    fee         bigint null,
    target_date date null
);

create table settle_group
(
    id          bigint auto_increment primary key,
    customer_id bigint null,
    service_id  bigint null,
    total_count bigint null,
    total_fee   bigint null,
    created_at  datetime null
);
