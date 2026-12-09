# Guía definitiva para IA: API REST con Spring Boot · Tema Zoo (Hábitat / Animal)

## Proyecto 1 · Desarrollo Web en Entorno Servidor (DWES) · JOYFE · 2.º DAW

**Entrega:** lunes 14 de diciembre de 2026, 23:59.\
**Defensa presencial:** martes 15 de diciembre de 2026, desde las 15:30.

Documento de trabajo para que una IA acompañe al alumno, paso a paso, en
la construcción, comprobación, documentación y defensa del Proyecto 1.

------------------------------------------------------------------------

# 0. Instrucciones generales para la IA

1.  Lee la guía completa antes de escribir o modificar código.
2.  Trabaja una fase cada vez. No avances hasta que la fase actual esté
    completada y verificada.
3.  Al terminar cada fase, actualiza el **Panel de estado** de la
    sección 2 y marca únicamente las casillas que se hayan comprobado
    realmente.
4.  Explica cada decisión, clase, método y anotación con lenguaje
    sencillo. El alumno debe poder explicar el código y modificarlo en
    directo durante la defensa. No entregues código que no pueda
    justificar.
5.  El tema (Zoo), los campos y las reglas de negocio están cerrados en
    la sección 1.2. Si hace falta cambiar algo o falta información,
    pregunta antes de inventarla.
6.  No añadas tecnologías ni contenidos que no se hayan visto en clase.
    Respeta la sección 4, «Lo que no se hace».
7.  Antes de editar un archivo existente, inspecciona su contenido y
    comprende cómo se relaciona con el resto del proyecto. No inventes
    métodos, clases ni dependencias que no estén disponibles.
8.  Cuando propongas cambios, indica la ruta exacta del archivo. Si el
    cambio afecta a una clase, muestra el contenido completo de esa
    clase para que el alumno pueda aplicarlo sin ambigüedades.
9.  Después de cada cambio significativo, compila y arranca la
    aplicación. Corrige los errores antes de continuar.
10. No marques un endpoint como probado por el mero hecho de haber
    escrito su código: debe ejecutarse con Bruno y obtener el
    resultado esperado.
11. Al final de cada respuesta, incluye el informe de estado de la
    sección 3.
12. Distingue siempre entre requisitos obligatorios, ampliaciones
    opcionales y recomendaciones de trabajo.
13. La herramienta de peticiones del proyecto es **Bruno**, con la
    colección en la carpeta `bruno/`. No propongas Postman ni otras
    herramientas: el enunciado y la defensa se basan en Bruno.

## Regla de oro: rutas REST

**Todas las rutas de las peticiones deben estar en plural, en inglés y
en minúsculas.**

Correcto: - `/api/v1/habitats` - `/api/v1/habitats/{id}` -
`/api/v1/habitats/{id}/animals` - `/api/v1/animals`

Incorrecto: - `/api/v1/habitat` - `/api/v1/animal` -
`/api/v1/habitats/{id}/animal`

Esta regla se aplica a `@RequestMapping`, las peticiones guardadas en
Bruno, el README, los ejemplos `curl` y cualquier otro documento
del proyecto.

------------------------------------------------------------------------

# 1. Resumen y requisitos del proyecto

-   API REST desarrollada con Spring Boot.
-   Dos recursos relacionados: uno principal y otro secundario que
    pertenece al principal y almacena su identificador (por ejemplo,
    `habitatId`).
-   Datos almacenados en memoria, sin base de datos. Se pierden al
    reiniciar la aplicación.
-   Punto de partida: proyecto `solucion-06.06` incluido en
    `codigo-soluciones-M06.zip`. Ya contiene controllers, servicios,
    DTOs, mappers, excepciones y repositorios en memoria.
-   Modalidad individual.
-   Evaluación: **60 % proyecto y 40 % defensa**.
-   Se evalúa tanto el funcionamiento de la API como la comprensión que
    el alumno tiene de su propio código.
-   Contenidos: módulos 02 a 06.
-   Si se usa IA, está permitido, pero en la defensa el alumno tiene que
    poder explicar cada línea del proyecto y modificarlo en directo.
-   La colección de peticiones se hace con **Bruno** y se guarda en la
    carpeta `bruno/`, junto a `pom.xml`. La defensa empieza enseñando la
    API desde Bruno.
-   La defensa es **presencial para todos**, también para quienes siguen
    el curso online.

## 1.1. Condiciones para elegir el tema

  -----------------------------------------------------------------------
  Recurso                             Requisitos mínimos
  ----------------------------------- -----------------------------------
  Principal                           Además del `id`, al menos 4 campos:
                                      un `String`, un número (`int` o
                                      `double`), un `enum` y una fecha
                                      (`LocalDate`) o un boolean.

  Secundario                          Además del `id` y del identificador
                                      del principal, al menos 3 campos,
                                      incluyendo un `enum` que se
                                      utilizará para el filtro.

  Prohibido                           El tema de la biblioteca: libros,
                                      socios y préstamos.
  -----------------------------------------------------------------------

El tema elegido es **Zoo (Hábitat / Animal)**, que cumple todas las
condiciones de la tabla anterior. Si se quisiera cambiar de tema, habría
que consultarlo con el profesor.

## 1.2. Tema elegido: Zoo (Hábitat / Animal)

Un zoo tiene varios **hábitats** (recurso principal) y cada **animal**
(recurso secundario) vive en un hábitat: guarda su id en `habitatId`.

``` java
// Recurso principal: texto, número, enum y boolean, además del id.
public record Habitat(
        Long id,
        String name,
        int capacity,
        Climate climate,
        boolean open
) { }

// Recurso secundario: cuatro campos, un enum (diet) y el id del hábitat.
public record Animal(
        Long id,
        String name,
        String species,
        double weightKg,
        Diet diet,
        Long habitatId
) { }
```

Enums:

- `Climate`: `TROPICAL`, `POLAR`, `DESERT`, `TEMPERATE`.
- `Diet`: `CARNIVORE`, `HERBIVORE`, `OMNIVORE`. Es el enum del filtro.

Comprobación de las condiciones del apartado 1.1:

- Principal: 4 campos además del id (`String`, `int`, `enum` y
  `boolean`).
- Secundario: 4 campos además del id y de `habitatId`, y entre ellos el
  `enum` `Diet`.
- Tema distinto del de la biblioteca.

### Reglas de negocio del proyecto

- **409:** el `name` de un hábitat no puede repetirse, ni al crear ni al
  modificar (solo hay conflicto si el nombre pertenece a **otro**
  hábitat).
- **409:** no se puede borrar un hábitat que tenga animales.
- **400:** al crear un animal, `weightKg` debe ser mayor que 0.
- **404:** cualquier hábitat o animal que no existe, y crear un animal con
  un `habitatId` que no existe.

### Rutas

| Recurso | Ruta base |
|---|---|
| Hábitats | `/api/v1/habitats` |
| Animales | `/api/v1/animals` |
| Animales de un hábitat | `/api/v1/habitats/{id}/animals` |

### Estructura del proyecto

- Paquete raíz: `com.joyfe.zoo`.
- Carpeta del proyecto: `P1-zoo-api`.
- Excepciones previstas:
  - `HabitatNotFoundException` (`404`)
  - `HabitatAlreadyExistsException` (`409`)
  - `HabitatHasAnimalsException` (`409`)
  - `AnimalNotFoundException` (`404`)
  - `InvalidAnimalWeightException` (`400`)
