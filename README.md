# Productos Service — Análisis SonarQube (U10 Post-Contenido 1)

## Descripción

Proyecto Spring Boot con código **intencionalmente imperfecto** diseñado para ser analizado con SonarQube. El objetivo es identificar bugs, code smells y medir la cobertura de pruebas con JaCoCo.

## Prerrequisitos

- JDK 21+, Maven 3.9+
- Docker Desktop en ejecución

## Paso 1 — Levantar SonarQube con Docker

```bash
docker run -d \
  --name sonarqube \
  -p 9000:9000 \
  -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true \
  sonarqube:community
```

Acceder a `http://localhost:9000` con `admin / admin` (cambiar la contraseña en el primer acceso).

Crear proyecto: **Projects → Create Project → Manually**
- Project name: `Productos Service`
- Project key: `com.universidad:productos-service`
- Generar y copiar el token de autenticación.

## Paso 2 — Compilar y ejecutar análisis

```bash
# Compilar, ejecutar pruebas y generar reporte JaCoCo
mvn clean verify

# Ejecutar análisis SonarQube (reemplazar TU_TOKEN)
mvn sonar:sonar -Dsonar.token=TU_TOKEN
```

Ver resultados en: `http://localhost:9000/dashboard?id=com.universidad%3Aproductos-service`

---

## Estado inicial del análisis

| Categoría        | Cantidad | Rating  |
|------------------|----------|---------|
| Bugs             | 0        | A       |
| Vulnerabilidades | 0        | A       |
| Code Smells      | 3        | A       |
| Cobertura        | 5.3%     | —       |
| Complejidad      | 27       | —       |
| Quality Gate     | OK       | —       |

---

## Hallazgos principales identificados

### Code Smell 1: Inyección por campo en lugar de constructor
- **Archivo:** `ProductoService.java`, línea 14
- **Regla:** `java:S6813`
- **Descripción:** `@Autowired` sobre campo privado. El campo no puede ser `final`, dificulta las pruebas unitarias y viola los principios de diseño de Spring.
- **Severidad:** Major

### Code Smell 2: Parámetros de método sin utilizar
- **Archivo:** `ProductoService.java`, línea 19
- **Regla:** `java:S1172`
- **Descripción:** Los parámetros `cat`, `activo` y `proveedor` de `procesarProducto` se declaran pero nunca se usan. Corresponde al TODO pendiente de implementar.
- **Severidad:** Major

### Code Smell 3: Comentario TODO sin resolver
- **Archivo:** `ProductoService.java`, línea 39
- **Regla:** `java:S1135`
- **Descripción:** Existe un comentario `// TODO: implementar lógica de categoría y proveedor` que indica funcionalidad incompleta.
- **Severidad:** Info

### Problemas adicionales identificados manualmente

#### Bug potencial: Retorno de null sin manejo
- **Archivo:** `ProductoService.java`, línea 48
- **Descripción:** `buscar(Long id)` retorna `null` cuando el producto no existe en lugar de lanzar una excepción. El controller puede devolver HTTP 200 con cuerpo vacío en lugar de 404.
- **Severidad:** Major

#### Bug potencial: Campo sin restricción de nulabilidad
- **Archivo:** `Producto.java`, línea 14
- **Descripción:** El campo `nombre` no tiene `@Column(nullable=false)`, permitiendo persistir productos sin nombre en la base de datos.
- **Severidad:** Minor

#### Code Smell: Comparación con cadena vacía
- **Archivo:** `ProductoService.java`, línea 22
- **Descripción:** `n.equals("")` no detecta cadenas con solo espacios en blanco. Debería usarse `n.isBlank()`.

#### Code Smell: Lógica de negocio en entidad JPA
- **Archivo:** `Producto.java`, línea 19
- **Descripción:** `getEstado()` mezcla lógica de dominio con la entidad de persistencia (violación del principio de responsabilidad única).

#### Code Smell: Rama inalcanzable (dead code)
- **Archivo:** `Producto.java`, línea 27
- **Descripción:** El último `return "DESCONOCIDO"` en `getEstado()` nunca puede ejecutarse dado que las condiciones anteriores cubren todos los casos posibles.

---

## Capturas del dashboard

![Dashboard SonarQube](docs/sonar-dashboard.png)
![Detalle Code Smells](docs/sonar-issues.png)
