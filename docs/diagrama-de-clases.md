# Diagrama de clases

## 1. Dominio

Las clases que representan el negocio. Es el diagrama que corresponde a la Unidad 2.

```mermaid
classDiagram
    class Cancha {
        <<abstract>>
        +String TIPO_FUTBOL5$
        +String TIPO_PADEL$
        -int id
        -String nombre
        -double precioHora
        -boolean techada
        +crear(int, String, String, double, boolean) Cancha$
        +getTipo() String*
        +getCapacidad() int*
        +calcularPrecio(Horario) double*
        +toString() String
    }

    class CanchaFutbol5 {
        -int HORA_DESDE_QUE_SE_USA_LUZ$
        -double RECARGO_LUZ$
        -int CAPACIDAD$
        +getTipo() String
        +getCapacidad() int
        +calcularPrecio(Horario) double
    }

    class CanchaPadel {
        -double RECARGO_TECHADA$
        -int CAPACIDAD$
        +getTipo() String
        +getCapacidad() int
        +calcularPrecio(Horario) double
    }

    class Cliente {
        -int id
        -String nombre
        -String telefono
        -String email
        +toString() String
    }

    class Horario {
        -int horaInicio
        -int horaFin
        +getDuracionHoras() int
        +contiene(int) boolean
        +toString() String
    }

    class Reserva {
        +String ESTADO_CONFIRMADA$
        +String ESTADO_CANCELADA$
        -int id
        -String fecha
        -String estado
        +getPrecioTotal() double
        +estaCancelada() boolean
        +toString() String
    }

    Cancha <|-- CanchaFutbol5 : generalizacion
    Cancha <|-- CanchaPadel : generalizacion
    Reserva *-- Horario : parte de
    Reserva --> Cliente : asociacion
    Reserva --> Cancha : asociacion
```

### Las cuatro relaciones de la Unidad 2

| Relacion | Donde | Por que |
|---|---|---|
| **Generalizacion / herencia** | `Cancha` -> `CanchaFutbol5`, `CanchaPadel` | Las dos son canchas y comparten datos, pero cobran distinto |
| **Parte de (composicion)** | `Reserva` -> `Horario` | El horario no tiene tabla ni identidad propia: existe solo dentro de la reserva, y si la reserva se borra, se va con ella |
| **Asociacion** | `Reserva` -> `Cliente`, `Reserva` -> `Cancha` | El cliente y la cancha existen por su cuenta; la reserva los referencia |
| **Dependencia** | `Reserva` ..> ningun objeto propio, pero `calcularPrecio(Horario)` recibe un `Horario` como parametro | Una clase usa a otra sin guardarla como atributo (ver el diagrama de capas) |

### El polimorfismo, en una linea

`Reserva.getPrecioTotal()` hace `cancha.calcularPrecio(horario)`. No sabe si esa cancha es de futbol 5 o de padel: cada subclase responde con su propio calculo.

## 2. Excepciones

```mermaid
classDiagram
    class Exception {
        <<Java>>
    }

    class ReservaException {
        +ReservaException(String)
    }

    class HorarioOcupadoException
    class FueraDeHorarioComercialException
    class DuracionInvalidaException

    Exception <|-- ReservaException
    ReservaException <|-- HorarioOcupadoException
    ReservaException <|-- FueraDeHorarioComercialException
    ReservaException <|-- DuracionInvalidaException
```

Un solo `catch (ReservaException e)` en el `App` atrapa las tres. Eso es lo que permite la jerarquia.

## 3. Capas

Como se conectan las clases entre si. Muestra la **dependencia** y la **realizacion de interfaces**.

```mermaid
classDiagram
    direction LR

    class App {
        +main(String[])$
    }

    class ReservaService {
        -ReservaDAO reservaDAO
        -ClienteDAO clienteDAO
        -CanchaDAO canchaDAO
        +registrarReserva(...) double
        +construirGrilla(...) boolean[][]
        +calcularRecaudacionPorCancha(String) Map
    }

    class ClienteService {
        -ClienteDAO clienteDAO
    }

    class CanchaService {
        -CanchaDAO canchaDAO
    }

    class ReservaDAO {
        <<interface>>
        +guardar(Reserva)
        +listarTodas() List
        +listarPorFecha(String) List
        +buscarPorId(int) Optional
        +existeSuperposicion(int, String, Horario) boolean
        +cancelar(int) boolean
        +eliminar(int) boolean
    }

    class ClienteDAO {
        <<interface>>
    }

    class CanchaDAO {
        <<interface>>
    }

    class ReservaDAOImpl
    class ClienteDAOImpl
    class CanchaDAOImpl

    class Conexion {
        -String URL$
        -String USUARIO$
        -String PASSWORD$
        +obtenerConexion() Connection$
    }

    App ..> ReservaService : dependencia
    App ..> ClienteService : dependencia
    App ..> CanchaService : dependencia

    ReservaService --> ReservaDAO : asociacion
    ReservaService --> ClienteDAO : asociacion
    ReservaService --> CanchaDAO : asociacion
    ClienteService --> ClienteDAO : asociacion
    CanchaService --> CanchaDAO : asociacion

    ReservaDAO <|.. ReservaDAOImpl : realizacion
    ClienteDAO <|.. ClienteDAOImpl : realizacion
    CanchaDAO <|.. CanchaDAOImpl : realizacion

    ReservaDAOImpl ..> Conexion : dependencia
    ClienteDAOImpl ..> Conexion : dependencia
    CanchaDAOImpl ..> Conexion : dependencia
```

Lo importante del dibujo: las flechas de los service apuntan a las **interfaces**, no a las implementaciones. Por eso el service no sabe que detras hay MySQL.