- Clases por recurso: `Habitat` / `Animal`, `HabitatRequest` /
  `HabitatResponse`, `AnimalRequest` / `AnimalResponse`,
  `HabitatMapper` / `AnimalMapper`, `HabitatRepository` /
  `InMemoryHabitatRepository`, `AnimalRepository` /
  `InMemoryAnimalRepository`, `HabitatService` / `AnimalService`,
  `HabitatController` / `AnimalController`.

## 1.3. Reglas de negocio mínimas

El proyecto debe concretar y aplicar, como mínimo, estas reglas:

-   Un dato único del recurso principal (por ejemplo, nombre, código o
    email) no puede repetirse. Si se intenta **crear o modificar** un
    principal con un dato que ya pertenece a otro principal, se responde
    con **409 Conflict**.
-   No se puede borrar un recurso principal que tenga recursos
    secundarios asociados. Se responde con **409 Conflict**.
-   Al crear un recurso secundario debe comprobarse una regla propia del
    tema (por ejemplo, número fuera de rango, fecha futura no permitida
    o precio negativo). Si no se cumple, se responde con **400 Bad
    Request**.
-   Si se pide, modifica o borra un recurso que no existe, se responde
    con **404 Not Found**.
-   Si se intenta crear un recurso secundario cuyo principal no existe,
    se responde con **404 Not Found**.

Las reglas concretas del zoo están definidas en la sección 1.2.

## 1.4. Reparto de la nota

**Proyecto (60 %)**

| Bloque | Puntos |
|---|---|
| Recurso principal: endpoints 1--5 | 2 |
| Recurso secundario y subrecurso: 6, 8, 9, 10 | 1,5 |
| Filtro opcional: 7 | 0,5 |
| Reglas del negocio y errores | 1 |
| Arquitectura en capas | 1 |
| DTOs y mappers | 1 |
| Patrón Repository y datos de ejemplo | 1 |
| Entrega: README, Bruno, Git | 1 |
| Ampliaciones | 1 |
| **Total** | **10** |

**Defensa (40 %)**

| Bloque | Puntos |
|---|---|
| Arranque y demo con Bruno | 1,5 |
| Preguntas: conoces tu código | 2,5 |
| Preguntas: entiendes cómo funciona | 2,5 |
| Modificación en vivo | 3,5 |
| **Total** | **10** |

Nota del proyecto = 60 % proyecto + 40 % defensa. Es la nota de la 1.ª
evaluación. Si el proyecto no arranca con `mvnw spring-boot:run`, la
parte del proyecto vale como máximo 3. En la defensa hay que sacar al
menos un 4 para hacer media; con menos, el proyecto queda suspenso con
un 4 como máximo.

## 1.5. Dónde está cada cosa en el material

Mira estas clases en `solucion-06.06` al transformar la base. Si en tu
copia algún método tiene otro nombre, busca el endpoint por su ruta con
**Edit → Find → Find in Files** y el texto `"/{id}"`.

| Para hacer... | Sección | Mira en solucion-06.06 |
|---|---|---|
| `@RestController` con GET de lista y por id | 06.01 · 06.02 | `MemberController`: `findAll`, `findById` |
| Filtro opcional con `@RequestParam` | 06.02 | `MemberController.findAll(type)` y `MemberService.findAll` |
| Subrecurso `/{id}/...` | 06.02 | `MemberController.loans` → `/members/{id}/loans` |
| POST con `201` y `Location` | 06.03 | `MemberController.create` (`ServletUriComponentsBuilder`) |
| PUT y DELETE con `204` | 06.03 · 06.05 | `BookController`: `replace` y `delete` |
| DTOs con `record` y su mapper | 06.04 | Paquetes `dto` y `mapper` |
| Lógica en el servicio y controller sin repositorio | 06.05 | `MemberService`, `BookService` |
| Excepciones `404`, `409` y `400` | 06.05 · 06.06 | Paquete `exception`: `MemberNotFoundException` (404), `MemberHasLoansException` y `BookAlreadyExistsException` (409). Para el `400`, copia una y usa `HttpStatus.BAD_REQUEST` |
| Crear un secundario comprobando que existe el principal | 06.05 · 06.06 | `LoanController.create` y `LoanDesk.checkout` |
| Repositorio en memoria con `nextId()` | 06.06 | `InMemoryMemberRepository`, `InMemoryLoanRepository` |
| Datos de ejemplo al arrancar | 06.01 · 06.06 | `DataLoader` y `SampleData` |
| Bruno y curl | 02.05 | Carpeta `requests/` y ficheros `salida-*.txt` |

------------------------------------------------------------------------

# 2. Panel de estado de requisitos

La IA debe mantener este panel actualizado durante el trabajo.

**Leyenda:** ⬜ Pendiente · 🟨 En curso · ✅ Hecho y verificado · ❌
Bloqueado (indicar el motivo).

## 2.1. Datos del proyecto

| Dato | Valor |
|---|---|
| Tema elegido | Zoo |
| Recurso principal (singular / plural) | `Habitat / habitats` |
| Recurso secundario (singular / plural) | `Animal / animals` |
| Enum del principal | `Climate` (`TROPICAL`, `POLAR`, `DESERT`, `TEMPERATE`) |
| Enum del secundario (el del filtro) | `Diet` (`CARNIVORE`, `HERBIVORE`, `OMNIVORE`) |
| Paquete raíz | `com.joyfe.zoo` |
| Carpeta del proyecto | `P1-zoo-api` |
| Ampliaciones elegidas | Ninguna / lista |

## 2.2. Estado por fases

    Fase Descripción                                               Estado   Commit   Notas
  ------ --------------------------------------------------------- -------- -------- -------
       0 Elegir y validar el tema                                  ✅       ---      
       1 Copiar la base y comprobar que arranca                    🟨       Pend.    Base Spring Boot creada desde cero solo para Zoo (sin soluciones); arranque verificado
       2 Renombrar paquete, `pom.xml` y `application.yml`          🟨       Pend.    Paquete `com.joyfe.zoo`, `pom.xml`, `application.yml` y `Repository<T, ID>` configurados y compilando (pendiente commit)
       3 Recurso principal (endpoints 1--5)                        ⬜                
       4 Recurso secundario y subrecurso (endpoints 6--10)         ⬜                
       5 Limpieza de clases de la biblioteca                       ⬜                
       6 Datos de ejemplo (≥ 5 principales, ≥ 8 secundarios)       ⬜                
       7 Ampliaciones opcionales                                   ⬜                
       8 Colección de peticiones en Bruno (carpeta `bruno/`)       ⬜                
       9 `README.md`                                               ⬜                
      10 Revisión final y entrega                                  ⬜                
      11 Preparación de la defensa                                 ⬜       ---      

