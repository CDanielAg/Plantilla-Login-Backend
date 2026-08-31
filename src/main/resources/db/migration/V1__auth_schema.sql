create table users (
  id uuid primary key,
  email varchar(320) not null,
  password_hash varchar(255) not null,
  display_name varchar(120) not null,
  status varchar(32) not null,
  email_verified_at timestamptz,
  last_login_at timestamptz,
  created_at timestamptz not null,
  updated_at timestamptz not null,
  version bigint not null default 0,
  constraint uk_users_email unique (email)
);

create table email_verification_tokens (
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  token_hash varchar(128) not null unique,
  expires_at timestamptz not null,
  consumed_at timestamptz,
  created_at timestamptz not null,
  constraint ck_verification_expiry check (expires_at > created_at)
);

create table password_reset_tokens (
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  token_hash varchar(128) not null unique,
  expires_at timestamptz not null,
  consumed_at timestamptz,
  created_at timestamptz not null,
  constraint ck_reset_expiry check (expires_at > created_at)
);

create table refresh_tokens (
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  family_id uuid not null,
  token_hash varchar(128) not null unique,
  replaced_by_id uuid references refresh_tokens(id),
  expires_at timestamptz not null,
  revoked_at timestamptz,
  revocation_reason varchar(64),
  created_at timestamptz not null,
  constraint ck_refresh_expiry check (expires_at > created_at)
);

create table auth_audit_events (
  id uuid primary key,
  user_id uuid references users(id) on delete set null,
  event_type varchar(64) not null,
  outcome varchar(24) not null,
  correlation_id varchar(64) not null,
  ip_address inet,
  user_agent_hash varchar(128),
  metadata jsonb not null default '{}'::jsonb,
  occurred_at timestamptz not null
);

create index idx_verification_user_expiry on email_verification_tokens(user_id, expires_at);
create index idx_reset_user_expiry on password_reset_tokens(user_id, expires_at);
create index idx_refresh_family_revoked on refresh_tokens(family_id, revoked_at);
create index idx_refresh_user_expiry on refresh_tokens(user_id, expires_at);
create index idx_audit_user_time on auth_audit_events(user_id, occurred_at desc);
create index idx_audit_type_time on auth_audit_events(event_type, occurred_at desc);

