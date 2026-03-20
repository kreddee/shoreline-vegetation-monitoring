-- init.sql

-- Схема для информационной системы дежурств

create extension if not exists "uuid-ossp";

-- ========================
-- USERS
-- ========================
create table app_user (
    id bigserial primary key,
    email varchar(255) not null unique,
    password_hash varchar(255),
    full_name varchar(200) not null,
    google_sub varchar(255) unique,

    role varchar(20), -- NULL = не подтвержден, MANAGER, EMPLOYEE
    registration_status varchar(20) not null default 'PENDING',

    active boolean not null default true,

    approved_by bigint null,
    approved_at timestamptz null,

    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),

    constraint chk_app_user_role
        check (role is null or role in ('MANAGER', 'EMPLOYEE')),

    constraint chk_app_user_status
        check (registration_status in ('PENDING', 'APPROVED', 'REJECTED'))
);

alter table app_user
    add constraint fk_app_user_approved_by
    foreign key (approved_by) references app_user(id);

create index idx_app_user_status on app_user(registration_status);
create index idx_app_user_role on app_user(role);


-- ========================
-- ZONES (зоны дежурства)
-- ========================
create table zone (
    id bigserial primary key,
    name varchar(150) not null unique,
    description text,

    center_lat numeric(9,6),
    center_lon numeric(9,6),

    polygon_geojson text,

    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);


-- ========================
-- SHIFT PERIODS (интервалы)
-- ========================
create table shift_period (
    id smallserial primary key,
    code varchar(20) not null unique,
    label varchar(20) not null,
    start_time time not null,
    end_time time not null,
    sort_order int not null unique,

    constraint chk_shift_period_time
        check (start_time < end_time)
);

insert into shift_period (code, label, start_time, end_time, sort_order) values
('MORNING', '08:00-12:00', '08:00', '12:00', 1),
('DAY',     '12:00-16:00', '12:00', '16:00', 2),
('EVENING', '16:00-20:00', '16:00', '20:00', 3);


-- ========================
-- DUTY SHIFTS (дежурства)
-- ========================
create table duty_shift (
    id bigserial primary key,
    employee_id bigint not null references app_user(id),
    zone_id bigint not null references zone(id),
    period_id smallint not null references shift_period(id),

    shift_date date not null,
    assigned_by bigint not null references app_user(id),

    created_at timestamptz not null default now(),

    constraint uq_duty_shift unique (employee_id, shift_date, period_id)
);

create index idx_duty_shift_date on duty_shift(shift_date);


-- ========================
-- OBSERVATION RESULTS
-- ========================
create table observation_result (
    id bigserial primary key,
    shift_id bigint not null references duty_shift(id) on delete cascade,

    observed_at timestamptz not null default now(),

    plant_species varchar(200) not null,
    density varchar(10) not null, -- LOW / MEDIUM / HIGH
    area numeric(12,2) not null,

    gps_lat numeric(9,6) not null,
    gps_lon numeric(9,6) not null,

    constraint chk_density
        check (density in ('LOW', 'MEDIUM', 'HIGH')),

    constraint chk_area
        check (area > 0)
);

create index idx_observation_shift on observation_result(shift_id);