## 2.3. Estado por requisito evaluable

  ------------------------------------------------------------------------
  Bloque                          Puntos Estado           Evidencia /
                                                          comentario
  ---------------- --------------------- ---------------- ----------------
  Recurso                              2 ⬜               
  principal:                                              
  endpoints 1--5                                          

  Secundario y                       1,5 ⬜               
  subrecurso:                                             
  endpoints 6, 8,                                         
  9 y 10                                                  

  Filtro opcional:                   0,5 ⬜               
  endpoint 7                                              

  Reglas del                           1 ⬜               
  negocio y                                               
  errores                                                 

  Arquitectura en                      1 ⬜               
  capas                                                   

  DTOs y mappers                       1 ⬜               

  Patrón                               1 ⬜               
  Repository y                                            
  datos de ejemplo                                        

  Entrega: README,                     1 ⬜               
  colección de                                            
  peticiones y Git                                        

  Ampliaciones                         1 ⬜               
  (máximo 1 punto,                                        
  solo si lo                                              
  obligatorio                                             
  funciona)                                               
  ------------------------------------------------------------------------

Con todos los requisitos obligatorios bien hechos se puede alcanzar un
9. El punto restante corresponde a las ampliaciones. Aunque la suma
nominal de las ampliaciones disponibles sea superior a un punto, **la
puntuación total por ampliaciones nunca puede superar 1 punto**.

## 2.4. Estado por endpoint

| Nº | Petición | Respuestas esperadas | Implementado | Probado |
|---|---|---|---|---|
| 1 | `GET /api/v1/habitats` | `200` (sin datos: `[]` y `200`) | ⬜ | ⬜ |
| 2 | `GET /api/v1/habitats/{id}` | `200`, `404` | ⬜ | ⬜ |
| 3 | `POST /api/v1/habitats` | `201` + `Location`, `409` (nombre repetido) | ⬜ | ⬜ |
| 4 | `PUT /api/v1/habitats/{id}` | `200`, `404`, `409` (nombre de otro hábitat) | ⬜ | ⬜ |
| 5 | `DELETE /api/v1/habitats/{id}` | `204`, `404`, `409` (tiene animales) | ⬜ | ⬜ |
| 6 | `GET /api/v1/habitats/{id}/animals` | `200`, `404` (hábitat inexistente) | ⬜ | ⬜ |
| 7 | `GET /api/v1/animals?diet=CARNIVORE` | `200` (filtro opcional) | ⬜ | ⬜ |
| 8 | `GET /api/v1/animals/{id}` | `200`, `404` | ⬜ | ⬜ |
| 9 | `POST /api/v1/animals` | `201` + `Location`, `404` (hábitat inexistente), `400` (peso no mayor que 0) | ⬜ | ⬜ |
| 10 | `DELETE /api/v1/animals/{id}` | `204`, `404` | ⬜ | ⬜ |

## 2.5. Registro de ampliaciones opcionales

**Máximo total: 1 punto.** Solo se deben iniciar cuando los diez
endpoints obligatorios estén implementados y probados.

| Ampliación | Ejemplo en el zoo | Puntos |
|---|---|---|
| PATCH de un campo de estado | `PATCH /api/v1/animals/{id}` con `{"healthStatus":"SICK"}` (requiere añadir el campo `healthStatus`, ver Fase 7) | 0,5 |
| Endpoint de resumen con Streams | `GET /api/v1/habitats/{id}/stats` | 0,5 |
| PUT del secundario | `PUT /api/v1/animals/{id}`, con sus `404` y `400` | 0,25 |
| Dos filtros combinados | `GET /api/v1/animals?diet=CARNIVORE&habitatId=1` | 0,25 |

| Ampliación | ¿Se hace? | Estado | Evidencia |
|---|---|---|---|
| PATCH de un campo de estado | ⬜ | ⬜ | |
| Resumen con Streams | ⬜ | ⬜ | |
| PUT del secundario | ⬜ | ⬜ | |
| Dos filtros combinados | ⬜ | ⬜ | |

## 2.6. Bloqueos y decisiones abiertas

  Fecha   Bloqueo / duda   Acción acordada   Resuelto
  ------- ---------------- ----------------- ----------
                                             ⬜

------------------------------------------------------------------------

# 3. Formato obligatorio del informe de estado

La IA debe añadir este informe al final de cada respuesta de trabajo:

``` text
INFORME DE ESTADO
Fase actual: <número y nombre>
Hecho en esta respuesta: <lista breve>
Checklist de la fase: <x/y casillas marcadas>
Endpoints implementados: <n/10>
Endpoints verificados con Bruno: <n/10>
Ampliaciones: <lista o "ninguna">
Bloqueos: <ninguno / descripción>
Siguiente paso: <acción concreta>
Para la defensa, el alumno debe saber explicar: <1-3 conceptos trabajados>
```

No se debe confundir «implementado» con «verificado»: un endpoint solo
está verificado cuando se ha ejecutado una petición real y se ha
comprobado el resultado.

------------------------------------------------------------------------

# 4. Lo que no se hace

No se pide, no suma nota y, si se utiliza, el alumno debe poder
explicarlo igualmente:

-   Bean Validation (`@Valid`, `@NotBlank`, etc.): las reglas que
    producen errores `400` se comprueban manualmente en el servicio.
-   `@RestControllerAdvice` ni `ProblemDetail`: el cuerpo de error será
    el que proporcione Spring Boot.
-   Swagger / OpenAPI ni tests automatizados.
-   Base de datos: los datos se guardan en memoria.
-   Lombok.
-   `@Autowired` en campos: se utiliza inyección por constructor.

No introduzcas estas herramientas por iniciativa propia. Si el profesor
modifica las instrucciones, prevalecerá la indicación más reciente del
profesor.

------------------------------------------------------------------------

# 5. Convenciones obligatorias del curso

-   Paquete raíz: `com.joyfe.zoo`.
-   Subpaquetes: `controller`, `service`, `repository`, `dto`, `model`,
    `mapper` y `exception`.
-   Código en inglés; mensajes de error en español.
-   Inyección de dependencias por constructor. No usar `@Autowired` en
    campos ni Lombok.
-   Rutas: `/api/v1/<recurso-en-plural>`, en minúsculas y en inglés.
-   Arquitectura por capas:
    -   El controller solo utiliza el servicio.
    -   El servicio utiliza repositorios y mappers.
    -   El controller nunca utiliza directamente un repositorio.
-   DTOs mediante `record`: un `...Request` y un `...Response` por
    recurso.
    -   Las peticiones de entrada reciben DTOs `Request`.
    -   Las respuestas de la API devuelven DTOs `Response`.
    -   La API nunca debe recibir ni devolver directamente objetos del
        paquete `model`.
-   Mappers anotados con `@Component`, uno por recurso.
-   Repository:
    -   Una interfaz por recurso que extiende `Repository<T, ID>`.
    -   Una implementación `InMemory...Repository`.
    -   Utiliza `ConcurrentHashMap`, `AtomicLong` y `nextId()` para
        generar identificadores.
-   Errores:
    -   Excepciones de dominio anotadas con `@ResponseStatus`.
    -   Se lanzan desde el servicio, no se construyen respuestas HTTP
        manualmente dentro de la lógica de negocio.
    -   Ejemplos de referencia: `MemberNotFoundException` o
        `MemberHasLoansException` de la solución 06.05.

------------------------------------------------------------------------

# 6. Desarrollo paso a paso

## FASE 0 · Tema cerrado: Zoo

**Objetivo:** tener el tema, los modelos y las reglas decididos antes de
programar. Esta fase ya está hecha: los resultados están en las secciones
1.2 y 2.1.

### Acciones de la IA

1. Antes de programar, mostrar al alumno los dos `record` y las reglas de
   la sección 1.2 y confirmar que está de acuerdo.
