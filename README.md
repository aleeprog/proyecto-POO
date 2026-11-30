# Proyecto Final POO 2026-2

Sistema de gestión de proyectos inmobiliarios
para una empresa constructora de edificios y condominios.

## Tecnologías
- Java
- NetBeans
- Programación Orientada a Objetos
- Git y GitHub

## Clientes, ventas y facturacion (RF03, RF05, RF06, RF07)

Opciones del menu para el rol **Asesor Inmobiliario**: Clientes, Ventas y Pagos y facturacion.

- `modelo.clientes`: clase abstracta `Cliente` con `ClienteContado`, `ClienteCreditoHipotecario` y `ClienteMivivienda` (interfaz `CondicionCompra`).
- `modelo.ventas`: `Venta`, `Cuota`, `CotizacionVenta` y el flujo Separada -> Contrato Firmado -> En Morosidad / Desistida / Entregada.
- `modelo.comprobantes`: `Comprobante` abstracto con `Boleta` y `Factura` (IGV solo sobre el 50% de construccion) y `EstadoCuenta`.
- `gestion.clientes` y `gestion.ventas`: arreglos de objetos con las validaciones de RF03 y RF05.
- `interfaz.asesor`: `VentanaClientes`, `VentanaVentas` y `VentanaPagos`.

Para probar: el administrador registra un asesor, un proyecto y sus unidades; luego se inicia sesion con el asesor.
Pruebas por consola: `sistema.PruebaGestionClientes` y `sistema.PruebaGestionVentas`.
En la ventana de pagos se puede adelantar la fecha (+1 dia, +1 mes) para ver la separacion vencida y la morosidad.
Diagrama de clases: `docs/diagrama-clases-ventas.md`.
