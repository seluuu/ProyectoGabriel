# P1-zoo-api

Autor/a: Nombre Apellido · 2.º DAW · DWES · Proyecto 1

## Tema

API REST con Spring Boot para gestionar un zoo organizado en **hábitats** (`Habitat`, recurso principal) y **animales** (`Animal`, recurso secundario). Cada animal vive en un hábitat existente y guarda su referencia en `habitatId`.

## Cómo arrancarla

```bash
./mvnw spring-boot:run
```

En PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.
Los datos se guardan en memoria (sin base de datos): al arrancar se cargan automáticamente 5 hábitats y 8 animales de ejemplo mediante `DataLoader`, y al reiniciar la aplicación se restaura siempre ese estado inicial.

## Endpoints

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| `GET` | `/api/v1/habitats` | Lista todos los hábitats | `200` |
| `GET` | `/api/v1/habitats/{id}` | Obtiene un hábitat por su id | `200`, `404` |
| `POST` | `/api/v1/habitats` | Crea un hábitat nuevo con cabecera `Location` | `201`, `409` |
| `PUT` | `/api/v1/habitats/{id}` | Sustituye los datos de un hábitat existente | `200`, `404`, `409` |
| `DELETE` | `/api/v1/habitats/{id}` | Elimina un hábitat sin animales asociados | `204`, `404`, `409` |
| `GET` | `/api/v1/habitats/{id}/animals` | Lista los animales de un hábitat concreto | `200`, `404` |
| `GET` | `/api/v1/animals` | Lista todos los animales (filtro opcional `?diet=CARNIVORE\|HERBIVORE\|OMNIVORE`) | `200` |
| `GET` | `/api/v1/animals/{id}` | Obtiene un animal por su id | `200`, `404` |
| `POST` | `/api/v1/animals` | Crea un animal nuevo con cabecera `Location` | `201`, `404`, `400` |
| `DELETE` | `/api/v1/animals/{id}` | Elimina un animal por su id | `204`, `404` |

## Reglas de negocio

- `409 Conflict` cuando se intenta crear o modificar un hábitat con un `name` que ya pertenece a otro hábitat (sin distinguir mayúsculas/minúsculas). Al modificar un hábitat conservando su propio nombre no se produce conflicto.
- `409 Conflict` cuando se intenta borrar un hábitat que todavía tiene animales asociados.
- `400 Bad Request` cuando se intenta crear un animal con `weightKg` menor o igual que `0`.
- `404 Not Found` cuando se consulta, modifica o borra un hábitat o un animal inexistente, cuando se piden los animales de un hábitat inexistente o cuando se crea un animal con un `habitatId` que no existe.

## Ampliaciones hechas

- Ninguna.

## Decisiones

- **Arquitectura en capas e inyección por constructor:** los controladores (`HabitatController`, `AnimalController`) solo dependen de los servicios (`HabitatService`, `AnimalService`) y nunca acceden directamente a los repositorios ni exponen modelos de dominio.
- **DTOs con `record` y campo `habitatName`:** las respuestas de animales (`AnimalResponse`) añaden el nombre del hábitat (`habitatName`), aunque el modelo `Animal` solo almacena `habitatId`, evitando una segunda consulta por parte del cliente.
- **Almacenamiento en memoria con `ConcurrentHashMap` y `AtomicLong`:** los identificadores se generan mediante `nextId()` (también en `DataLoader`) para que las altas posteriores continúen en el siguiente id disponible (`6` para hábitats y `9` para animales) sin sobrescribir registros aunque se borren elementos previos.
- **Colección de pruebas en Bruno:** incluida en la carpeta `bruno/` con la variable de colección `baseUrl = http://localhost:8080` y las 22 peticiones numeradas listas para ejecutar en orden tras arrancar la API.
