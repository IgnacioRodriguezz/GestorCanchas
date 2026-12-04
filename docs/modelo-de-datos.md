# Modelo de datos

Tres niveles: conceptual, logico y fisico.

## 1. Modelo conceptual (entidad-relacion)

```mermaid
erDiagram
    CLIENTE ||--o{ RESERVA : "realiza"
    CANCHA  ||--o{ RESERVA : "se reserva en"

    CLIENTE {
        int id PK
        string nombre
        string telefono
        string email
    }

    CANCHA {
        int id PK
        string nombre
        string tipo
        double precio_hora
        boolean techada
    }

    RESERVA {
        int id PK
        date fecha
        int hora_inicio
        int hora_fin
        string estado
        int cliente_id FK
        int cancha_id FK
    }
```

### Cardinalidades

| Relacion | Lectura |
|---|---|
| `CLIENTE 1 : N RESERVA` | Un cliente puede tener muchas reservas. Una reserva pertenece a un solo cliente. |
| `CANCHA 1 : N RESERVA` | Una cancha puede tener muchas reservas. Una reserva ocupa una sola cancha. |

`RESERVA` es la tabla que relaciona las otras dos. Tiene atributos propios (fecha, horario, estado), asi que no es una simple tabla intermedia: es una entidad por derecho propio.

## 2. Modelo logico (relacional)

Notacion: la clave primaria va subrayada, la foranea marcada con FK.

```
clientes( id, nombre, telefono, email )
          --
          PK: id

canchas( id, nombre, tipo, precio_hora, techada )
         --
         PK: id

reservas( id, fecha, hora_inicio, hora_fin, estado, cliente_id, cancha_id )
          --                                        FK          FK
          PK: id
          FK: cliente_id -> clientes(id)
          FK: cancha_id  -> canchas(id)
```

### Normalizacion

Las tres tablas estan en **3FN**:

| Forma normal | Por que se cumple |
|---|---|
| **1FN** | Todos los atributos son atomicos. No hay listas ni campos repetidos. |
| **2FN** | Las claves primarias son simples (un solo `id`), asi que no puede haber dependencia parcial. |
| **3FN** | Ningun atributo no clave depende de otro atributo no clave. El nombre y el precio de la cancha viven en `canchas`, no repetidos en cada reserva. |

El precio total de una reserva **no se almacena**: es un dato derivado del precio de la cancha y del horario, y guardarlo seria redundancia. Se calcula en Java, en `calcularPrecio(Horario)`.

## 3. Modelo fisico (MySQL)

### clientes

| Columna | Tipo | Restricciones |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| nombre | VARCHAR(60) | NOT NULL |
| telefono | VARCHAR(30) | NOT NULL |
| email | VARCHAR(80) | acepta NULL |

### canchas

| Columna | Tipo | Restricciones |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| nombre | VARCHAR(40) | NOT NULL |
| tipo | VARCHAR(10) | NOT NULL - `FUTBOL5` o `PADEL` |
| precio_hora | DOUBLE | NOT NULL |
| techada | TINYINT(1) | NOT NULL, DEFAULT 0 |

### reservas

| Columna | Tipo | Restricciones |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| fecha | DATE | NOT NULL |
| hora_inicio | INT | NOT NULL |
| hora_fin | INT | NOT NULL |
| estado | VARCHAR(15) | NOT NULL, DEFAULT `'CONFIRMADA'` |
| cliente_id | INT | NOT NULL, FK -> clientes(id) |
| cancha_id | INT | NOT NULL, FK -> canchas(id) |

Motor **InnoDB** en las tres: es el unico motor de MySQL que respeta las claves foraneas. Con MyISAM el `FOREIGN KEY` se acepta en el `CREATE TABLE` pero no se controla nada.

El script completo esta en [`canchas.sql`](../canchas.sql).

## 4. Del modelo de datos a las clases

La correspondencia no es uno a uno, y esa diferencia es lo interesante:

| En la base | En Java | Por que no coincide |
|---|---|---|
| `clientes` | `Cliente` | Uno a uno |
| `canchas` | `Cancha` + `CanchaFutbol5` + `CanchaPadel` | Una tabla, tres clases. La columna `tipo` decide que subclase se instancia. La base no sabe de herencia; el codigo si. |
| `reservas` | `Reserva` + `Horario` | Una tabla, dos clases. Las columnas `hora_inicio` y `hora_fin` se agrupan en un objeto `Horario`, porque siempre se usan juntas. |
| `cliente_id`, `cancha_id` | `Reserva.cliente`, `Reserva.cancha` | En la base hay numeros; en Java hay objetos completos. El DAO hace el `JOIN` y arma el grafo. |

Esta distancia entre tablas y objetos es lo que un ORM resolveria automaticamente. Aca se resuelve a mano, en los metodos `construirReserva` y `Cancha.crear` del paquete `dao`.
