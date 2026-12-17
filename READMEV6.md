#  Sistema de Gestión de Envíos (v6 — Evolución *Tell, Don't Ask*)

Sistema de logística que gestiona clientes, sucursales con colas de despacho, envíos con distintas modalidades de tarifa, trazabilidad auditable por fecha y sucursal, y un ciclo de vida estricto para cada paquete.

Esta **versión 6** representa la evolución arquitectónica del proyecto original, refactorizada para eliminar por completo las sentencias `if` / `else` y aplicar el principio **Tell, Don't Ask** en todo el dominio.
(Por que en una sobreescritura de archivos que hice borre parte de las ultimas correciones del tp4)

---

##  Características principales

* **Cero `if` y cero `else`** en todo el proyecto, ya que fue una de las causas por las cuales reinicimos el proyecto varias veces.

* **Principio *Tell, Don't Ask*:** los objetos no consultan el estado interno de otros para decidir qué hacer; delegan la validación y ejecución al objeto que ya posee los datos.

* **Trazabilidad completa:** cada movimiento (`RECIBIDO`, `DESPACHADO`, `ENTREGADO`) queda registrado con fecha/hora exacta y sucursal.

* **Despacho FIFO por sucursal:** los envíos salen en estricto orden de llegada mediante `Queue` (`ArrayDeque`).

* **Reglas de negocio protegidas:** máximo de 3 paquetes por envío, prevención de entregas duplicadas, imposibilidad de despachar desde una sucursal incorrecta y transiciones de estado polimórficas.

* **Comentarios orientados a clientes:** documentación Javadoc en español pensada para explicar el funcionamiento y las garantías del servicio en lenguaje de negocio.

---

##  Evolución: Original vs. v6

| Aspecto | Versión Original | Versión Modificada |
| :--- | :--- | :--- |
| **Control de flujo** | Validaciones explícitas con `if` | **Cero `if` / `else`** (polimorfismo en enums, `Optional`, `Objects.requireNonNull`) |
| **Toma de decisiones** | `Envio` y `Paquete` preguntaban estados antes de actuar | ***Tell, Don't Ask***: cada objeto valida y ejecuta su propia regla |
| **Extensibilidad** | Agregar un estado requería modificar condicionales | Agregar un estado en el `enum` obliga en compilación a definir sus reglas |
| **Datos de prueba** | 1 cliente, 2 sucursales, 1 envío | 3 clientes, 4 sucursales (Viedma, Bahía Blanca, Bs. As., Madrid), 4 envíos y tránsitos completos |

---

##  Red conceptual del sistema

```mermaid
flowchart TD
    RC[RegistroCentral]
    C[Cliente]
    E[Envio - Abstracta]
    EE[EnvioEstandar]
    EEx[EnvioExpress]
    EI[EnvioInternacional]
    P[Paquete]
    EP[EstadoPaquete]
    S[Sucursal]
    M[Movimiento]
    TM[TipoMovimiento]

    RC -->|registra y busca| C
    RC -->|registra y busca| S
    RC -->|registra y busca| E

    C -->|posee 0..N| E
    EE -->|hereda de| E
    EEx -->|hereda de| E
    EI -->|hereda de| E

    E -->|contiene 1..3| P
    P -->|ordena transición a| EP
    E -->|ordena validar a último| M
    M -->|delega regla a| TM
    M -->|ocurre en| S

    S -->|encola FIFO y ordena| E
    E -->|ordena cambiar etapa a| P
```

---

##  Estructura y rol de cada archivo

| Archivo | Rol | Qué garantiza / cómo funciona |
| :--- | :--- | :--- |
| `src/Cliente.java` | Entidad cliente | Almacena DNI, nombre, email y sus envíos asociados; permite mostrar el resumen de envíos y costos. |
| `src/Envio.java` | Núcleo del envío *(abstracta)* | Agrupa hasta 3 paquetes, registra el historial de movimientos y coordina recepción, despacho y entrega. |
| `src/EnvioEstandar.java` | Tarifa estándar | Calcula el costo final igual al `costoBase`. |
| `src/EnvioExpress.java` | Tarifa prioritaria | Calcula el costo final con un recargo del 50% (`costoBase * 1.5`). |
| `src/EnvioInternacional.java` | Tarifa internacional | Calcula el costo final duplicando el valor base (`costoBase * 2`). |
| `src/Paquete.java` | Bulto individual | Representa cada paquete y delega sus cambios de etapa (`preparar`, `distribuir`, `entregar`) a `EstadoPaquete`. |
| `src/EstadoPaquete.java` | Ciclo de vida *(enum)* | Define `RECIBIDO`, `PREPARACION`, `DISTRIBUCION` y `ENTREGADO`, validando transiciones con `transicionarA(...)`. |
| `src/Sucursal.java` | Nodo operativo | Administra una cola FIFO de despacho, valida su identidad (`validarMismaSucursal`) y ordena acciones sobre los envíos. |
| `src/Movimiento.java` | Registro auditable | Guarda fecha/hora, tipo de evento y sucursal, delegando las validaciones de operación en `TipoMovimiento`. |
| `src/TipoMovimiento.java` | Reglas de recorrido *(enum)* | Define polimórficamente qué operaciones están permitidas o prohibidas en `RECIBIDO`, `DESPACHADO` y `ENTREGADO`. |
| `src/RegistroCentral.java` | Repositorio en memoria | Gestiona y busca envíos y sucursales por clave (`HashMap`) y clientes mediante búsqueda secuencial por DNI. |
| `src/Main.java` | Simulación / Demo | Ejecuta el escenario completo con 3 clientes, 4 sucursales y 4 envíos mostrando recorridos, colas, estados y búsquedas. |

---

##  Escenario cargado en `Main.java`

* **Clientes:** 3 clientes registrados con distintos envíos asociados.
* **Sucursales:**
  * `S1` — Sucursal Central (Viedma)
  * `S2` — Hub (Bahía Blanca)
  * `S3` — Centro Logístico (Buenos Aires)
  * `S4` — Terminal Internacional (Madrid)
* **Envíos:** 4 envíos cubriendo las modalidades `EnvioEstandar`, `EnvioExpress` y `EnvioInternacional`.
* **Operaciones simuladas:** recepción y despacho respetando orden FIFO, tránsitos multi-sucursal, entregas confirmadas, envío pendiente en cola (`#1004`) y consultas en `RegistroCentral`.
