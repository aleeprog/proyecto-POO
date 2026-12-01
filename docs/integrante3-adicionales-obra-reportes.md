# Integrante 3 - Adicionales, construccion y reportes (RF04, parte de RF06, RF08)

## Que se agrego

| Requerimiento | Clases |
|---------------|--------|
| RF04 Adicionales y paquetes | `modelo.adicionales`: `ItemComercial` (abstracta, implementa `AdicionalVendible`), `Adicional`, `PaquetePromocional`. `gestion.adicionales.GestionAdicionales` (arreglos de objetos, implementa `ProveedorAdicionales`). Ventana `interfaz.administrador.VentanaAdicionales`. |
| RF06 Avance de obra | `modelo.obra`: `Partida` (abstracta) con `PartidaEstructuras` (40%), `PartidaAlbanileria` (25%), `PartidaInstalaciones` (20%), `PartidaAcabados` (15%); `AvanceTorre` (avance ponderado), `RegistroAvance`. Ventana `interfaz.ingeniero.VentanaAvanceObra`. |
| RF06 Entrega | `GestionObra.entregarUnidad(...)` llama a `Venta.marcarEntregada(...)` del integrante 2. Ventana `interfaz.ingeniero.VentanaEntregas`. |
| RF06 Postventa | `modelo.obra.ObservacionGarantia` (implementa `Imprimible`). Ventana `interfaz.ingeniero.VentanaPostventa`. |
| RF08 Reportes | `modelo.reportes.Reporte` (abstracta, implementa `Imprimible`) con `ReporteInventario`, `ReporteProductividadAsesores`, `ReporteProductividadIngenieros`, `ReporteCarteraMorosa`, `ReporteIngresos`. Ventana `interfaz.administrador.VentanaReportes` (incluye la vista por torre y piso con colores de RF10). |

`gestion.obra.GestionOperativa` guarda una sola instancia de adicionales y obra (igual que `GestionComercial`)
y conecta los adicionales con la ventana de ventas mediante `GestionComercial.setProveedorAdicionales(...)`.

## Conceptos de POO

- **Herencia**: `ItemComercial` -> `Adicional` / `PaquetePromocional`; `Partida` -> 4 partidas; `Reporte` -> 5 reportes.
- **Polimorfismo**: `getPrecio()` (el paquete usa su precio promocional cerrado), `getPeso()` de cada partida,
  `getColumnas()` / `generarFilas()` / `getFilaTotales()` de cada reporte (la ventana los muestra todos con un solo metodo).
- **Clases abstractas**: `ItemComercial`, `Partida`, `Reporte`.
- **Interfaces**: `AdicionalVendible`, `ProveedorAdicionales`, `Imprimible`.
- **Arreglos de objetos**: `Adicional[]`, `PaquetePromocional[]`, `AvanceTorre[]`, `RegistroAvance[]`, `ObservacionGarantia[]`.

## Unico cambio en un archivo existente

`interfaz/Dashboard.java`: se reemplazaron los tres `mostrarPendiente(...)` del Ingeniero por sus ventanas
y se agregaron las opciones "Adicionales y paquetes" y "Reportes gerenciales" para el Administrador.

## Reglas principales

- Codigo de adicional/paquete unico por proyecto. Un paquete necesita al menos 2 adicionales del mismo proyecto.
- Al vender un paquete se descuenta el stock de cada adicional incluido; si la venta se desiste, se devuelve.
- No se elimina un adicional que esta en un paquete o en una venta, ni un paquete ya vendido.
- El ingeniero solo registra avance de SU proyecto; el avance va de 0 a 100 y no puede retroceder.
- Entrega: torre al 100% y venta sin saldo pendiente. Postventa: solo unidades entregadas.

Prueba por consola: `sistema.PruebaAdicionalesObraReportes` (31 pruebas).
