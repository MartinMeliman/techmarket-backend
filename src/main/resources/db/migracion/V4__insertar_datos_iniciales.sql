-- Datos iniciales: los dos usuarios de prueba y los ocho productos
-- que el frontend ya mostraba desde src/data/productos.ts.

-- =====================================================================
-- Usuarios
-- Las contraseñas están cifradas con BCrypt. En texto plano son:
--   admin@techmarket.cl    ->  admin1234    (rol ADMIN)
--   cliente@techmarket.cl  ->  cliente1234  (rol CLIENTE)
-- =====================================================================

INSERT INTO usuario (nombre, correo, password, rol, fecha_registro) VALUES
('Administrador TechMarket', 'admin@techmarket.cl',
 '$2b$10$G01C4PATygK67tfoVmU8ReMjtgPjhx4YKa3kPn/sUIovoQp4Fs/Q6', 'ADMIN', NOW(6)),
('Camila Rojas', 'cliente@techmarket.cl',
 '$2b$10$1SDpHpX.svUHyTyYEN2eK.pswJ84VVY78DxBdKUlWsfvPMZqTaKQS', 'CLIENTE', NOW(6));

-- =====================================================================
-- Productos
-- =====================================================================

INSERT INTO producto (id, titulo, descripcion, precio, precio_anterior, categoria, marca, anio, imagen, estado, stock) VALUES
(1, 'Notebook Vertex 14 Ryzen 5',
 'Equipo liviano de 1,4 kg pensado para estudio y desarrollo. Pantalla IPS antirreflejo, teclado retroiluminado y batería de 10 horas de uso real.',
 534990, 629990, 'NOTEBOOKS', 'Vertex', 2024, '/img/notebook-vertex.svg', 'DISPONIBLE', 12),

(2, 'Notebook Atlas 15 Core i7',
 'Estación de trabajo portátil para tareas exigentes: compilación, máquinas virtuales y edición de video en 1080p.',
 799990, NULL, 'NOTEBOOKS', 'Atlas', 2025, '/img/notebook-atlas.svg', 'DISPONIBLE', 7),

(3, 'Smartphone Nova 5G 128 GB',
 'Gama media con pantalla AMOLED y carga rápida de 33 W. Liberado para cualquier operador y con garantía oficial.',
 279990, 349990, 'SMARTPHONES', 'Nova', 2025, '/img/smartphone-nova.svg', 'ULTIMAS_UNIDADES', 3),

(4, 'Audífonos Pulse ANC',
 'Audífonos inalámbricos con cancelación activa de ruido. Pensados para estudiar o trabajar en espacios compartidos.',
 62990, 89990, 'ACCESORIOS', 'Pulse', 2024, '/img/audifonos-pulse.svg', 'DISPONIBLE', 25),

(5, 'Consola PlayBox Serie X',
 'Consola de última generación con unidad de estado sólido y salida 4K a 120 Hz. Incluye un control inalámbrico.',
 649990, NULL, 'GAMING', 'PlayBox', 2023, '/img/consola-playbox.svg', 'ULTIMAS_UNIDADES', 2),

(6, 'Control inalámbrico Grip Pro',
 'Control con grips texturizados y gatillos de recorrido corto. Compatible con consola y PC.',
 54990, NULL, 'GAMING', 'Grip', 2024, '/img/control-grip.svg', 'DISPONIBLE', 18),

(7, 'Teclado mecánico Forge TKL',
 'Teclado compacto sin pad numérico, con switches rojos lineales y retroiluminación configurable.',
 74990, NULL, 'ACCESORIOS', 'Forge', 2025, '/img/teclado-forge.svg', 'DISPONIBLE', 14),

(8, 'Monitor Clarity 27 QHD',
 'Monitor de 27 pulgadas con resolución QHD y 165 Hz. Panel IPS con buena fidelidad de color para diseño y juego.',
 229990, 269990, 'ACCESORIOS', 'Clarity', 2024, '/img/monitor-clarity.svg', 'AGOTADO', 0);

-- =====================================================================
-- Especificaciones técnicas de cada producto
-- =====================================================================

INSERT INTO producto_spec (producto_id, orden, spec) VALUES
(1, 0, 'AMD Ryzen 5 7530U, 6 núcleos'),
(1, 1, '16 GB RAM DDR4 ampliable a 32 GB'),
(1, 2, '512 GB SSD NVMe'),
(1, 3, 'Pantalla 14" IPS Full HD antirreflejo'),
(1, 4, 'Batería 54 Wh, hasta 10 horas'),

(2, 0, 'Intel Core i7 de 13ª generación'),
(2, 1, '16 GB RAM DDR5'),
(2, 2, '1 TB SSD NVMe'),
(2, 3, 'Pantalla 15,6" IPS Full HD'),
(2, 4, 'Teclado numérico completo'),

(3, 0, 'Pantalla 6,5" AMOLED 120 Hz'),
(3, 1, '8 GB RAM, 128 GB de almacenamiento'),
(3, 2, 'Cámara principal de 50 MP'),
(3, 3, 'Batería 5000 mAh con carga de 33 W'),
(3, 4, 'Compatible con redes 5G'),

(4, 0, 'Cancelación activa de ruido (ANC)'),
(4, 1, 'Hasta 40 horas de reproducción'),
(4, 2, 'Bluetooth 5.3 multipunto'),
(4, 3, 'Micrófono con reducción de ruido'),
(4, 4, 'Estuche de transporte rígido'),

(5, 0, '1 TB SSD de alta velocidad'),
(5, 1, 'Salida 4K a 120 Hz'),
(5, 2, 'Retrocompatibilidad con catálogo anterior'),
(5, 3, 'Incluye un control inalámbrico'),
(5, 4, 'Puerto HDMI 2.1'),

(6, 0, 'Conexión Bluetooth y por cable'),
(6, 1, 'Hasta 30 horas de batería'),
(6, 2, 'Gatillos de recorrido ajustable'),
(6, 3, 'Compatible con Windows y consola'),
(6, 4, 'Vibración háptica'),

(7, 0, 'Formato TKL (87 teclas)'),
(7, 1, 'Switches rojos lineales intercambiables'),
(7, 2, 'Retroiluminación RGB por tecla'),
(7, 3, 'Cable USB-C desmontable'),
(7, 4, 'Estructura de aluminio'),

(8, 0, 'Panel IPS de 27" QHD (2560 x 1440)'),
(8, 1, 'Frecuencia de 165 Hz'),
(8, 2, 'Tiempo de respuesta de 1 ms'),
(8, 3, 'Soporte con ajuste de altura'),
(8, 4, 'HDMI 2.0 y DisplayPort 1.4');
