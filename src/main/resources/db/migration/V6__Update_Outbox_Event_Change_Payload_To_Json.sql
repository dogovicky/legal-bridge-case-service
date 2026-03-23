alter table outbox_events drop column payload;

alter table outbox_events add column payload jsonb not null;