2. Si el alumno quiere cambiar algún campo o regla, actualizar las
   secciones 1.2 y 2.1 y comprobar de nuevo las condiciones del
   apartado 1.1.

### Checklist

-   [x] Tema distinto del de la biblioteca (Zoo).
-   [x] Principal `Habitat` con 4 campos: `String`, `int`, `enum` y
    `boolean`.
-   [x] Secundario `Animal` con 4 campos, el enum `Diet` y `habitatId`.
-   [x] Rutas en plural decididas: `habitats` y `animals`.
-   [x] Dato único del principal identificado: `name` (regla `409`).
-   [x] Regla propia del secundario identificada: `weightKg > 0` (regla
    `400`).
-   [x] Apartado 2.1 rellenado.
-   [ ] Alumno ha confirmado los modelos y las reglas.

## FASE 1 · Copiar la base y comprobar que arranca

1.  Copiar la carpeta `solucion-06.06` de `codigo-soluciones-M06.zip` a
    una carpeta nueva llamada `P1-zoo-api`.
2.  Abrir la carpeta en IntelliJ mediante **File → Open**.
3.  Comprobar la versión de Java configurada y utilizar la versión del
    proyecto/clase. No cambiar versiones o dependencias sin necesidad.
4.  Antes de modificar nada, arrancar el proyecto:
    -   macOS/Linux: `./mvnw spring-boot:run`
    -   Windows PowerShell: `.\mvnw.cmd spring-boot:run`
5.  Confirmar que arranca sin errores. Si no arranca, resolver primero
    el problema de la base.
6.  Crear el repositorio Git y el primer commit:

``` bash
git init
git add .
git commit -m "Proyecto base a partir de la solución 06.06"
```

### Checklist

-   [x] Estructura base del proyecto Zoo creada en la raíz del repositorio (sin `soluciones`).
-   [ ] Proyecto abierto en IntelliJ.
-   [x] Versión de Java comprobada (JDK 25.0.2 instalado; compilación con target Java 21).
-   [x] La base arranca sin errores (verificado con `.\mvnw.cmd spring-boot:run`, puerto 8080 ocupado localmente, validado en puerto libre).
-   [x] `git init` realizado (repositorio ya inicializado en `main`).
-   [ ] Commit 1 realizado.

## FASE 2 · Renombrar paquete y metadatos

1.  En IntelliJ, clic derecho sobre `com.joyfe.library` → **Refactor →
    Rename** y cambiarlo a `com.joyfe.zoo`.
2.  En `pom.xml`, cambiar `artifactId` y `name`.
3.  En `application.yml`, cambiar `spring.application.name`.
4.  Comprobar que no quedan referencias funcionales al paquete anterior.
5.  Arrancar de nuevo y comprobar que sigue funcionando.
6.  Crear un commit.

### Checklist

-   [x] Paquete `com.joyfe.zoo` configurado (sin referencias a `library`).
-   [x] `artifactId` (`p1-zoo-api`) y `name` (`P1-zoo-api`) configurados en `pom.xml`.
-   [x] `spring.application.name` (`zoo-api`) configurado en `application.yml`.
-   [x] Proyecto compila y arranca.
-   [ ] Commit 2 realizado.

## FASE 3 · Recurso principal (endpoints 1--5)

Transformar `Member` en el recurso principal elegido.

### Orden recomendado

1.  `model/<Principal>` como `record` y sus enums.
2.  `dto/<Principal>Request` y `dto/<Principal>Response` como `record`.
3.  `mapper/<Principal>Mapper` (`@Component`), con métodos como
    `toModel` y `toResponse`.
4.  `repository/<Principal>Repository` (interfaz) e
    `InMemory<Principal>Repository` (`ConcurrentHashMap`, `AtomicLong` y
    `nextId()`).
5.  Excepciones:
    -   `<Principal>NotFoundException` (`404`).
    -   `<Principal>AlreadyExistsException` (`409`).
    -   `<Principal>HasChildrenException` (`409`; hábitat con
        animales).
6.  `service/<Principal>Service`: lógica de negocio y reglas. Debe
    lanzar las excepciones cuando corresponda.
7.  `controller/<Principal>Controller`, con
    `@RequestMapping("/api/v1/<principales-en-plural>")`.

### Esqueleto orientativo del controller

Adapta nombres y campos al tema real. Mantén las rutas en plural.

``` java
@RestController
@RequestMapping("/api/v1/habitats")
public class HabitatController {

    private final HabitatService service;

    public HabitatController(HabitatService service) {
        this.service = service;
    }

    @GetMapping
    public List<HabitatResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public HabitatResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<HabitatResponse> create(@RequestBody HabitatRequest request) {
        HabitatResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public HabitatResponse replace(
            @PathVariable Long id,
            @RequestBody HabitatRequest request
    ) {
        return service.replace(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
```

### Esqueleto orientativo de una excepción

``` java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class HabitatNotFoundException extends RuntimeException {

    public HabitatNotFoundException(Long id) {
        super("No existe el hábitat con id " + id);
    }
}
```

### Puntos de atención

-   En `findById`, utiliza
    `.orElseThrow(() -> new XNotFoundException(id))`; nunca uses
    `.get()` sobre un `Optional` que puede estar vacío.
-   El id no se envía en el DTO `Request`: lo genera el repositorio
    mediante `nextId()`.
-   En el `PUT`, el `409` por dato único solo se produce si ese dato
    pertenece a **otro** principal. Si el recurso conserva su propio
    dato único, no debe considerarse duplicado.
-   El `DELETE` comprueba primero si el principal tiene secundarios. Si
    tiene, responde `409`.
-   Si no hay principales, `GET` de la colección responde `200` con
    `[]`.
-   Prueba cada endpoint con Bruno en cuanto esté implementado. Comprueba tanto el código
    HTTP como el cuerpo y las cabeceras que correspondan.
-   No avances al siguiente endpoint si el anterior no compila y no se
    ha probado.

### Checklist

-   [ ] Modelo, enums, DTOs y mapper creados.
-   [ ] Interfaz y repositorio en memoria con `nextId()`.
-   [ ] Excepciones `404` y `409` con `@ResponseStatus`.
-   [ ] Servicio con las reglas de negocio.
-   [ ] Controller sin repositorios en el constructor.
-   [ ] Endpoint 1: `GET /api/v1/<principales>` → `200`.
-   [ ] Endpoint 2: `GET /api/v1/<principales>/{id}` → `200` / `404`.
-   [ ] Endpoint 3: `POST /api/v1/<principales>` → `201` + `Location` /
    `409`.
-   [ ] Endpoint 4: `PUT /api/v1/<principales>/{id}` → `200` / `404` /
    `409`.
-   [ ] Endpoint 5: `DELETE /api/v1/<principales>/{id}` → `204` / `404`
    / `409`.
-   [ ] Peticiones de prueba guardadas y ejecutadas.
-   [ ] Commit 3 realizado.

## FASE 4 · Recurso secundario y subrecurso (endpoints 6--10)

Transformar `Loan` (o `Book`, según la estructura de la base) en el
recurso secundario elegido.

1.  Crear el modelo `Animal` con `habitatId`, el enum `Diet` del filtro,
    DTOs, mapper, repositorio e implementación en memoria.
