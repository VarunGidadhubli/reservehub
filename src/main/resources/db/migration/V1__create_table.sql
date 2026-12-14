create table organization (
    id int auto_increment primary key,
    name varchar(50) not null,
    email varchar(255) not null unique,
    is_active boolean not null default true,
    created_by int not null default 0,
    updated_by int not null default 0,
    created_date timestamp not null default current_timestamp,
    updated_date timestamp not null default current_timestamp on update current_timestamp
);

create table organization_location (
    id int auto_increment primary key,
    organization_id int not null,
    country varchar(50) not null,
    state varchar(50) not null,
    city varchar(50) not null,
    address varchar(100) not null,
    postal_code varchar(20) not null,
    floor_no int not null,
    is_active boolean not null default true,
    created_by int not null default 0,
    updated_by int not null default 0,
    created_date timestamp not null default current_timestamp,
    updated_date timestamp not null default current_timestamp on update current_timestamp,

    constraint uk_country_state_city_address_floor
        unique (country, state, city, address, postal_code, floor_no),

    constraint uk_location_id_org
        unique (id, organization_id),

    index idx_organization_location_org_id (organization_id)
);

create table users (
    id int auto_increment primary key,
    name varchar(100) not null,
    email varchar(255) not null,
    password varchar(255) not null,
    organization_id int not null,
    role varchar(20) not null,
    is_active boolean not null default true,
    created_by int not null default 0,
    updated_by int not null default 0,
    created_date timestamp not null default current_timestamp,
    updated_date timestamp not null default current_timestamp on update current_timestamp,

    constraint uk_email_org
        unique (email, organization_id),

    constraint uk_user_id_org
        unique (id, organization_id)
);

create table rooms (
    id int auto_increment primary key,
    name varchar(50) not null,
    organization_id int not null,
    organization_location_id int not null,
    capacity int not null,
    is_active boolean not null default true,
    created_by int not null default 0,
    updated_by int not null default 0,
    created_date timestamp not null default current_timestamp,
    updated_date timestamp not null default current_timestamp on update current_timestamp,

    constraint uk_room_org_name
        unique (organization_id, name),

    constraint uk_room_id_org
        unique (id, organization_id),

    index idx_room_org_id (organization_id),
    index idx_room_location_org (organization_location_id, organization_id)
);

create table reservations (
    id int auto_increment primary key,
    organization_id int not null,
    room_id int not null,
    user_id int not null,
    start_time datetime not null,
    end_time datetime not null,
    status varchar(30) not null default 'PENDING_CONFIRMATION',
    expires_at datetime not null,
    created_by int not null default 0,
    updated_by int not null default 0,
    created_date timestamp not null default current_timestamp,
    updated_date timestamp not null default current_timestamp on update current_timestamp,

    constraint chk_reservation_time
        check (end_time > start_time),

    constraint chk_reservation_status
        check (status in (
            'PENDING_CONFIRMATION',
            'CONFIRMED',
            'EXPIRED',
            'CANCELLED'
        )),

    index idx_reservation_room_time (room_id, start_time, end_time),
    index idx_reservation_user (user_id, organization_id),
    index idx_reservation_expiry (status, expires_at)
);