alter table public.profiles
  add column if not exists license_number text,
  add column if not exists license_issue_date text,
  add column if not exists license_photo_path text,
  add column if not exists passport_photo_path text;

insert into storage.buckets (id, name, public)
values ('documents', 'documents', false)
on conflict (id) do nothing;

create policy "documents_insert_own" on storage.objects
  for insert to authenticated
  with check (bucket_id = 'documents' and (storage.foldername(name))[1] = auth.uid()::text);