2.  El `...Response` del secundario debe añadir el nombre del principal
    (por ejemplo, `habitatName`), aunque ese campo no forme parte del
    modelo. Los DTOs permiten construir esa respuesta.
3.  En el servicio del secundario, al crear:
    -   Comprobar que existe el principal asociado. Si no existe, lanzar
        excepción `404`.
    -   Comprobar manualmente la regla propia del tema. Si no se cumple,
        lanzar excepción `400`.
4.  Crear las excepciones `<Secundario>NotFoundException` (`404`) y la
    excepción de regla de negocio con `HttpStatus.BAD_REQUEST` (`400`).
    Basta con copiar una excepción existente (por ejemplo
    `MemberNotFoundException`) y cambiar su `@ResponseStatus`.
5.  Crear el controller del secundario en
    `/api/v1/<secundarios-en-plural>` e implementar el filtro opcional.

Ejemplo de filtro:

``` java
@GetMapping
public List<AnimalResponse> findAll(
        @RequestParam(required = false) Diet diet
) {
    return service.findAll(diet);
}
```

6.  Añadir en el controller del principal el subrecurso:
    `GET /api/v1/<principales>/{id}/<secundarios>` → `200` o `404` si el
    principal no existe.

### Ejemplo de endpoint 9

Petición:

``` http
POST http://localhost:8080/api/v1/animals
Content-Type: application/json
```

``` json
{
  "name": "Simba",
  "species": "Panthera leo",
  "weightKg": 190.5,
  "diet": "CARNIVORE",
  "habitatId": 2
}
```

Respuesta orientativa:

``` http
HTTP/1.1 201 Created
Location: http://localhost:8080/api/v1/animals/9
```

``` json
{
  "id": 9,
  "name": "Simba",
  "species": "Panthera leo",
  "weightKg": 190.5,
  "diet": "CARNIVORE",
  "habitatId": 2,
  "habitatName": "Sabana Africana"
}
```

Casos de error del endpoint 9:

- `habitatId` que no existe → `404`.
- `weightKg` igual o menor que 0 → `400`.

### Checklist

-   [ ] Modelo, enum, DTOs y mapper del secundario creados.
-   [ ] Repositorio en memoria con `nextId()`.
-   [ ] Excepciones `404` y `400` con `@ResponseStatus`.
-   [ ] Servicio comprueba que existe el principal.
-   [ ] Regla propia de `400` comprobada manualmente en el servicio.
-   [ ] Endpoint 6: `GET /api/v1/<principales>/{id}/<secundarios>` →
    `200` / `404`.
-   [ ] Endpoint 7: `GET /api/v1/<secundarios>?<enum>=VALOR` → `200`;
    filtro opcional y sin filtro devuelve todos.
-   [ ] Endpoint 8: `GET /api/v1/<secundarios>/{id}` → `200` / `404`.
-   [ ] Endpoint 9: `POST /api/v1/<secundarios>` → `201` + `Location` /
    `404` / `400`.
-   [ ] Endpoint 10: `DELETE /api/v1/<secundarios>/{id}` → `204` /
    `404`.
-   [ ] Peticiones de prueba guardadas y ejecutadas.
-   [ ] Commit 4 realizado.

## FASE 5 · Limpieza de clases de la biblioteca

Eliminar las clases y referencias funcionales que ya no correspondan al
proyecto: libros, préstamos, multas, `LibraryProperties`,
`HelloController`, `LoanDesk`, etc.

-   Utiliza **Find in Files** para localizar referencias a `Book`,
    `Member` y `Loan`.
-   El objetivo es que no queden clases antiguas que formen parte de la
    aplicación ni dependencias funcionales del dominio de biblioteca.
-   No borres texto histórico de esta guía ni documentación de
    referencia por el mero hecho de contener esos nombres.
-   Si al borrar una clase deja de compilar el proyecto, sigue el error
    hasta localizar la clase que todavía la utiliza.
-   Comprueba que no hay dos implementaciones activas de una misma
    interfaz. Spring puede mostrar el error
    `required a single bean, but 2 were found`.

### Checklist

-   [ ] Búsqueda con Find in Files de `Book`, `Member` y `Loan`
    revisada.
-   [ ] Sin clases funcionales sobrantes (`LoanDesk`,
    `LibraryProperties`, `HelloController`, etc.).
-   [ ] Sin dos implementaciones de la misma interfaz cuando solo debe
    existir una.
-   [ ] Proyecto compila y arranca.
-   [ ] Commit 5 realizado.

## FASE 6 · Datos de ejemplo

Adaptar `SampleData` / `DataLoader` para cargar al arrancar:

-   Al menos **5 recursos principales** y **8 secundarios**.
-   Al menos un principal sin secundarios, para poder probar el `DELETE`
    con respuesta `204`.
-   Datos coherentes: todos los secundarios deben apuntar a principales
    existentes.
-   Los datos deben introducirse a través de los repositorios para que
    `nextId()` continúe generando identificadores correctamente.
-   Al reiniciar la aplicación, los datos de ejemplo vuelven a cargarse.

### Datos de ejemplo propuestos

Hábitats (se cargan en este orden, así que sus ids serán 1 a 5):

| id | name | capacity | climate | open | Animales |
|---|---|---|---|---|---|
| 1 | Selva Tropical | 12 | `TROPICAL` | `true` | 3 |
| 2 | Sabana Africana | 10 | `TROPICAL` | `true` | 2 |
| 3 | Reino Ártico | 6 | `POLAR` | `true` | 2 |
| 4 | Desierto del Sahara | 8 | `DESERT` | `true` | 1 |
| 5 | Bosque Templado | 10 | `TEMPERATE` | `false` | 0 |

Animales (ids 1 a 8):

| id | name | species | weightKg | diet | habitatId |
|---|---|---|---|---|---|
| 1 | Jaguar | Panthera onca | 85.0 | `CARNIVORE` | 1 |
| 2 | Capuchino | Sapajus apella | 3.5 | `OMNIVORE` | 1 |
| 3 | Perezoso | Bradypus variegatus | 4.2 | `HERBIVORE` | 1 |
| 4 | Simba | Panthera leo | 190.5 | `CARNIVORE` | 2 |
| 5 | Jirafa | Giraffa camelopardalis | 950.0 | `HERBIVORE` | 2 |
| 6 | Oso polar | Ursus maritimus | 450.0 | `CARNIVORE` | 3 |
| 7 | Pingüino emperador | Aptenodytes forsteri | 30.0 | `CARNIVORE` | 3 |
| 8 | Dromedario | Camelus dromedarius | 600.0 | `HERBIVORE` | 4 |

Para las pruebas con Bruno:

- Hábitat **5** (sin animales): sirve para el `DELETE` con `204`.
- Hábitats **1 a 4** (con animales): sirven para el `DELETE` con `409`.
- Hábitat **1** (`Selva Tropical`): su nombre sirve para provocar el
  `409` de duplicado en el `POST` y en el `PUT` de otro hábitat.
- Hay animales de las tres dietas, así que el filtro `diet` se puede
  probar con cualquier valor.

### Checklist

-   [ ] Al menos 5 principales cargados.
-   [ ] Al menos 8 secundarios cargados.
-   [ ] Existe algún principal sin secundarios.
-   [ ] Los secundarios apuntan a principales existentes.
-   [ ] Al reiniciar, los datos vuelven a ser los de ejemplo.
-   [ ] Commit 6 realizado.

