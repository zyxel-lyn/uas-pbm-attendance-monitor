CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT,
    email TEXT UNIQUE,
    password TEXT,
    employee_number TEXT,
    role TEXT
);

CREATE TABLE attendance (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    attendance_date TEXT,
    attendance_time TEXT,
    attendance_type TEXT,
    latitude REAL,
    longitude REAL,
    address TEXT,
    note TEXT,
    status TEXT,
    created_at TEXT
);

INSERT INTO users (name, email, password, employee_number, role) VALUES
('Bujang Berutu', 'bujang@attendance.id', 'admin123', '12345678', 'Pegawai');

INSERT INTO attendance (
    user_id,
    attendance_date,
    attendance_time,
    attendance_type,
    latitude,
    longitude,
    address,
    note,
    status,
    created_at
) VALUES
(1, '2023-04-18', '08:00 AM', 'CHECK_IN', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', '', 'TEPAT_WAKTU', '2023-04-18 08:00:00'),
(1, '2023-04-18', '05:00 PM', 'CHECK_OUT', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', '', 'SELESAI', '2023-04-18 17:00:00'),
(1, '2023-04-15', '08:52 AM', 'CHECK_IN', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', 'Terlambat karena macet', 'TERLAMBAT', '2023-04-15 08:52:00'),
(1, '2023-04-15', '05:00 PM', 'CHECK_OUT', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', '', 'SELESAI', '2023-04-15 17:00:00'),
(1, '2023-04-14', '07:45 AM', 'CHECK_IN', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', '', 'TEPAT_WAKTU', '2023-04-14 07:45:00'),
(1, '2023-04-14', '05:00 PM', 'CHECK_OUT', 5.5483, 95.3238, 'Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830', '', 'SELESAI', '2023-04-14 17:00:00');
