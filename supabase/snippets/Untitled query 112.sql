create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer set search_path = public
as $$
begin
  insert into public.profiles (
    id, first_name, last_name, middle_name, birth_date, gender,
    license_number, license_issue_date
  ) values (
    new.id,
    coalesce(new.raw_user_meta_data->>'first_name', ''),
    coalesce(new.raw_user_meta_data->>'last_name', ''),
    coalesce(new.raw_user_meta_data->>'middle_name', ''),
    new.raw_user_meta_data->>'birth_date',
    new.raw_user_meta_data->>'gender',
    new.raw_user_meta_data->>'license_number',
    new.raw_user_meta_data->>'license_issue_date'
  );
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();