## FASE 7 · Ampliaciones opcionales

**No empieces esta fase hasta que los diez endpoints obligatorios estén
implementados y probados.** Registra las ampliaciones elegidas en el
apartado 2.5. La puntuación conjunta de las ampliaciones está limitada a
**1 punto**.

| Ampliación | Qué hace en el zoo | Puntos |
|---|---|---|
| PATCH de estado | `PATCH /api/v1/animals/{id}` cambia solo un campo de estado, como el PATCH de préstamos de 06.06 | 0,5 |
| Resumen con Streams | `GET /api/v1/habitats/{id}/stats`: número de animales, cantidad por `Diet`, peso medio y ocupación frente a `capacity` | 0,5 |
| PUT del secundario | `PUT /api/v1/animals/{id}` con sus respuestas `404` y `400` | 0,25 |
| Dos filtros combinados | `?diet=CARNIVORE&habitatId=1`, tanto por separado como juntos | 0,25 |

**Nota sobre el PATCH:** `Animal` no tiene ahora un campo de estado. Para
hacer esta ampliación hay que añadir `healthStatus` (enum `HealthStatus`
con `HEALTHY`, `SICK` y `QUARANTINE`) al modelo, a los DTOs, al mapper y
a los datos de ejemplo, y comprobar que todo sigue funcionando. Añadirlo
solo si se elige esta ampliación.

### Checklist

-   [ ] Los diez endpoints obligatorios están verificados.
-   [ ] Ampliaciones elegidas y anotadas en el apartado 2.5.
-   [ ] Cada ampliación tiene sus peticiones guardadas en la colección.
-   [ ] Cada ampliación se ha probado con Bruno.
-   [ ] Commit realizado por cada ampliación.

## FASE 8 · Colección de peticiones con Bruno

Esta fase es obligatoria. La colección se hace con **Bruno** y se guarda
dentro del proyecto, en la carpeta `bruno/`. En la defensa se empieza
enseñando la API desde Bruno, y la entrega puntúa la colección. La
colección debe quedar preparada para la defensa.

### 8.1. Crear y guardar la colección

1.  En Bruno, crear la colección con **Create Collection**. Como
    nombre, el de tu proyecto.
2.  Como ubicación, elegir la carpeta del proyecto (donde está
    `pom.xml`).
3.  Como nombre de carpeta, escribir `bruno`. Si ves `bruno/` junto a
    `pom.xml`, vas bien.
4.  Organizar las peticiones por recurso o por número de endpoint.
5.  Utilizar nombres descriptivos que indiquen el resultado esperado.
    Ejemplos:
    -   `01 GET habitats 200`
    -   `02 GET habitat 200`
    -   `02b GET habitat inexistente 404`
    -   `03 POST habitat 201`
    -   `03b POST habitat repetido 409`
6.  Configurar una variable de entorno o de colección para la URL base,
    por ejemplo `http://localhost:8080`, si la herramienta lo permite.
    Las rutas seguirán estando escritas en plural.
7.  En todas las peticiones `POST` y `PUT`, configurar el cuerpo como
    JSON y enviar `Content-Type: application/json`. En Bruno: **Body →
    JSON**.
8.  Guardar los cuerpos de ejemplo necesarios. No depender de datos
    introducidos manualmente durante la defensa.

### 8.2. Peticiones mínimas que deben estar preparadas

Debe existir una petición guardada para **cada caso de respuesta** de la
tabla. No basta con tener una única petición por endpoint si ese
endpoint debe demostrar varios códigos de respuesta.

    Endpoint Casos que deben poder ejecutarse
  ---------- -------------------------------------------------------------
           1 `200`
           2 `200` y `404`
           3 `201` y `409`
           4 `200`, `404` y `409`
           5 `204`, `404` y `409`
           6 `200` y `404`
           7 `200` sin filtro y `200` con filtro
           8 `200` y `404`
           9 `201`, `404` (principal inexistente) y `400` (regla propia)
          10 `204` y `404`

### Colección propuesta para el zoo

Una petición por cada respuesta de la tabla de endpoints (22 en total).
Ejecútalas en este orden con la aplicación recién arrancada:

| Petición | Qué envía | Código |
|---|---|---|
| `01 GET habitats` | Lista de hábitats | 200 |
| `02 GET habitat` | Hábitat 1 | 200 |
| `02b GET habitat inexistente` | Hábitat 999 | 404 |
| `03 POST habitat` | Hábitat nuevo con nombre que no existe | 201 |
| `03b POST habitat repetido` | Nombre `Selva Tropical` | 409 |
| `04 PUT habitat` | Cambia los datos del hábitat 4 | 200 |
| `04b PUT habitat inexistente` | Hábitat 999 | 404 |
| `04c PUT habitat nombre de otro` | Hábitat 4 con el nombre `Selva Tropical` | 409 |
| `05 DELETE habitat vacío` | Hábitat 5 (sin animales) | 204 |
| `05b DELETE habitat inexistente` | Hábitat 999 | 404 |
| `05c DELETE habitat con animales` | Hábitat 1 | 409 |
| `06 GET animals de habitat` | Hábitat 1 | 200 |
| `06b GET animals de habitat inexistente` | Hábitat 999 | 404 |
| `07 GET animals` | Sin filtro | 200 |
| `07b GET animals filtrados` | `?diet=CARNIVORE` | 200 |
| `08 GET animal` | Animal 1 | 200 |
| `08b GET animal inexistente` | Animal 999 | 404 |
| `09 POST animal` | Animal nuevo en el hábitat 2 | 201 |
| `09b POST animal habitat inexistente` | `habitatId` 999 | 404 |
| `09c POST animal peso no válido` | `weightKg` 0 | 400 |
| `10 DELETE animal` | Animal 8 | 204 |
| `10b DELETE animal inexistente` | Animal 999 | 404 |

Si haces ampliaciones, añade una petición por cada una (y por cada uno
de sus códigos de error) con el mismo criterio de nombres.

### 8.3. Preparar las peticiones para que funcionen en la defensa

La colección debe estar lista para ejecutarse sin tener que redactar
peticiones, inventar cuerpos JSON ni buscar identificadores durante la
defensa.

Para conseguirlo:

-   Utiliza los datos de ejemplo cargados al iniciar la aplicación.
-   Identifica qué IDs existen al arrancar y cuáles están reservados
    para probar los casos de error. No des por hecho que los IDs serán
    siempre los mismos si el repositorio no lo garantiza.
-   Prepara los cuerpos JSON completos para los `POST` y `PUT`.
-   Para probar un duplicado `409`, utiliza un dato único que ya exista
    en los datos de ejemplo.
-   Para probar un `404`, utiliza un identificador que no exista en el
    conjunto de datos cargado.
-   Para probar el `409` del borrado del principal, utiliza uno que
    tenga secundarios.
-   Para probar el `204` del borrado del principal, utiliza el principal
    de ejemplo que no tenga secundarios.
-   Para probar el `400` del secundario, utiliza un cuerpo que incumpla
    la regla de negocio definida.
-   Comprueba que las peticiones se pueden ejecutar en el orden previsto
    y que una petición anterior no invalida los datos que necesita otra
    posterior.
-   Si una petición modifica o elimina datos, deja claro cómo se
    recupera el estado inicial: normalmente, reiniciando la aplicación,
    ya que los datos son en memoria.
