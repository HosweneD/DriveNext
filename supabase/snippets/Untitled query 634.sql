alter table public.cars
    add column if not exists owner_id uuid references auth.users(id) on delete set null,
    add column if not exists mileage integer,
    add column if not exists image_urls text[];

drop policy if exists "cars_insert_own" on public.cars;
create policy "cars_insert_own" on public.cars
    for insert to authenticated
    with check (auth.uid() = owner_id);

drop policy if exists "cars_update_own" on public.cars;
create policy "cars_update_own" on public.cars
    for update to authenticated
    using (auth.uid() = owner_id)
    with check (auth.uid() = owner_id);

drop policy if exists "cars_delete_own" on public.cars;
create policy "cars_delete_own" on public.cars
    for delete to authenticated
    using (auth.uid() = owner_id);

insert into storage.buckets (id, name, public)
values ('car_images', 'car_images', true)
on conflict (id) do update set public = true;

drop policy if exists "car_images_public_read" on storage.objects;
create policy "car_images_public_read" on storage.objects
    for select using (bucket_id = 'car_images');

drop policy if exists "car_images_user_insert" on storage.objects;
create policy "car_images_user_insert" on storage.objects
    for insert to authenticated
    with check (
        bucket_id = 'car_images'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

drop policy if exists "car_images_user_update" on storage.objects;
create policy "car_images_user_update" on storage.objects
    for update to authenticated
    using (
        bucket_id = 'car_images'
        and (storage.foldername(name))[1] = auth.uid()::text
    )
    with check (
        bucket_id = 'car_images'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

drop policy if exists "car_images_user_delete" on storage.objects;
create policy "car_images_user_delete" on storage.objects
    for delete to authenticated
    using (
        bucket_id = 'car_images'
        and (storage.foldername(name))[1] = auth.uid()::text
    );