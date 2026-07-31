# 🌾 AgroSmart — Plataforma de Comercialización Agrícola

**Examen Final Práctico — Programación Avanzada**  
**Universidad de las Fuerzas Armadas ESPE**

---

## 📌 1. Información del Estudiante y Semilla Personal

- **Nombre completo:** Keila Estefanía Galeano Álvarez  
- **Cédula:** `1725415465`  
- **NRC:** `30405`  
- **Nonce del examen:** `AGS-8165-2026`  

### Cálculo de la Semilla
Tomando **`NN = 65`** (los dos últimos dígitos de la cédula):

| Parámetro | Método de obtención | Valor asignado |
|-----------|---------------------|----------------|
| **NN** | Dos últimos dígitos de la cédula | **65** |
| **Nombre de la tabla** | `tbl_productos_base_` + `NN` | **`tbl_productos_base_65`** |
| **Puerto del perfil prod** | `81` + `NN` | **8165** |
| **Último dígito** | Último dígito de la cédula (`5`) | **5** |
| **Categoría asignada** | Dígito 5 → **Banano** | **Banano** |
| **Audiencia para IA** | Según categoría → **supermercados mayoristas** | **supermercados mayoristas** |

---

## 🚀 2. Instrucciones de Ejecución

El proyecto está configurado para ejecutarse en el perfil **`prod`** conectado a una base de datos PostgreSQL.

### Requisitos previos
- **Java 21** instalado.
- **Docker Desktop** (si se prefiere levantar la base de datos de manera automatizada) o **PostgreSQL** instalado localmente.

### Paso 1: Levantar la Base de Datos

#### Opción A: Docker Compose (Recomendado)
El proyecto incluye un archivo `compose.yaml` configurado en el puerto `5433` para evitar conflictos locales:
```yaml
services:
  postgres:
    image: 'postgres:latest'
    container_name: agrosmart-postgres
    environment:
      - 'POSTGRES_DB=agrosmart_db'
      - 'POSTGRES_USER=agrosmart'
      - 'POSTGRES_PASSWORD=agrosmart'
    ports:
      - '5433:5432'
```
Levanta el contenedor ejecutando:
```bash
docker compose up -d
```

#### Opción B: PostgreSQL Local
Si prefieres utilizar una instalación local de PostgreSQL:
1. Inicia sesión en PostgreSQL y crea la base de datos:
   ```sql
   CREATE DATABASE agrosmart_db;
   ```
2. Asegúrate de configurar las credenciales correctas en `src/main/resources/application-prod.properties`.

### Paso 2: Ejecutar la Aplicación
Arranca la aplicación Spring Boot en el puerto `8165` usando el Maven Wrapper:

En Windows:
```bash
.\mvnw.cmd spring-boot:run
```
En macOS/Linux:
```bash
./mvnw spring-boot:run
```

### Paso 3: Ejecutar las Pruebas Unitarias
El proyecto cuenta con un conjunto de 13 pruebas unitarias y de integración que se ejecutan sin dependencias externas (usando Mockito y bases mockeadas):

```bash
.\mvnw.cmd test
```

---

## 📡 3. Tabla de Endpoints de la API Reactiva

Todos los endpoints devuelven tipos no bloqueantes de WebFlux (`Flux` o `Mono`). A continuación se detallan las rutas principales:

| Método | Endpoint | Parámetros | Retorno | Descripción |
| :---: | :--- | :--- | :--- | :--- |
| **GET** | `/api/productos` | Ninguno | `Flux<Producto>` | Lista los productos de categoría `Banano` que son válidos y comercializables, formateados en mayúsculas. |
| **GET** | `/api/productos/{id}` | `id` (path variable) | `Mono<Producto>` | Busca un producto por su clave primaria. Si no existe, devuelve un error **`404 Not Found`**. |
| **GET** | `/api/agrosmart/publicidad` | `producto`, `audiencia` (query params) | `Mono<String>` | Llama a LangChain4j para generar un slogan publicitario en texto plano. Soporta manejo de fallos y rate limits. |

### Ejemplos reales de llamadas con `curl`

#### 1. Obtener todos los productos comercializables
```bash
curl http://localhost:8165/api/productos
```
**Respuesta:**
```json
[
  {
    "id": 1,
    "nombre": "BANANO ORGANICO CAVENDISH",
    "categoria": "Banano",
    "precioUsd": 8.50,
    "correosNotificacion": ["ventas@agrosmart.ec", "exportacion@agrosmart.ec"]
  },
  {
    "id": 2,
    "nombre": "BANANO ORGANICO BABY",
    "categoria": "Banano",
    "precioUsd": 6.75,
    "correosNotificacion": ["pedidos@agrosmart.ec"]
  },
  {
    "id": 3,
    "nombre": "BANANO ORGANICO PREMIUM EXPORTACION",
    "categoria": "Banano",
    "precioUsd": 9.20,
    "correosNotificacion": ["comercial@agrosmart.ec", "logistica@agrosmart.ec"]
  }
]
```

#### 2. Buscar producto por ID existente
```bash
curl http://localhost:8165/api/productos/1
```
**Respuesta:**
```json
{
  "id": 1,
  "nombre": "Banano organico Cavendish",
  "categoria": "Banano",
  "precioUsd": 8.50,
  "correosNotificacion": ["ventas@agrosmart.ec", "exportacion@agrosmart.ec"]
}
```

#### 3. Buscar producto por ID inexistente (404)
```bash
curl -i http://localhost:8165/api/productos/9999
```
**Respuesta:**
```http
HTTP/1.1 404 Not Found
Content-Type: application/json
Content-Length: 127

{"timestamp":"2026-07-31T05:02:48.670Z","path":"/api/productos/9999","status":404,"error":"Not Found"}
```

