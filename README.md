# GestorCanchas

Sistema de reservas para un complejo de canchas de futbol 5 y padel. Aplicacion de consola en Java
con persistencia en MySQL a traves de JDBC.

Trabajo para la materia Programacion Orientada a Objetos (4006) - UCES, Tecnicatura en Programacion
de Sistemas.

## Que hace

- Alta, baja, modificacion y consulta de clientes.
- Listado de canchas, con su tipo, capacidad y precio por hora.
- Registro de reservas, validando que el horario este libre y dentro del horario comercial.
- Grilla de disponibilidad de un dia: canchas por franja horaria.
- Recaudacion de una fecha, discriminada por cancha.
- Cancelacion y eliminacion de reservas.

El precio de cada reserva no se guarda en la base: se calcula. Cada tipo de cancha lo calcula de
forma distinta.

## Requisitos

- JDK 17 o superior
- MySQL o MariaDB
- Maven (o Eclipse con su Maven embebido)

## Como ejecutarlo

1. Levantar MySQL.
2. Importar el script de la base:

   ```
   mysql -u root < canchas.sql
   ```

   Crea la base `gestor_canchas`, las tres tablas con sus claves foraneas y datos de prueba.

3. Si tu MySQL tiene contraseña de root, ajustar las constantes de
   `src/main/java/database/Conexion.java`.

4. Compilar y ejecutar:

   ```
   mvn clean package
   mvn exec:java -Dexec.mainClass=ar.edu.uces.gestorcanchas.App
   ```

   Desde Eclipse: importar como proyecto Maven existente y ejecutar `App` como Java Application.

## Estructura

```
canchas.sql                    script de la base
src/main/java/
  model/                       Cancha (abstracta), CanchaFutbol5, CanchaPadel,
                               Cliente, Reserva, Horario
  exception/                   ReservaException y sus tres subclases
  dao/                         una interfaz y una implementacion por entidad
  service/                     validaciones y reglas de negocio
  database/Conexion.java       obtencion de la conexion JDBC
  ar/edu/uces/gestorcanchas/
    App.java                   menu por consola
```

El flujo es `App` -> `Service` -> `DAO` (interfaz) -> `DAOImpl` -> `Conexion` -> MySQL. Cada capa tiene
una sola responsabilidad: el DAO solo habla SQL, el service solo valida reglas, el App solo habla con
el usuario.

## Modelo de datos

```
clientes(id, nombre, telefono, email)
canchas(id, nombre, tipo, precio_hora, techada)
reservas(id, fecha, hora_inicio, hora_fin, estado,
         cliente_id -> clientes.id,
         cancha_id  -> canchas.id)
```

`reservas` tiene dos claves foraneas. El estado es `CONFIRMADA` o `CANCELADA`: una reserva cancelada
no se borra, queda registrada y deja de ocupar el horario.

## Decisiones de diseño

**`Cancha` es abstracta.** Define los datos comunes y deja tres metodos abstractos: `getTipo()`,
`getCapacidad()` y `calcularPrecio(Horario)`. `CanchaFutbol5` y `CanchaPadel` los implementan distinto:

- Futbol 5 recorre hora por hora y aplica un recargo del 30% a partir de las 19, por la luz artificial.
- Padel multiplica el precio por la cantidad de horas y suma un 20% si la cancha es techada.

El resto del programa nunca sabe con que subclase esta trabajando: le pide el precio a una `Cancha` y
cada una responde con su propio calculo.

**La subclase la decide la base.** `Cancha.crear(...)` recibe la columna `tipo` del `ResultSet` y
devuelve la subclase correspondiente. Los DAO construyen `Cancha`, no `CanchaPadel` ni `CanchaFutbol5`.

**`Horario` es parte de `Reserva`.** No tiene tabla ni identidad propia: existe solo dentro de una
reserva. Encapsula las dos horas y la operacion `contiene(hora)`, que es lo que usa la grilla.

**La superposicion se valida en SQL.** Dos reservas se pisan cuando cada una empieza antes de que la
otra termine:

```sql
WHERE cancha_id = ? AND fecha = ? AND estado <> 'CANCELADA'
  AND hora_inicio < ?   -- hora de fin de la nueva
  AND hora_fin    > ?   -- hora de inicio de la nueva
```

Comparar solo las horas de inicio dejaria pasar una reserva que arranca en el medio de otra.

**Tres niveles de error.** `ReservaException` es la clase base de los errores de reserva, con tres
subclases: `HorarioOcupadoException`, `FueraDeHorarioComercialException` y `DuracionInvalidaException`.
El `App` las atrapa a todas con un solo `catch (ReservaException)`, y maneja por separado
`IllegalArgumentException` (dato mal ingresado) y `SQLException` (problema con la base).

**La fecha se maneja como texto en formato `AAAA-MM-DD`.** En la base la columna es `DATE`. En Java se
valida el formato con una expresion regular y se pasa como `String` al `PreparedStatement`.

## Diagramas

- [Diagrama de clases](docs/diagrama-de-clases.md) - modelo de dominio
- [Modelo de datos](docs/modelo-de-datos.md) - conceptual, logico y fisico
- [GestorCanchas.drawio](docs/GestorCanchas.drawio) - diagrama de clases, DER y modelo logico, editables en draw.io

## Colecciones usadas

| Coleccion | Donde | Para que |
|---|---|---|
| `List` / `ArrayList` | los tres DAO | devolver los resultados de un `SELECT` |
| `Map` / `HashMap` | `ReservaService.calcularRecaudacionPorCancha` | acumular el total por nombre de cancha |
| `Set` | `ReservaService.ESTADOS_VALIDOS` | validar el estado pedido al filtrar reservas |
| `Optional` | `buscarPorId` de los tres DAO | distinguir "no existe" sin devolver `null` |
| `boolean[][]` | `ReservaService.construirGrilla` | la grilla de canchas por franja horaria |
