# Diagrama de clases - Clientes, ventas y facturacion (RF03, RF05, RF06, RF07)

Pega el bloque en https://mermaid.live para verlo y exportarlo como imagen (PNG/SVG).

```mermaid
classDiagram
    direction TB

    class CondicionCompra {
        <<interface>>
        +aplicarBeneficio(precioUnidad) double
        +getPorcentajeInicialMinimo() double
        +montoFinanciadoBanco(precioVenta) double
        +validarElegibilidad(precioUnidad) String
        +describirCondicion() String
    }
    class Imprimible {
        <<interface>>
        +generarTexto() String
    }
    class UnidadInmobiliaria {
        <<abstract>>
        -codigo: String
        -torre: int
        -piso: int
        -estado: String
        +calcularPrecio()* double
        +getTipo()* String
    }
    class AdicionalVendible {
        <<interface>>
        +getNombre() String
        +getPrecio() double
        +getCantidadDisponible() int
        +reservar()
        +liberar()
    }

    class Persona {
        <<abstract>>
        #dni: String
        #nombres: String
        #apellidos: String
        +getNombreCompleto() String
        +getDescripcion()* String
    }
    class Conyuge
    class Copropietario {
        +validar()
    }
    class Cliente {
        <<abstract>>
        -estadoCivil: String
        -telefono: String
        -correo: String
        -ingresoMensualFamiliar: double
        +getModalidad()* String
        +cuotaInicialMinima(precioVenta) double
        +validar()
        +requiereConyuge() boolean
    }
    class ClienteContado {
        +DESCUENTO = 0.05
        +aplicarBeneficio(p) double
    }
    class ClienteCredito {
        <<abstract>>
        -entidadFinanciera: String
        +getPorcentajeFinanciado()* double
        +montoFinanciadoBanco(pv) double
        +validar()
    }
    class ClienteCreditoHipotecario {
        +INICIAL_MINIMA = 0.10
        +FINANCIADO_BANCO = 0.80
    }
    class ClienteMivivienda {
        +BONO_BUEN_PAGADOR = 27400
        +VALOR_MAXIMO_VIVIENDA = 488800
        +validarElegibilidad(p) String
    }

    class RegistroEstadoUnidad {
        <<interface>>
        +cambiarEstado(proyecto, unidad, estado)
    }
    class CotizacionVenta {
        -precioUnidad: double
        -beneficio: double
        -totalAdicionales: double
        -precioVenta: double
        -montoBanco: double
        -inicialMinima: double
        -cuotaMensual: double
        -limiteCuota: double
    }
    class Venta {
        -correlativo$: int
        -nroContrato: int
        -estado: String
        -fechaSeparacion: LocalDate
        -cronograma: Cuota[]
        -comprobantes: Comprobante[]
        -copropietarios: Copropietario[]
        -historial: String[]
        +registrarPago(indice, tipo, ruc, razon, hoy) Comprobante
        +registrarDesembolsoBanco(...) Comprobante
        +actualizarEstado(hoy)
        +marcarEntregada(torreAl100, hoy)
        +getSaldoPendiente() double
        +contarCuotasVencidas(hoy) int
    }
    class Cuota {
        -tipo: String
        -vencimiento: LocalDate
        -monto: double
        -pagada: boolean
        +estaVencida(hoy) boolean
        +diasAtraso(hoy) long
        +calcularInteres(hoy) double
    }
    class Comprobante {
        <<abstract>>
        -numero: String
        -montoCapital: double
        -interesMoratorio: double
        +getTipo()* String
        #getDatosReceptor()* String
        +getIgv() double
        +getTotal() double
    }
    class Boleta {
        -correlativo$: int
    }
    class Factura {
        -correlativo$: int
        -ruc: String
        -razonSocial: String
        +validarDatos(ruc, razon)$
    }
    class EstadoCuenta {
        -precioTotal: double
        -igvTotal: double
        -pagado: double
        -cuotasVencidas: int
        -saldoPendiente: double
    }
    class GestionClientes {
        -clientes: Cliente[200]
        -cantidad: int
        +registrarCliente(c)
        +modificarCliente(dni, c)
        +eliminarCliente(dni)
        +buscarClientes(texto) Cliente[]
    }
    class GestionVentas {
        -ventas: Venta[300]
        -cantidad: int
        +registrarVenta(...) Venta
        +actualizarEstados(hoy)
        +listarComprobantes() Comprobante[]
    }

    Persona <|-- Cliente
    Persona <|-- Conyuge
    Persona <|-- Copropietario
    Cliente <|-- ClienteContado
    Cliente <|-- ClienteCredito
    ClienteCredito <|-- ClienteCreditoHipotecario
    ClienteCredito <|-- ClienteMivivienda
    CondicionCompra <|.. Cliente
    Comprobante <|-- Boleta
    Comprobante <|-- Factura
    Imprimible <|.. Comprobante
    Imprimible <|.. EstadoCuenta
    Imprimible <|.. CotizacionVenta

    Cliente o-- "0..1" Conyuge
    GestionClientes o-- "0..200" Cliente
    GestionVentas o-- "0..300" Venta
    Venta --> "1" Cliente
    Venta --> "1" UnidadInmobiliaria
    Venta o-- "0..3" Copropietario
    Venta o-- "0..10" AdicionalVendible
    Venta *-- "1" CotizacionVenta
    Venta *-- "1..26" Cuota
    Venta *-- "0..*" Comprobante
    EstadoCuenta ..> Venta
    Venta --> RegistroEstadoUnidad
```

Leyenda: `<|--` herencia, `<|..` implementa interfaz, `*--` composicion, `o--` agregacion,
`-->` asociacion, `..>` dependencia, `*` metodo abstracto, `$` estatico.
