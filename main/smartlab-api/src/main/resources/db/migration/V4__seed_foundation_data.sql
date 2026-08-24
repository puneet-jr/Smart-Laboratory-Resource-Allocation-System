insert into departments (id, name) values
    ('00000000-0000-0000-0000-000000000101', 'Computer Science'),
    ('00000000-0000-0000-0000-000000000102', 'Electronics')
on conflict (name) do nothing;

insert into laboratories (id, department_id, name, location) values
    ('00000000-0000-0000-0000-000000000201', '00000000-0000-0000-0000-000000000101', 'Programming Lab', 'Block A, Room 101'),
    ('00000000-0000-0000-0000-000000000202', '00000000-0000-0000-0000-000000000101', 'Networks Lab', 'Block A, Room 204'),
    ('00000000-0000-0000-0000-000000000203', '00000000-0000-0000-0000-000000000102', 'Embedded Systems Lab', 'Block B, Room 112')
on conflict (department_id, name) do nothing;

insert into resources (id, lab_id, name, resource_type, capacity, active, prerequisites, status) values
    ('00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000201', 'Workstation A1', 'SEAT', 1, true, 'Java basics', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000201', 'Workstation A2', 'SEAT', 1, true, 'Java basics', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000303', '00000000-0000-0000-0000-000000000201', 'Workstation A3', 'SEAT', 1, true, 'Java basics', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000304', '00000000-0000-0000-0000-000000000201', 'GPU Workstation', 'EQUIPMENT', 1, true, 'GPU induction', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000305', '00000000-0000-0000-0000-000000000202', 'Network Rack 1', 'EQUIPMENT', 4, true, 'Networking practical', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000306', '00000000-0000-0000-0000-000000000202', 'Network Rack 2', 'EQUIPMENT', 4, true, 'Networking practical', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000307', '00000000-0000-0000-0000-000000000202', 'Packet Analyzer', 'INSTRUMENT', 2, true, 'Networks Lab safety', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000308', '00000000-0000-0000-0000-000000000203', 'Oscilloscope 1', 'INSTRUMENT', 1, true, 'Electrical safety', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000309', '00000000-0000-0000-0000-000000000203', 'Microcontroller Kit', 'EQUIPMENT', 2, true, 'Embedded systems induction', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000310', '00000000-0000-0000-0000-000000000203', 'Soldering Station', 'INSTRUMENT', 1, true, 'Electrical safety', 'MAINTENANCE')
on conflict (lab_id, name) do nothing;

insert into users (id, username, display_name, email, password_hash, department_id, enabled, role) values
    ('00000000-0000-0000-0000-000000000401', 'student@smartlab.local', 'Demo Student', 'student@smartlab.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '00000000-0000-0000-0000-000000000101', true, 'STUDENT'),
    ('00000000-0000-0000-0000-000000000402', 'faculty@smartlab.local', 'Demo Faculty', 'faculty@smartlab.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '00000000-0000-0000-0000-000000000101', true, 'FACULTY'),
    ('00000000-0000-0000-0000-000000000403', 'technician@smartlab.local', 'Demo Technician', 'technician@smartlab.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '00000000-0000-0000-0000-000000000102', true, 'TECHNICIAN'),
    ('00000000-0000-0000-0000-000000000404', 'admin@smartlab.local', 'Demo Admin', 'admin@smartlab.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '00000000-0000-0000-0000-000000000101', true, 'ADMIN')
on conflict (email) do nothing;