#### 4. Generar frase publicitaria por IA
```bash
curl "http://localhost:8165/api/agrosmart/publicidad?producto=Banano%20organico%20Cavendish&audiencia=supermercados%20mayoristas"
```
**Respuesta:**
```text
"¡Aumenta tus ventas! Ofrecemos Banano orgánico Cavendish, fresco, sabroso y 100% natural."
```

---

## 🛠️ 4. Explicaciones Técnicas y Justificación de Diseño

### 4.1 Justificación de los Operadores Reactivos de Project Reactor

Para interactuar y procesar el flujo de datos de manera reactiva, se utilizaron los siguientes operadores con propósitos específicos:

1. **`Mono.fromCallable(Callable<T>)`**  
   *Justificación:* Envuelve la llamada síncrona y bloqueante de JPA (`repository.findAll()` o `repository.findById()`). Permite diferir de forma perezosa (lazy) la ejecución de la consulta hasta el momento en que se produce una suscripción activa, evitando llamadas ansiosas en el hilo del event loop.
2. **`.subscribeOn(Scheduler)`**  
   *Justificación:* Indica que las señales del flujo aguas arriba se ejecutarán en el planificador especificado (`Schedulers.boundedElastic()`). Es el puente que remueve el procesamiento bloqueante (JDBC e IA) de los hilos de WebFlux.
3. **`.flatMapMany(Function<T, Publisher<R>>)`**  
   *Justificación:* Transforma el `Mono<List<ProductoEntity>>` retornado del repositorio en un flujo continuo de tipo `Flux<ProductoEntity>`, permitiendo procesar y filtrar cada producto individualmente.
4. **`.map(Function<T, R>)`**  
   *Justificación:* Transforma los elementos del flujo. Se utiliza para mapear objetos `ProductoEntity` a `Producto` (modelo de dominio) y para aplicar la transformación de nombres a mayúsculas.
5. **`.filter(Predicate<T>)`**  
   *Justificación:* Filtra los productos según las reglas de negocio (comercializable si `precioUsd > 0` y la lista de notificaciones no está vacía), descartando los inválidos del flujo reactivo.
6. **`.doOnNext(Consumer<T>)`**  
   *Justificación:* Ejecuta un efecto secundario (escribir un registro en los logs) para cada elemento emitido exitosamente por el flujo, sin transformar el contenido del flujo ni alterarlo.
7. **`.defaultIfEmpty(T)`**  
   *Justificación:* Provee un valor por defecto (`PRODUCTO_GENERICO`) si la secuencia reactiva no emite ningún elemento (por ejemplo, si todos los productos fueron filtrados).
8. **`.switchIfEmpty(Publisher<T>)`**  
   *Justificación:* Desvía la ejecución del flujo a un publicador alternativo si el flujo original está vacío. En la búsqueda de productos por ID, se utiliza para emitir una señal de error reactiva (`Mono.error(new ProductoNoEncontradoException(id))`).
9. **`.timeout(Duration)`**  
   *Justificación:* Lanza un error de tiempo de espera (`TimeoutException`) si la llamada externa de la IA no emite una respuesta en el tiempo determinado (30 segundos).
10. **`.onErrorResume(Function<Throwable, Publisher<T>>)`**  
    *Justificación:* Intercepta fallas en la cadena reactiva (como un error de cuota o falta de red al llamar a OpenAI) y recupera el flujo de forma segura, retornando un mensaje de slogan por defecto (fallback) en lugar de propagar un error 500 al cliente.

---

### 4.2 El Puente Bloqueante → Reactivo con `boundedElastic`

La arquitectura web de Spring WebFlux corre sobre un servidor Netty que utiliza un **Event Loop** síncrono no bloqueante con una cantidad mínima de hilos (típicamente igual al número de núcleos del procesador). Si cualquiera de estos hilos del Event Loop se bloquea con operaciones síncronas tradicionales (como consultas JDBC a PostgreSQL usando JPA/Hibernate o peticiones HTTP bloqueantes al modelo de OpenAI), la capacidad global del servidor de procesar peticiones concurrentes se desploma inmediatamente, provocando congelamientos.

Para integrar tecnologías bloqueantes de forma segura sin comprometer la capacidad de respuesta de Netty, se implementó el aislamiento de hilos usando **`Schedulers.boundedElastic()`**:

```
[ Petición HTTP ] ──► [ Netty Event Loop ] ──► [ ProductoService ]
                            (Libre)                   │
                                                      ├─► subscribeOn(boundedElastic)
                                                      │          │
                                                      │   [ Hilos Secundarios Elastic ] (Bloqueados temporalmente)
                                                      │   - Consulta Hibernate JPA (JDBC)
                                                      │   - Llamada HTTP a OpenAI (LangChain4j)
                                                      │          │
                                                      ▼          ▼
                                                [ Flujo Reactivo completado y entregado a Netty ]
```

- Al envolver la llamada en `Mono.fromCallable(...)` y aplicar `.subscribeOn(Schedulers.boundedElastic())`, el framework delega la llamada bloqueante a un pool dinámico de hilos secundarios independientes.
- El hilo principal de Netty (`reactor-http-nio-X`) se libera de inmediato para atender otras solicitudes entrantes de manera concurrente.
- Una vez finalizada la consulta en el hilo del pool elástico, el resultado se propaga reactivamente hacia el hilo del Event Loop para ser entregado de vuelta al cliente de manera síncrona.
