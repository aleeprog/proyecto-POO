# RF06 - Como se divide entre Integrante 2 e Integrante 3

## Ya implementado (Integrante 2: ventas y pagos)

| Parte de RF06 | Donde esta |
|---------------|------------|
| Separacion valida por 15 dias; si vence sin firma pasa a **Desistida** y la unidad vuelve a **Disponible** | `Venta.actualizarEstado(fecha)` |
| Firma de contrato: al pagar la cuota inicial pasa a **Contrato Firmado** y la unidad a **Vendida** | `Venta.registrarPago(...)` |
| Pago de cuotas, **En Morosidad** con 3 cuotas vencidas, desembolso del banco | `Venta.registrarPago(...)`, `Venta.registrarDesembolsoBanco(...)` |
| Historial de cambios y cronograma de pagos | `Venta.getHistorial(i)`, `Venta.getCuota(i)` |
| Una venta Entregada o Desistida ya no se modifica | `Venta.esEstadoFinal()` |
| La unidad de una venta no se puede borrar ni cambiar de estado a mano | `GestionProyectos.modificarUnidad(...)` y `eliminarUnidad(...)` |

## Falta (Integrante 3: avance de obra, entrega y postventa)

1. **Avance de obra**: el Ingeniero Residente registra el % de cada partida (estructuras, albanileria,
   instalaciones y acabados) y se calcula el avance ponderado de cada torre.
2. **Entrega**: ya esta lista la regla. Solo hay que llamarla desde su ventana:

```java
// Buscar la venta de la unidad que se quiere entregar
Venta venta = GestionComercial.getGestionVentas()
        .buscarVentaActivaDeUnidad(sesion.buscarUnidad(codigoProyecto, codigoUnidad));

// torreAl100 = true si el avance ponderado de la torre es 100%
venta.marcarEntregada(torreAl100, Reloj.hoy());   // lanza ValidacionException con el motivo si no se puede
```

   - Si la torre no esta al 100% o hay saldo pendiente, lanza `ValidacionException` con el mensaje exacto.
   - Si se puede, la venta pasa a **Entregada** y la unidad real tambien (el Ingeniero tiene permiso).
   - `venta.puedeEntregarse()` sirve para habilitar o no el boton.
3. **Postventa**: observaciones de garantia del cliente (registrar y cerrar). La venta entregada da los datos del cliente con `venta.getCliente()`.

## Para RF04 (adicionales y paquetes) y RF08 (reportes)

- Las clases de adicional y paquete implementan `modelo.ventas.AdicionalVendible` y se conectan una vez con
  `GestionComercial.setProveedorAdicionales(...)`. Asi aparecen en la ventana de ventas y se descuenta su stock.
- Para los reportes: `GestionComercial.getGestionVentas().listar()` (ventas, asesor con `getAsesor()`, morosos con
  `contarCuotasVencidas`, `getMontoVencido`, `getMaxDiasAtraso`) y `listarComprobantes()` (ingresos por fecha).

Prueba de referencia: `sistema.PruebaGestionVentas`.
