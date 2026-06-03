# Preguntas — Arquitectura en Capas

## 1. ¿Qué es un controlador y de qué se encarga?

Un controlador es la capa de presentación que se encarga de atender los requests HTTP. Su responsabilidad es recibir las peticiones del cliente (como POST, GET, etc.), extraer los datos del request, delegar la lógica de negocio a la capa de servicio y finalmente devolver una respuesta HTTP apropiada (JSON, estado, headers, etc.). En nuestro proyecto, `BookController` recibe requests en `/api/books` y delega al `BookService`.

## 2. ¿Qué responsabilidad tiene la capa de servicio?

La capa de servicio es el corazón de la lógica de negocio. Se encarga de procesar los datos, ejecutar reglas de negocio, transformaciones y orquestación entre capas. Por ejemplo, en `BookService` normalizamos títulos y autores, generamos slugs, calculamos el precio final con IVA, ordenamos resultados, y hacemos el mapeo entre DTOs y entidades. El servicio nunca debe hablar directamente con HTTP.

## 3. ¿Qué hace el repositorio y de qué se encarga?

El repositorio es la capa de acceso a datos. Se encarga únicamente de persistir y recuperar datos de la base de datos. En nuestro caso, `BookRepository` extiende `JpaRepository` y solo usa dos métodos: `save()` para guardar entidades y `findAll()` para obtener todos los registros. El repositorio nunca contiene lógica de negocio, solo operaciones CRUD simples.

## 4. ¿Qué es una entidad y a qué se mapea en la base de datos?

Una entidad es una clase anotada con `@Entity` que representa una tabla en la base de datos. Cada atributo de la entidad se mapea a una columna de la tabla mediante anotaciones como `@Column`. En nuestro proyecto, la entidad `Book` se mapea a la tabla `books` con columnas `id`, `title`, `author` y `priceUsd`. Las entidades almacenan los datos ya normalizados en la BD.

## 5. ¿Para qué sirve un DTO y por qué no devolvemos la entidad directamente?

Un DTO (Data Transfer Object) es un objeto que sirve para transferir datos entre capas o hacia el cliente. Los DTOs permiten separar lo que se almacena en la BD (entidad) de lo que se devuelve al cliente. En nuestro caso, `BookResponse` incluye campos calculados como `slug` y `finalPrice` que no están en la entidad. Esto evita contaminar la entidad con lógica de presentación y permite flexibilidad en lo que devolvemos.

## 6. ¿Cuál es la diferencia entre un `Request` y un `Response`?

Un `Request` (como `BookRequest`) es un DTO que contiene los datos que envía el cliente al servidor. Contiene solo los datos que el cliente proporciona: `title`, `author`, `priceUsd`. Un `Response` (como `BookResponse`) es un DTO que contiene los datos que el servidor devuelve al cliente. Incluye todos los campos anteriores más el `id` generado y los campos calculados: `slug` y `finalPrice`.

## 7. ¿Por qué separamos la aplicación en capas? Menciona una ventaja.

Separar la aplicación en capas (Controller, Service, Repository) proporciona múltiples ventajas: **modularidad**, cada capa tiene una responsabilidad clara; **testabilidad**, podemos probar cada capa independientemente; **mantenibilidad**, los cambios en la lógica de negocio no afectan a los endpoints HTTP; **reutilización**, la lógica del servicio puede usarse desde diferentes controllers; y **flexibilidad**, podemos cambiar la BD sin modificar los endpoints.

## 8. ¿Qué anotación se usa para marcar un controlador REST? ¿Y un servicio?

Para marcar un controlador REST usamos `@RestController`, que indica que es un controlador que devuelve datos en formato JSON. Para un servicio usamos `@Service`, que marca la clase como un componente de servicio que Spring inyectará automáticamente donde se necesite. Ambas anotaciones están en el contexto de Spring Framework.

## 9. ¿Qué hace `@RequestBody` en un endpoint?

`@RequestBody` es una anotación que le dice a Spring que debe deserializar el cuerpo del request HTTP (que viene en JSON) en un objeto Java. En nuestro caso, cuando hacemos `@PostMapping` con `@RequestBody BookRequest`, Spring automáticamente convierte el JSON `{"title": "...", "author": "...", "priceUsd": ...}` en una instancia de `BookRequest` que podemos usar en el método.

## 10. ¿Cuál es el flujo que sigue un request desde que llega hasta que se guarda en la base de datos?

El flujo es el siguiente:

1. El cliente envía un **POST request** con JSON a `/api/books`
2. **Spring** deserializa el JSON en un `BookRequest` (gracias a `@RequestBody`)
3. El **controlador** recibe el `BookRequest` y delega a `bookService.createBook(request)`
4. El **servicio** normaliza los datos (título, autor), genera slug y calcula finalPrice
5. El **servicio** crea una entidad `Book` con los datos normalizados y llama a `bookRepository.save(book)`
6. El **repositorio** ejecuta SQL `INSERT` en la tabla `books` y la BD genera el `id`
7. El **servicio** mapea la entidad guardada a un `BookResponse` (con slug y finalPrice)
8. El **controlador** devuelve el `BookResponse` como JSON con status **201 Created**
9. El cliente recibe el JSON con todos los datos incluido el `id` generado