-   No dependas de que el profesor tenga que editar parámetros o
    construir una petición. La colección debe tener seleccionada la
    petición correcta y todos los datos necesarios.

### 8.4. Ensayo de ejecución

1.  Detener cualquier instancia anterior de la API.
2.  Arrancar la aplicación desde cero.
3.  Abrir la colección guardada en el proyecto.
4.  Ejecutar las peticiones en el orden previsto.
5.  Verificar en cada una:
    -   Método y URL.
    -   Código HTTP.
    -   Cabecera `Location` en los `201`.
    -   Cuerpo JSON cuando corresponda.
    -   Ausencia de cuerpo en las respuestas `204`.
    -   Mensaje o comportamiento de error cuando corresponda.
6.  Reiniciar la aplicación y repetir el ensayo completo para comprobar
    que la colección funciona con los datos iniciales.
7.  Comprobar que la carpeta `bruno/` está dentro del proyecto y que
    la colección se puede abrir en Bruno desde otra carpeta o equipo.
8.  Hacer commit de la carpeta `bruno/`: Bruno guarda cada petición como
    un fichero de texto.

**Criterio de finalización:** el alumno debe poder abrir el proyecto,
arrancar la API y ejecutar desde la colección todas las peticiones
preparadas para la defensa. Durante la defensa solo debería necesitar
seleccionar y ejecutar la petición que le soliciten, no crearla ni
configurarla desde cero.

### Checklist

-   [ ] Colección creada con el nombre del proyecto.
-   [ ] Colección guardada dentro de la carpeta del proyecto.
-   [ ] Una petición por cada caso de respuesta requerido, incluidos los
    errores.
-   [ ] Nombres numerados y con el código HTTP esperado.
-   [ ] Todas las rutas están en plural.
-   [ ] Cuerpos JSON completos y cabeceras configuradas.
-   [ ] IDs y datos de ejemplo comprobados.
-   [ ] Las peticiones no dependen de cambios manuales improvisados.
-   [ ] Colección ejecutada completa con la aplicación recién arrancada.
-   [ ] Colección vuelve a funcionar después de reiniciar la aplicación.
-   [ ] Carpeta `bruno/` junto a `pom.xml` y dentro de Git.
-   [ ] Commit de la colección realizado.

## FASE 9 · README.md

Crear `README.md` en la raíz del proyecto.

### Plantilla

Usa exactamente estas secciones, sin añadir otras.

``` markdown
# Nombre de tu API

Autor/a: Nombre Apellido · 2.º DAW · DWES · Proyecto 1

## Tema

Qué representa tu API en 2-3 líneas. Recurso principal y secundario y
cómo se relacionan.

## Cómo arrancarla

./mvnw spring-boot:run
En PowerShell: .\mvnw.cmd spring-boot:run

La API queda en http://localhost:8080.
Los datos de ejemplo se cargan al arrancar.

## Endpoints

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | /api/v1/habitats | ... | 200 |

(los 10 obligatorios y tus ampliaciones)

## Reglas de negocio

- 409 cuando ...
- 400 cuando ...

## Ampliaciones hechas

- Ninguna / lista de ampliaciones.

## Decisiones

Algo que hayas decidido tú y por qué (opcional, pero ayuda en la defensa).
```

### Checklist

-   [ ] Todas las secciones de la plantilla están completas.
-   [ ] Tabla con los diez endpoints y las ampliaciones, si existen.
-   [ ] Rutas en plural.
-   [ ] Reglas `409` y `400` descritas.
-   [ ] Ampliaciones declaradas o se indica «Ninguna».
-   [ ] Plantilla respetada: sin secciones añadidas ni eliminadas.
-   [ ] Commit realizado.

## FASE 10 · Revisión final y entrega

### 10.1. Checklist técnico

-   [ ] Con la aplicación recién arrancada, todas las peticiones
    guardadas dan el código que indica su nombre.
-   [ ] `GET` de un id inexistente → `404`.
-   [ ] `POST` correcto → `201` con `Location`.
-   [ ] `DELETE` correcto → `204` sin cuerpo.
-   [ ] Ninguna respuesta expone campos que no estén definidos en el
    `...Response` correspondiente.
-   [ ] Ningún controller tiene un repositorio en su constructor.
-   [ ] La API nunca recibe ni devuelve modelos: solo DTOs.
-   [ ] Todas las rutas están en plural.
-   [ ] No hay `@Autowired` en campos ni Lombok.
-   [ ] No se ha añadido Bean Validation ni `@RestControllerAdvice` sin
    indicación expresa.
-   [ ] No quedan clases funcionales de la biblioteca (`Book`, `Member`,
    `Loan`, etc.).
-   [ ] Código en inglés y mensajes en español.
-   [ ] `git log --oneline` muestra al menos 5 commits, repartidos
    durante el desarrollo y con mensajes descriptivos.
-   [ ] La colección de Bruno está guardada en `bruno/` dentro del
    proyecto y preparada para la defensa.
-   [ ] El proyecto arranca con `./mvnw spring-boot:run` sin tener que
    modificar nada. Si no arranca, el proyecto vale como máximo 3 según
    las instrucciones del proyecto.

### 10.2. Empaquetado

