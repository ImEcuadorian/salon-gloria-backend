INSERT INTO usuarios (
    id, username, password, nombre_completo, rol, activo, fecha_creacion
) VALUES (
    '00000000-0000-0000-0000-000000000001',
    'admin',
    '$2a$10$B23V0LISNZ43hkpsM9v10OhNpGqwOFUyLJ.Yi0fl7yH.OXbVsIKl2',
    'Administrador Salón Gloria',
    'ADMIN',
    TRUE,
    CURRENT_TIMESTAMP
);

INSERT INTO clientes (
    id, nombre, apellido, telefono, correo, direccion, fecha_registro, activo
) VALUES
('10000000-0000-0000-0000-000000000001', 'María', 'López',
 '0991111111', 'maria.lopez@example.com', 'Quito',
 CURRENT_TIMESTAMP - INTERVAL '5 months', TRUE),
('10000000-0000-0000-0000-000000000002', 'Ana', 'Torres',
 '0992222222', 'ana.torres@example.com', 'Cumbayá',
 CURRENT_TIMESTAMP - INTERVAL '3 months', TRUE),
('10000000-0000-0000-0000-000000000003', 'Carolina', 'Mena',
 '0993333333', 'carolina.mena@example.com', 'Tumbaco',
 CURRENT_TIMESTAMP - INTERVAL '1 month', TRUE),
('10000000-0000-0000-0000-000000000004', 'Lucía', 'Paredes',
 '0994444444', NULL, 'Quito',
 CURRENT_TIMESTAMP - INTERVAL '10 days', TRUE),
('10000000-0000-0000-0000-000000000005', 'Gabriela', 'Vega',
 '0995555555', 'gabriela.vega@example.com', NULL,
 CURRENT_TIMESTAMP - INTERVAL '7 months', FALSE);

INSERT INTO productos (
    id, nombre, descripcion, precio_unitario, stock_actual, stock_minimo,
    unidad_medida, fecha_actualizacion, activo
) VALUES
('20000000-0000-0000-0000-000000000001', 'Shampoo',
 'Shampoo profesional de uso diario', 8.50, 17, 5, 'unidad',
 CURRENT_TIMESTAMP - INTERVAL '1 day', TRUE),
('20000000-0000-0000-0000-000000000002', 'Acondicionador',
 'Acondicionador hidratante', 9.25, 8, 4, 'unidad',
 CURRENT_TIMESTAMP - INTERVAL '2 days', TRUE),
('20000000-0000-0000-0000-000000000003', 'Tinte',
 'Tinte para cabello', 6.75, 2, 3, 'caja',
 CURRENT_TIMESTAMP - INTERVAL '3 days', TRUE),
('20000000-0000-0000-0000-000000000004', 'Esmalte',
 'Esmalte de uñas', 3.50, 8, 3, 'frasco',
 CURRENT_TIMESTAMP - INTERVAL '4 days', TRUE),
('20000000-0000-0000-0000-000000000005', 'Tratamiento capilar',
 'Tratamiento nutritivo', 12.00, 2, 2, 'unidad',
 CURRENT_TIMESTAMP - INTERVAL '5 days', TRUE),
('20000000-0000-0000-0000-000000000006', 'Crema',
 'Crema para peinar', 7.80, 9, 3, 'unidad',
 CURRENT_TIMESTAMP - INTERVAL '6 days', TRUE),
('20000000-0000-0000-0000-000000000007', 'Algodón',
 'Algodón de uso cosmético', 2.25, 5, 5, 'paquete',
 CURRENT_TIMESTAMP - INTERVAL '7 days', TRUE),
('20000000-0000-0000-0000-000000000008', 'Removedor',
 'Removedor de esmalte', 4.40, 7, 2, 'frasco',
 CURRENT_TIMESTAMP - INTERVAL '8 days', TRUE);

INSERT INTO movimientos_inventario (
    id, producto_id, tipo, cantidad, motivo, fecha_movimiento,
    usuario_responsable
) VALUES
('30000000-0000-0000-0000-000000000001',
 '20000000-0000-0000-0000-000000000001', 'ENTRADA', 20,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000002',
 '20000000-0000-0000-0000-000000000002', 'ENTRADA', 12,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000003',
 '20000000-0000-0000-0000-000000000003', 'ENTRADA', 6,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000004',
 '20000000-0000-0000-0000-000000000004', 'ENTRADA', 10,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000005',
 '20000000-0000-0000-0000-000000000005', 'ENTRADA', 5,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000006',
 '20000000-0000-0000-0000-000000000006', 'ENTRADA', 9,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000007',
 '20000000-0000-0000-0000-000000000007', 'ENTRADA', 15,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000008',
 '20000000-0000-0000-0000-000000000008', 'ENTRADA', 7,
 'Carga inicial', CURRENT_TIMESTAMP - INTERVAL '20 days', 'admin'),
('30000000-0000-0000-0000-000000000009',
 '20000000-0000-0000-0000-000000000001', 'SALIDA', 3,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '1 day', 'admin'),
('30000000-0000-0000-0000-000000000010',
 '20000000-0000-0000-0000-000000000002', 'SALIDA', 4,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '2 days', 'admin'),
('30000000-0000-0000-0000-000000000011',
 '20000000-0000-0000-0000-000000000003', 'SALIDA', 4,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '3 days', 'admin'),
('30000000-0000-0000-0000-000000000012',
 '20000000-0000-0000-0000-000000000004', 'SALIDA', 2,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '4 days', 'admin'),
('30000000-0000-0000-0000-000000000013',
 '20000000-0000-0000-0000-000000000005', 'SALIDA', 3,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '5 days', 'admin'),
('30000000-0000-0000-0000-000000000014',
 '20000000-0000-0000-0000-000000000007', 'SALIDA', 10,
 'Uso interno', CURRENT_TIMESTAMP - INTERVAL '7 days', 'admin');

