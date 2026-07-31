# Evidencias del Proyecto - AgroSmart

Este archivo agrupa las evidencias generadas durante el desarrollo de las fases 1, 2 y 3 del proyecto.

---

## Fase 1 — Configuración y perfiles

### 1. Log de arranque de la aplicación
La aplicación compiló y se inició utilizando el perfil `prod` y escuchando en el puerto `8165`.

- Log completo: [fase1_log.txt](file:///c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/fase1_log.txt)
- Captura de pantalla del comando de la primera fase:
  ![Comando de la Primera Fase](/c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/ComandoPrimeraFaseA.png)

---

## Fase 2 — Persistencia con JPA/Hibernate

### 1. Estructura de la tabla (Schema)
La tabla `tbl_productos_base_65` se generó en PostgreSQL con las restricciones de clave primaria (`id_producto`), longitud máxima de 120 y unicidad en `nombre_producto`, y tipo `numeric(10,2)` en `precio_usd`.

- Detalle del esquema: [fase2_schema.txt](file:///c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/fase2_schema.txt)
- Captura de pantalla de la estructura de la tabla:
  ![Estructura de la Tabla](/c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/EstructuraTabla.png)

### 2. Siembras de Datos (Select Query)
Se insertaron exactamente 5 registros en la base de datos (3 productos válidos de categoría `Banano` con correos de contacto, y 2 productos inválidos).

- Detalle del SELECT: [fase2_select.txt](file:///c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/fase2_select.txt)
- Captura de pantalla de la tabla y los datos sembrados:
  ![Tabla de Productos y Datos Sembrados](/c:/Users/Keila/ProgramacionAvanzada/AgroSmart/agrosmart/docs/evidencias/Tabla.png)

---

## Fase 3 — Modelo inmutable y lógica funcional

### 1. Verificación de Compilación
Las nuevas clases `Producto` (modelo de dominio inmutable), `ProductoFilters` (lógica funcional mediante lambdas) y `ProductoMapper` (mapeo de JPA a dominio) compilan exitosamente junto con el resto del proyecto sin errores.

---

## Fase 4 — Servicio reactivo y aislamiento del bloqueo

### 1. Verificación de Compilación
Las nuevas clases `ProductoNoEncontradoException` (excepción de dominio reactiva) y `ProductoService` (capa de servicios con operadores reactivos e hilos aislados en `boundedElastic`) compilan exitosamente. Las firmas públicas devuelven `Flux` / `Mono` y no usan llamadas bloqueantes como `.block()`.

---

## Fase 5 — Módulo de IA con LangChain4j

### 1. Verificación de Integración y Conexión con OpenAI
Las nuevas clases `AgroSmartAIService` y `PublicidadService` compilan de manera correcta y la prueba de integración `PublicidadServiceIntegrationTest` verifica exitosamente la conexión al modelo `gpt-4o-mini` usando la API key `demo`.

- Log de ejecución del test mostrando el slogan generado:
  ```text
  ==================================================
  SLOGAN GENERADO POR LA IA: "Potencia tus ventas con nuestro Banano Cavendish Premium: calidad insuperable al por mayor."
  ==================================================
  [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.512 s -- in ec.edu.espe.agrosmart.service.PublicidadServiceIntegrationTest
  [INFO] BUILD SUCCESS
  ```