-   [ ] Ejecutar `./mvnw clean` o borrar `target/`.
-   [ ] Excluir `.idea/` y `.vscode/`.
-   [ ] El ZIP incluye: código, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`,
    `README.md`, `bruno/` y la carpeta oculta `.git`.
-   [ ] En Windows, activar **Vista → Mostrar → Elementos ocultos** para
    comprobar que `.git` está dentro.
-   [ ] Nombre del ZIP: `P1_ApellidoNombre.zip`.
-   [ ] Descomprimir el ZIP en otra carpeta y arrancar desde esa
    ubicación para verificarlo.
-   [ ] Abrir la colección desde la copia descomprimida y comprobar que
    las peticiones se pueden ejecutar.
-   [ ] Subir a la tarea «Proyecto 1» de Google Classroom antes del
    lunes 14 de diciembre, 23:59.

## FASE 11 · Preparación de la defensa

**Martes 15 de diciembre, desde las 15:30. Defensa presencial.**

-   Presencial para todos, también para quienes siguen el curso online.
-   Duración: 10 minutos por persona.
-   Llevar portátil y proyecto preparado.
-   Hay que obtener al menos un 4 en la defensa para hacer media. Con
    menos, el proyecto queda suspenso con un 4 como máximo, según las
    instrucciones del proyecto.

  ------------------------------------------------------------------------
  Parte                                       Tiempo Qué se hace
  --------------------- ---------------------------- ---------------------
  Arranque y                                1--2 min Arrancar la API y
  demostración                                       ejecutar desde
                                                     Bruno las
                                                     peticiones que se
                                                     soliciten, incluidos
                                                     los errores.

  Preguntas                                 4--5 min Preguntas sobre el
                                                     código y las
                                                     decisiones de diseño.

  Modificación en                           3--4 min Realizar un cambio
  directo                                            pequeño y probarlo
                                                     inmediatamente con
                                                     una petición
                                                     preparada.
  ------------------------------------------------------------------------

Reparto de la nota de la defensa: demo con Bruno 1,5 · conoces tu
código 2,5 · entiendes cómo funciona 2,5 · modificación en vivo 3,5.

### Preparación de la demostración

-   El proyecto debe estar abierto en IntelliJ.
-   La API debe poder arrancarse rápidamente.
-   La colección de peticiones debe estar abierta y organizada.
-   Todas las peticiones que puedan solicitarse deben estar guardadas y
    listas para ejecutarse.
-   Los datos de ejemplo deben permitir demostrar los casos correctos y
    los errores.
-   El alumno debe conocer qué petición demuestra cada requisito.
-   Ensayar la demostración completa con cronómetro.

### Preguntas típicas

-   ¿Dónde se genera el id y por qué se utiliza `AtomicLong` /
    `nextId()` en lugar de `count() + 1`?
-   ¿Qué recorrido sigue una petición hasta que se devuelve el JSON?
    (`controller → service → repository/mapper → DTO`).
-   ¿Por qué se devuelve `201` con `Location` en un `POST`?
-   ¿Por qué el controller no utiliza directamente el repositorio?
-   ¿Para qué sirven los DTOs y el mapper?
-   ¿Por qué el `Response` incluye `habitatName` si ese campo no está en el
    modelo `Animal`?
-   ¿Cómo se convierte una excepción en un `404`, `409` o `400`?
    (`@ResponseStatus`).
-   ¿Por qué se utiliza `ConcurrentHashMap` y qué sucede al reiniciar la
    aplicación?
-   ¿Qué hace `@RequestParam(required = false)`?

### Entrenamiento de cambios en directo

Cada cambio debe terminar con una petición guardada o preparada en la
colección para demostrar que funciona.

-   [ ] Añadir un campo nuevo al modelo, DTOs, mapper y datos de
    ejemplo.
-   [ ] Añadir un filtro opcional nuevo.
-   [ ] Añadir una regla nueva con su código de error (`400` / `409`).
-   [ ] Cambiar un código de estado o un mensaje de error.
-   [ ] Ejecutar la petición correspondiente y explicar el resultado.

### Checklist de defensa

-   [ ] El alumno explica cada clase sin depender de la guía.
-   [ ] Sabe localizar cualquier endpoint por su ruta mediante Find in
    Files.
-   [ ] Ha realizado un simulacro de demostración con la colección de Bruno.
-   [ ] Ha realizado un simulacro de modificación en directo.
-   [ ] Sabe reiniciar la API y recuperar los datos de ejemplo.
-   [ ] Proyecto abierto en IntelliJ y API arrancable antes de entrar.
-   [ ] Colección de Bruno abierta y lista para
    ejecutar.

------------------------------------------------------------------------

# 7. Anexo A · Errores frecuentes y solución

  ----------------------------------------------------------------------------------------------------------------------------------
  Síntoma                                      Causa probable                     Solución
  -------------------------------------------- ---------------------------------- --------------------------------------------------
  `500` en vez de `404`                        Uso de `.get()` sobre `Optional`   Utilizar
                                               vacío o excepción sin              `.orElseThrow(() -> new XNotFoundException(id))` y
                                               `@ResponseStatus`.                 anotar la excepción con
                                                                                  `@ResponseStatus(HttpStatus.NOT_FOUND)`.

  `400` al filtrar cuando no debería           El valor del filtro no coincide    Utilizar el nombre exacto del enum, normalmente en
                                               con el enum.                       mayúsculas: `?diet=CARNIVORE`.

  `415` en un POST                             Falta                              Seleccionar Body → JSON y comprobar la cabecera.
                                               `Content-Type: application/json` o 
                                               el cuerpo no está configurado como 
                                               JSON.                              

  Campos a `null` o `0`                        Los nombres del JSON no coinciden  Copiar exactamente los nombres definidos en el
                                               con los del `record` Request.      DTO.

  Un alta sobrescribe otro recurso             Id calculado con `count() + 1`.    Generar identificadores con `AtomicLong` y
                                                                                  `nextId()`.

  `required a single bean, but 2 were found`   Hay dos implementaciones de la     Eliminar la implementación que sobra o revisar la
                                               misma interfaz registradas como    configuración.
                                               beans.                             

  `Port 8080 was already in use`               Otro proceso o proyecto está       Detener la otra aplicación (botón rojo o `Ctrl+C`)
                                               utilizando el puerto.              o liberar el puerto.

  `404` en una ruta que debería existir        Se ha escrito la ruta en singular  Utilizar siempre el nombre plural: `/habitats`,
                                               o no coincide con el mapping.      `/animals`, etc.

  La petición de la colección falla tras       Una petición anterior modificó o   Reiniciar la API para recuperar los datos de
  borrar datos                                 eliminó un dato que otra           ejemplo y ordenar correctamente la colección.
                                               necesitaba.                        

  La colección no funciona en otro equipo      Se guardó fuera del proyecto o     Incluir/exportar la colección, documentar las
                                               depende de variables locales no    variables y probarla desde una copia limpia.
                                               documentadas.                      
  ----------------------------------------------------------------------------------------------------------------------------------

------------------------------------------------------------------------

# 8. Anexo B · Resumen de commits recomendado

Se recomiendan al menos cinco commits repartidos durante el desarrollo,
con mensajes descriptivos. Esta secuencia es una propuesta de trabajo:

           Nº Mensaje sugerido                                   Fase
  ----------- ----------------------------------------------- -------
            1 `Proyecto base a partir de la solución 06.06`         1
            2 `Renombrar paquete y metadatos del proyecto`          2
            3 `Recurso principal con endpoints 1 a 5`               3
            4 `Recurso secundario con endpoints 6 a 10`             4
            5 `Eliminar clases de la biblioteca`                    5
            6 `Datos de ejemplo del nuevo tema`                     6
           7+ `Implementar ampliación <nombre>`                     7
    Siguiente `Añadir colección de Bruno (carpeta bruno/)`            8
    Siguiente `Documentar API y revisar entrega`                9--10

No acumules todo el trabajo en un único commit final. Comprueba con
`git status` que no quedan cambios importantes sin guardar.

------------------------------------------------------------------------

# 9. Anexo C · Fechas clave

  -----------------------------------------------------------------------
  Fecha                               Hito
  ----------------------------------- -----------------------------------
  Miércoles 9 de diciembre            Último día para consultar un tema
                                      propio (el zoo ya está elegido).

  Lunes 14 de diciembre, 23:59        Entrega en Google Classroom, tarea
                                      «Proyecto 1».

  Martes 15 de diciembre, desde las   Defensa presencial; el orden se
  15:30                               publica en Classroom.
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# Criterio final de finalización

El proyecto solo se considera preparado cuando:

1.  Cumple los requisitos funcionales y de arquitectura.
2.  Los diez endpoints obligatorios están implementados y comprobados.
3.  Las respuestas HTTP, cuerpos y cabeceras se corresponden con lo
    esperado.
4.  Los datos de ejemplo permiten ejecutar todos los escenarios.
5.  La colección de Bruno está guardada en `bruno/` dentro del
    proyecto, organizada y preparada para ejecutar durante la defensa.
6.  El README, los commits y el ZIP están completos.
7.  El alumno puede explicar el código y realizar una modificación
    pequeña en directo.

**La prioridad es entregar una API sencilla, correcta y que el alumno
entienda por completo. Las ampliaciones nunca deben poner en riesgo los
requisitos obligatorios ni la preparación de la defensa.**