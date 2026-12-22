create table public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    email text,
    first_name text not null default '',
    last_name text not null default '',
    middle_name text not null default '',
    birth_date text,
    gender text not null default '',
    license_number text not null default '',
    license_issue_date text,
    avatar_url text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

create policy "profiles_select_own" on public.profiles
    for select to authenticated using (auth.uid() = id);

create policy "profiles_insert_own" on public.profiles
    for insert to authenticated with check (auth.uid() = id);

create policy "profiles_update_own" on public.profiles
    for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);


create table public.cars (
    id uuid primary key default gen_random_uuid(),
    brand text not null,
    model text not null,
    price_per_day integer not null check (price_per_day > 0),
    transmission text not null default '',
    fuel text not null default '',
    image_url text,
    year integer,
    address text not null default '',
    description text not null default '',
    created_at timestamptz not null default now()
);

create index if not exists cars_brand_idx on public.cars (lower(brand));
create index if not exists cars_model_idx on public.cars (lower(model));

alter table public.cars enable row level security;

create policy "cars_select_all" on public.cars
    for select using (true);


create table public.bookings (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    car_id uuid not null references public.cars(id) on delete restrict,
    brand text not null default '',
    model text not null default '',
    car_image_url text,
    start_date text not null,
    end_date text not null,
    days integer not null default 0,
    price_per_day integer not null default 0,
    insurance_per_day integer not null default 0,
    total_price integer not null default 0,
    deposit integer not null default 0,
    address text not null default '',
    driver_name text not null default '',
    license_number text not null default '',
    status text not null default 'active',
    created_at timestamptz not null default now()
);

create index if not exists bookings_user_id_idx on public.bookings (user_id);
create index if not exists bookings_status_idx on public.bookings (status);

alter table public.bookings enable row level security;

create policy "bookings_select_own" on public.bookings
    for select to authenticated using (auth.uid() = user_id);

create policy "bookings_insert_own" on public.bookings
    for insert to authenticated with check (auth.uid() = user_id);

create policy "bookings_update_own" on public.bookings
    for update to authenticated using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "bookings_delete_own" on public.bookings
    for delete to authenticated using (auth.uid() = user_id);


create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (
        id, email,
        first_name, last_name, middle_name,
        birth_date, gender,
        license_number, license_issue_date
    )
    values (
        new.id,
        new.email,
        coalesce(new.raw_user_meta_data->>'first_name', ''),
        coalesce(new.raw_user_meta_data->>'last_name', ''),
        coalesce(new.raw_user_meta_data->>'middle_name', ''),
        new.raw_user_meta_data->>'birth_date',
        coalesce(new.raw_user_meta_data->>'gender', ''),
        coalesce(new.raw_user_meta_data->>'license_number', ''),
        new.raw_user_meta_data->>'license_issue_date'
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();


insert into public.cars
    (id, brand, model, price_per_day, transmission, fuel, image_url, year, address, description)
values
    ('11111111-1111-1111-1111-111111111111',
     'Mercedes-Benz', 'S 500 Sedan', 2500, 'A/T', 'Бензин', null, 2024,
     'Авиамоторная ул., 8, стр. 2',
     'Mercedes-Benz S 500 Sedan — представительский седан с мощным двигателем и премиальным салоном. Полный привод.'),
    ('22222222-2222-2222-2222-222222222222',
     'BMW', '3 Series', 2200, 'A/T', 'Бензин', null, 2022,
     'Авиамоторная ул., 8, стр. 2',
     'BMW 3 Series — спортивный седан с задним приводом и динамичной управляемостью.'),
    ('33333333-3333-3333-3333-333333333333',
     'Audi', 'A4', 2100, 'A/T', 'Бензин', null, 2021,
     'Авиамоторная ул., 8, стр. 2',
     'Audi A4 — комфортный седан бизнес-класса с экономичным двигателем.'),
    ('44444444-4444-4444-4444-444444444444',
     'Tesla', 'Model 3', 2500, 'A/T', 'Электро', null, 2019,
     'Авиамоторная ул., 8, стр. 2',
     'Tesla Model 3 оснащена электрическим двигателем, который обеспечивает 460 лошадиных сил. Полный привод.'),
    ('55555555-5555-5555-5555-555555555555',
     'Toyota', 'Camry', 1900, 'A/T', 'Бензин', null, 2023,
     'Авиамоторная ул., 8, стр. 2',
     'Toyota Camry — надёжный седан с просторным салоном и минимальным расходом топлива.'),
    ('66666666-6666-6666-6666-666666666666',
     'Kia', 'Rio', 1400, 'M/T', 'Бензин', null, 2022,
     'Авиамоторная ул., 8, стр. 2',
     'Kia Rio — компактный городской автомобиль, идеально подходит для поездок по городу.');