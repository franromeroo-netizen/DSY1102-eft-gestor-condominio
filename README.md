# Gestor de Condominio

Aplicación de escritorio para administrar los residentes de un condominio
(propietarios y arrendatarios), calcular sus gastos comunes y registrar
multas. Desarrollada en **Java + JavaFX** con arquitectura **MVC**, patrón
**DAO/Repository** y persistencia en **MySQL**.

> Proyecto de la Evaluación Final Transversal (Encargo con Defensa) de la
> asignatura **DSY1102 – Programación Orientada a Objetos**, Duoc UC.

## Tabla de contenidos

- [Funcionalidades](#funcionalidades)
- [Guía de uso](#guía-de-uso)
- [Tecnologías](#tecnologías)
- [Requisitos previos](#requisitos-previos)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Reglas del negocio](#reglas-del-negocio)
- [Arquitectura](#arquitectura)
- [Cómo funciona por dentro](#cómo-funciona-por-dentro)
- [Modelo de datos](#modelo-de-datos)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Solución de problemas](#solución-de-problemas)
- [Equipo](#equipo)

## Funcionalidades

- **Registrar, modificar y eliminar** residentes (CRUD completo), con
  confirmación antes de eliminar.
- Dos tipos de residente: **Propietario** y **Arrendatario** (este último con
  período de alojamiento).
- **Tabla de residentes** con búsqueda en tiempo real por RUT, nombre,
  apellido, tipo o departamento.
- **Cálculo del total a pagar** según el tipo de residente (polimorfismo).
- **Ficha del residente** en una ventana secundaria: detalle de gastos fijos,
  recargo y multas.
- **Multas:** sumar una multa o fijar el monto acumulado, con guardado
  inmediato en la base de datos.
- **Indicadores** permanentes: cantidad de residentes y total a pagar
  acumulado.
- **Validación de formularios** con mensajes que indican qué corregir (RUT,
  teléfono, correo, fechas, etc.).
- Los datos **se conservan** al cerrar y volver a abrir la aplicación.

## Guía de uso

### Ventana principal: registro de residentes

Arriba se muestran los **indicadores** (cantidad de residentes y total a pagar
acumulado). Debajo está el **formulario** y, más abajo, el **buscador** y la
**tabla** de residentes. Un recuadro de mensajes al pie informa el resultado
de cada acción: verde si salió bien, azul si es informativo y rojo si hay un
error.

**Registrar un residente**

1. Elige el **tipo de residente**. Si es *Arrendatario*, se habilitan los
   campos de inicio y fin de alojamiento; si es *Propietario*, quedan
   deshabilitados.
2. Completa RUT, nombre, apellido, teléfono y correo, y elige el departamento
   de la lista (101 a 1004).
3. Presiona **Registrar**. Si hay un dato inválido o se incumple una regla del
   condominio, el mensaje indica qué corregir.

**Modificar un residente**

1. Haz clic en una fila de la tabla: sus datos pasan automáticamente al
   formulario (el RUT queda bloqueado, porque identifica al residente).
2. Cambia lo que necesites y presiona **Modificar**. Las multas acumuladas se
   conservan.

**Eliminar un residente:** selecciona una fila y presiona **Eliminar**; el
sistema pide confirmación antes de borrarlo.

**Buscar:** escribe en el cuadro *Buscar*. La tabla se filtra mientras
escribes, sin necesidad de un botón, por RUT, nombre, apellido, tipo o
departamento.

**Limpiar:** vacía el formulario y quita la selección de la tabla.

### Ventana secundaria: ficha del residente

Al seleccionar un residente y presionar **Ver ficha / gastos** se abre una
ventana con:

- **Datos del residente:** RUT, nombre, tipo, departamento, período de
  alojamiento, teléfono y correo.
- **Gastos mensuales fijos:** gasto común, luz, agua, subtotal y, solo para
  arrendatarios, el recargo del 10 %.
- **Multas acumuladas:** escribe un monto (por ejemplo `25000` o `$25.000`) y
  elige:
  - **Sumar multa:** agrega el monto a lo acumulado.
  - **Fijar monto acumulado:** reemplaza el acumulado por el monto escrito
    (con `0` se borran las multas).
- **Total a pagar:** se recalcula y se guarda en la base de datos al instante.

### Ejemplo de cálculo

- **Propietario sin multas:** $105.000 de gastos fijos, sin recargo y sin
  multas. Total: **$105.000**.
- **Arrendatario sin multas:** $105.000 de gastos fijos más $10.500 de
  recargo (10 %). Total: **$115.500**.
- **Propietario con una multa de $25.000:** $105.000 de gastos fijos más
  $25.000 de multa. Total: **$130.000**.

## Tecnologías

| Herramienta                      | Versión   |
|----------------------------------|-----------|
| Java (JDK)                       | 21        |
| JavaFX (controls, fxml)          | 21.0.6    |
| Maven (incluye wrapper `mvnw`)   | —         |
| MySQL / MariaDB (ej.: XAMPP)     | 8.x / 10.x|
| MySQL Connector/J                | 8.4.0     |

## Requisitos previos

1. **JDK 21** instalado y configurado (`java -version` debe mostrar 21).
2. **MySQL** o **XAMPP** (con el módulo MySQL) funcionando en
   `localhost:3306`.
3. **Git** para clonar el repositorio.

No es necesario instalar Maven: el proyecto incluye el *wrapper* (`mvnw`).

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/franromeroo-netizen/DSY1102-eft-gestor-condominio.git
cd DSY1102-eft-gestor-condominio
```

### 2. Crear la base de datos

1. Inicia **MySQL** (en XAMPP: botón *Start* del módulo MySQL).
2. Abre `http://localhost/phpmyadmin`, entra a la pestaña **SQL**, pega el
   contenido de
   [`script/GESTORCONDOMINIO_mysql.sql`](script/GESTORCONDOMINIO_mysql.sql)
   y ejecútalo.

> ⚠️ El script comienza con `DROP DATABASE IF EXISTS condominio;`, por lo que
> **elimina y recrea** la base `condominio`. Si ya tenías datos en ella, se
> perderán.

El script crea las tablas `tipo_persona`, `departamento`, `persona` y
`arriendo`, e inserta los 2 tipos de residente y los 40 departamentos
(10 pisos × 4).

### 3. Configurar la conexión (solo si es necesario)

Los parámetros están centralizados en
[`ConexionBD.java`](src/main/java/cl/condominio/app/gestorcondominio/conexion/ConexionBD.java)
y vienen con los valores por defecto de XAMPP:

| Parámetro          | Valor            |
|--------------------|------------------|
| Servidor y puerto  | `localhost:3306` |
| Base de datos      | `condominio`     |
| Usuario            | `root`           |
| Contraseña         | *(vacía)*        |

Si tu MySQL usa otros datos, modifica las constantes `URL`, `USUARIO` y
`CLAVE` de esa clase.

### 4. Ejecutar la aplicación

Desde la carpeta del proyecto:

```bash
# Linux / macOS
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

También se puede ejecutar desde el IDE (IntelliJ IDEA) corriendo la clase
`Launcher`.

## Reglas del negocio

**Gastos mensuales fijos (todos los residentes):**

| Concepto      | Monto        |
|---------------|--------------|
| Gasto común   | $80.000      |
| Luz           | $15.000      |
| Agua          | $10.000      |
| **Subtotal**  | **$105.000** |

**Total a pagar:**

- **Propietario:** subtotal + multas acumuladas.
- **Arrendatario:** subtotal + recargo por arriendo (10 % del subtotal) +
  multas acumuladas.

**Restricciones del condominio:**

- Un RUT solo puede estar registrado una vez (un residente, un departamento).
- Un departamento solo puede tener un residente.
- El condominio tiene 40 departamentos (101–104, 201–204, … , 1001–1004).
- El RUT no se puede modificar una vez registrado.

**Validaciones del formulario:**

- **RUT:** formato `12345678-5` (7 u 8 dígitos, guion y dígito verificador
  o `K`).
- **Teléfono:** 9 dígitos que comienzan con 9 (acepta `+56`), por ejemplo
  `+56912345678`.
- **Correo:** formato válido, por ejemplo `nombre@correo.cl`.
- **Fechas (arrendatario):** formato `dd/MM/aaaa`, fecha real, y fin posterior
  al inicio.
- **Nombre y apellido:** obligatorios, máximo 50 caracteres.

## Arquitectura

El proyecto separa responsabilidades en capas:

```
Vista (FXML) → Controlador → Repository → DAO (interfaz) → DAO JDBC → MySQL
```

- **Modelo (OOP):** `Persona` es una clase abstracta que implementa la
  interfaz `Calculable`. `Propietario` y `Arrendatario` heredan de ella y
  redefinen `calcularTotalAPagar()` con su propia regla (**herencia,
  abstracción y polimorfismo**). Los atributos son privados con getters y
  setters (**encapsulamiento**).
- **Vista y controlador (MVC):** las vistas se definen en FXML y cada una
  tiene su controlador (`PrincipalController`, `DetalleController`). La tabla
  se alimenta de una `ObservableList` con filtrado dinámico, y los datos se
  transfieren entre controladores al abrir la ficha.
- **DAO/Repository:** `PersonaDAO` define el contrato; `PersonaJdbcDAO` lo
  implementa con JDBC; `PersonaRepository` centraliza las operaciones y aplica
  las reglas del condominio. **Los controladores solo interactúan con el
  Repository.**
- **Persistencia:** todas las consultas usan **sentencias parametrizadas**
  (`PreparedStatement`) y las escrituras que afectan más de una tabla se
  ejecutan en **transacciones**. `ConexionBD` centraliza los datos de
  conexión.
- **Excepciones:** los errores de datos se informan con
  `IllegalArgumentException` y los de base de datos con
  `PersistenciaException`, ambos mostrados al usuario con mensajes claros.

## Cómo funciona por dentro

### Qué hace cada clase

- **`Persona`:** clase abstracta con los datos comunes de un residente (RUT,
  nombre, correo, teléfono, departamento y multas). Obliga a las clases hijas
  a definir su tipo y entrega por defecto "No aplica" como período de
  alojamiento.
- **`Propietario`:** hereda de `Persona`. Su total a pagar es: gastos fijos +
  multas.
- **`Arrendatario`:** hereda de `Persona`. Agrega el período de alojamiento
  (con la validación de que el fin sea posterior al inicio) y calcula su total
  como: gastos fijos + recargo del 10 % + multas.
- **`Calculable`:** interfaz con un único método, `calcularTotalAPagar()`. Es
  el contrato que cumple todo lo que se puede cobrar.
- **`GastosComunes`:** concentra los montos fijos (gasto común, luz, agua), el
  porcentaje de recargo y el formateo de montos al estilo chileno
  (`$105.000`).
- **`Departamento`:** representa un departamento (número y piso). Se usa para
  generar los 40 departamentos disponibles.
- **`PrincipalController`:** controla la ventana principal: lee y valida el
  formulario, responde a los botones, filtra la tabla y actualiza los
  indicadores.
- **`DetalleController`:** controla la ficha del residente: muestra los gastos
  y gestiona las multas.
- **`PersonaDAO`:** interfaz que define qué operaciones existen sobre la base
  de datos (obtener, insertar, actualizar y eliminar).
- **`PersonaJdbcDAO`:** implementación del DAO con JDBC y MySQL. Es la única
  clase que contiene sentencias SQL.
- **`PersonaRepository`:** mantiene la lista de residentes en memoria, aplica
  las reglas del condominio y pide al DAO que guarde los cambios.
- **`ConexionBD`:** guarda los datos de conexión y entrega conexiones a la
  base de datos.
- **`PersistenciaException`:** excepción propia para los errores de acceso a
  la base de datos.
- **`App` y `Launcher`:** arman las dependencias, cargan la vista principal y
  arrancan JavaFX.

### Qué pasa cuando se registra un residente

1. **`App`** crea el repositorio con su DAO concreto y se lo entrega al
   controlador. Así, el controlador nunca conoce el DAO ni el SQL.
2. Al abrir la ventana, el controlador pide al repositorio que **cargue** los
   residentes desde MySQL y los muestra en la tabla.
3. Al presionar **Registrar**, `PrincipalController` lee el formulario,
   valida cada campo y crea un objeto `Propietario` o `Arrendatario`, según el
   tipo elegido.
4. El **repositorio** revisa las reglas del condominio (RUT y departamento no
   repetidos).
5. El **DAO** guarda la persona en una transacción: inserta en `persona` y, si
   es arrendatario, también en `arriendo`. Si algo falla, se revierte todo
   (*rollback*).
6. Solo si la base de datos respondió bien, el residente se agrega a la lista
   en memoria. Así la pantalla y la base nunca quedan desincronizadas.
7. El controlador actualiza la tabla y los indicadores, limpia el formulario y
   muestra el mensaje de éxito.

Si cualquier paso falla, el usuario ve un mensaje de error claro y no se
pierde ni se guarda información a medias.

### Decisiones de diseño

- **Clase abstracta + interfaz:** `Persona` comparte los datos comunes y evita
  repetir código; `Calculable` expresa que todo residente sabe calcular su
  total, sin importar cómo.
- **Polimorfismo:** la tabla y los indicadores recorren una lista de
  `Persona` y llaman a `calcularTotalAPagar()` sin preguntar el tipo; cada
  objeto aplica su propia regla. Agregar un nuevo tipo de residente no obliga
  a modificar ese código.
- **Repository sobre DAO:** el controlador solo habla con el repositorio, y el
  repositorio solo conoce la interfaz del DAO. Si cambiara la base de datos,
  bastaría con una nueva implementación del DAO.
- **Guardar primero, actualizar la memoria después:** evita que la aplicación
  muestre datos que no existen en la base.
- **Transacciones:** un arrendatario se compone de dos tablas, por lo que se
  guarda completo o no se guarda.
- **Sentencias parametrizadas:** ningún valor se concatena en el SQL, lo que
  protege la integridad y seguridad de los datos.
- **Dos tipos de error:** `IllegalArgumentException` para datos inválidos o
  reglas incumplidas, y `PersistenciaException` para fallos de base de datos;
  el controlador los captura por separado.
- **Colecciones tipadas:** `List<Persona>` en el repositorio, y
  `ObservableList`, `FilteredList` y `SortedList` en la vista para que la
  tabla se actualice y filtre sola.
- **Sobrecarga de métodos:** `crearDesdeFormulario()` crea un residente nuevo
  sin multas, y `crearDesdeFormulario(double multas)` conserva las multas al
  modificar.

## Modelo de datos

```mermaid
erDiagram
    tipo_persona ||--o{ persona : "clasifica"
    departamento ||--o| persona : "aloja"
    persona ||--o| arriendo : "tiene"

    tipo_persona {
        int id_tipo PK
        varchar descripcion UK
    }
    departamento {
        int numero PK
        int piso
    }
    persona {
        varchar run PK
        int id_tipo FK
        varchar nombre
        varchar apellido
        varchar correo
        int numero_contacto
        int numero_departamento FK, UK
        decimal multas_acumuladas
    }
    arriendo {
        varchar run PK, FK
        date fecha_inicio
        date fecha_fin
    }
```

- `tipo_persona`: catálogo (1 = Propietario, 2 = Arrendatario).
- `arriendo`: solo los arrendatarios tienen una fila; se elimina
  automáticamente si se elimina la persona (`ON DELETE CASCADE`).

## Estructura del proyecto

```
.
├── pom.xml
├── mvnw / mvnw.cmd
├── script/
│   └── GESTORCONDOMINIO_mysql.sql      # Script de la base de datos
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── cl/condominio/app/gestorcondominio/
    │       ├── App.java                # Punto de entrada JavaFX
    │       ├── Launcher.java
    │       ├── conexion/               # ConexionBD
    │       ├── controller/             # Principal y Detalle
    │       ├── dao/                    # DAO, JDBC, Repository, Exception
    │       └── modelo/                 # Persona, Propietario, Arrendatario,
    │                                   # Calculable, GastosComunes,
    │                                   # Departamento
    └── resources/cl/condominio/app/gestorcondominio/
        ├── principal.fxml              # Vista principal
        ├── detalle.fxml                # Ficha del residente
        └── estilos.css                 # Hoja de estilos
```

## Solución de problemas

- **Al abrir aparece "No se pudieron cargar los residentes desde la base de
  datos":** MySQL no está encendido, la base `condominio` no existe o los
  datos de `ConexionBD` no coinciden. Inicia MySQL y ejecuta el script.
- **`Communications link failure`:** el servidor MySQL no está disponible en
  `localhost:3306`.
- **`Access denied for user 'root'`:** el usuario o la contraseña de
  `ConexionBD` no coinciden con tu MySQL.
- **No se puede registrar ni modificar nada:** los datos no se cargaron al
  iniciar. Corrige la conexión y reinicia la aplicación.
- **`El departamento X ya está ocupado`:** cada departamento admite un solo
  residente.
- **Error de versión de Java al compilar:** verifica que `java -version`
  muestre la versión 21.

## Equipo

| Integrante   | GitHub                                                        |
|--------------|---------------------------------------------------------------|
| Integrante 1 | [franromeroo-netizen](https://github.com/franromeroo-netizen) |
| Integrante 2 | [Alex666-999](https://github.com/Alex666-999)                 |

Asignatura DSY1102 – Programación Orientada a Objetos · Duoc UC · 2026
