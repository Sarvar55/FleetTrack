insert into users (username, email, password)
values (
    'admin',
    'admin@fleettrack.local',
    '{bcrypt}$2y$10$0UCwDF/ncaZHtguJi8uHS.lUkdUGruWRh5Y/yObQCGT5pdcybgj8W'
)
on conflict (email) do nothing;
