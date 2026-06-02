# Sistema de Gestión de Pedidos — Unidad 12

**Universidad Francisco de Paula Santander**  
Patrones de Diseño de Software — Ingeniería de Sistemas — 2026

---

## Descripción

Sistema de gestión de pedidos construido con **Spring Boot 3.x** que integra cuatro patrones de diseño sobre una arquitectura hexagonal (ports & adapters). El punto de partida fue un servicio monolítico con lógica mezclada; el resultado final es un diseño desacoplado y verificable.

---

## Arquitectura del Sistema

```
com.empresa.pedidos/
├── dominio/                        ← Núcleo: entidades, enums, eventos, puertos
│   ├── Pedido.java
│   ├── TipoPedido.java
│   ├── EstadoPedido.java
│   ├── PedidoProcesadoEvent.java   ← Evento de dominio (Observer)
│   └── puertos/
│       ├── ProcesadorPedido.java   ← Puerto Strategy
│       ├── RepositorioPedidos.java ← Puerto repositorio
│       └── ServicioNotificacion.java
├── aplicacion/
│   └── ProcesadorPedidoFactory.java ← Patrón Factory
├── infraestructura/
│   ├── persistencia/
│   │   └── RepositorioPedidosJpa.java
│   └── notificaciones/
│       ├── NotificacionEmail.java  ← Observer (listener de evento)
│       └── NotificacionLog.java    ← Observer (listener de evento)
└── adaptadores/
    ├── procesadores/               ← Estrategias concretas (Strategy)
    │   ├── ProcesadorPedidoEstandar.java
    │   ├── ProcesadorPedidoExpress.java
    │   └── ProcesadorPedidoInternacional.java
    ├── facade/
    │   └── FachadaPedidos.java     ← Patrón Facade
    └── rest/
        └── PedidoController.java
```

---

## Patrones Implementados

### 1. Strategy — Desacoplar el algoritmo de cálculo

**Problema:** el servicio legacy usaba un `if/else if` por tipo de pedido para calcular el costo, lo que aumentaba la complejidad ciclomática cada vez que se añadía un tipo nuevo.

**Solución:** se definió el puerto `ProcesadorPedido` (interfaz) con tres implementaciones concretas:

| Tipo | Fórmula | Clase |
|------|---------|-------|
| ESTANDAR | `subtotal × 1.1` | `ProcesadorPedidoEstandar` |
| EXPRESS | `subtotal × 1.3` | `ProcesadorPedidoExpress` |
| INTERNACIONAL | `subtotal × 1.5 + $25` | `ProcesadorPedidoInternacional` |

Añadir un nuevo tipo de pedido solo requiere crear una nueva clase `@Component` — sin modificar código existente (Principio Abierto/Cerrado).

---

### 2. Factory — Selección dinámica de Strategy

**Problema:** alguien tiene que seleccionar qué Strategy usar según el `TipoPedido` del pedido entrante.

**Solución:** `ProcesadorPedidoFactory` recibe por inyección de Spring la lista de todos los `ProcesadorPedido` registrados y los indexa en un `Map<TipoPedido, ProcesadorPedido>`. El cliente (`FachadaPedidos`) solo llama `factory.obtener(tipo)` — no conoce ninguna implementación concreta.

**Beneficio:** agregar un nuevo tipo de pedido no requiere modificar la Factory ni la Facade — Spring lo inyecta automáticamente.

---

### 3. Observer — Notificación desacoplada con Spring Events

**Problema:** el servicio legacy llamaba directamente a `JavaMailSender`, acoplando el servicio de negocio al mecanismo de notificación.

**Solución:** cuando la Facade procesa un pedido, publica un `PedidoProcesadoEvent` (evento de dominio). Dos listeners independientes reaccionan:

- **`NotificacionEmail`** → simula envío de email al cliente
- **`NotificacionLog`** → registra en el log de auditoría

La `FachadaPedidos` no conoce cuántos ni cuáles listeners existen — solo publica el evento. Agregar un nuevo canal de notificación (SMS, push) solo requiere crear un nuevo `@Component` con `@EventListener`.

---

### 4. Facade — Simplificar la interfaz para el controlador REST

**Problema:** sin Facade, el controlador REST tendría que conocer la Factory, el Repositorio, el Publisher de eventos y las Strategies — altísimo acoplamiento.

**Solución:** `FachadaPedidos` unifica en tres métodos simples:

```java
Pedido crearPedido(Pedido pedido)       // Strategy + Factory + Repositorio + Observer
Optional<Pedido> buscarPorId(Long id)   // Repositorio
List<Pedido> listarTodos()              // Repositorio
```

`PedidoController` solo tiene `FachadaPedidos` como dependencia. **Cyclomatic Complexity = 1**.

---

## Métricas de Calidad (SonarQube)

| Métrica | Antes (Legacy) | Después (Refactorizado) |
|---------|---------------|------------------------|
| Cyclomatic Complexity (ServicioPedidos) | 4 | 1 |
| Cognitive Complexity (ServicioPedidos) | 6 | 0 |
| Acoplamiento a JavaMailSender | Directo | Eliminado |
| Acoplamiento a JPA desde aplicación | Directo | Solo vía puerto |
| Cobertura de pruebas | — | > 80% |
| Quality Gate | — | ✅ Passed |

> Ver imágenes en la carpeta `capturas/`

---

## Prerrequisitos

- Java 17+
- Maven 3.8+
- Docker (para SonarQube, opcional)

---

## Cómo ejecutar

```bash
# Compilar y ejecutar pruebas
mvn clean verify

# Iniciar la aplicación
mvn spring-boot:run

# La API queda disponible en http://localhost:8080
```

### Endpoints disponibles

```bash
# Crear pedido ESTANDAR
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"cliente":"Ana García","tipo":"ESTANDAR","subtotal":200.0}'

# Crear pedido EXPRESS
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"cliente":"Carlos López","tipo":"EXPRESS","subtotal":150.0}'

# Crear pedido INTERNACIONAL
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"cliente":"María Torres","tipo":"INTERNACIONAL","subtotal":300.0}'

# Listar todos los pedidos
curl http://localhost:8080/api/pedidos

# Buscar pedido por ID
curl http://localhost:8080/api/pedidos/1
```

---

## Análisis con SonarQube

```bash
# Levantar SonarQube en Docker
docker run -d -p 9000:9000 sonarqube:lts-community

# Ejecutar análisis (reemplazar <token> con el token generado en http://localhost:9000)
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=pedidos-integrado \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=<token>
```

---

## Pruebas

| Clase de prueba | Tipo | Patrón verificado |
|----------------|------|-------------------|
| `ProcesadorPedidoFactoryTest` | Unitaria | Factory |
| `ProcesadorPedidoStrategyTest` | Unitaria | Strategy |
| `FachadaPedidosIntegrationTest` | Integración (`@SpringBootTest`) | Facade + Observer |
| `ArquitecturaTest` | Arquitectura (ArchUnit) | Desacoplamiento de capas |

```bash
mvn test
```

---

## Estructura de commits sugerida

```
git commit -m "feat: estructura base del proyecto y entidades de dominio"
git commit -m "feat: patrón Strategy - procesadores de pedidos por tipo"
git commit -m "feat: patrón Factory - selección dinámica de strategy"
git commit -m "feat: patrón Observer - notificaciones con Spring Events"
git commit -m "feat: patrón Facade - FachadaPedidos y controlador REST"
git commit -m "test: pruebas unitarias, integración y ArchUnit"
```

---

## Validación Arquitectónica (ArchUnit)

Las reglas de arquitectura están codificadas como pruebas ejecutables en `ReglasArquitectura.java` y se verifican automáticamente en cada build.

```bash
# Ejecutar solo las reglas de arquitectura
mvn test -Dtest=ReglasArquitectura
# Salida esperada: Tests run: 5, Failures: 0, Errors: 0
```

| # | Nombre de regla | Qué garantiza |
|---|----------------|---------------|
| 1 | `dominioAislado` | El paquete `dominio` no depende de `infraestructura`, `adaptadores`, JPA ni Spring Mail |
| 2 | `controladorSoloAccedeFacade` | `PedidoController` solo accede a `FachadaPedidos` y clases de dominio/Spring Web |
| 3 | `puertosDebenSerInterfaces` | Todo lo que esté en `dominio.puertos` debe ser una interfaz Java |
| 4 | `procesadoresImplementanPuertoProcesador` | Todo lo que esté en `adaptadores.procesadores` implementa `ProcesadorPedido` |
| 5 | `infraestructuraNoAccedeARestAdapters` | El paquete `infraestructura` no accede a `adaptadores.rest` |

### Pipeline de GitHub Actions

El workflow `.github/workflows/arquitectura.yml` ejecuta las 5 reglas en cada `push` a `main` o `develop` y en cada Pull Request hacia `main`.

Ver capturas en la carpeta `capturas/`:
- `pipeline-verde.png` — todas las reglas pasan ✅
- `pipeline-rojo.png` — violación intencional detectada ❌

---

## Decisiones de Diseño (ADR)

La carpeta `docs/adr/` documenta las tres decisiones arquitectónicas principales:

| Archivo | Decisión |
|---------|---------|
| [ADR-001](docs/adr/ADR-001.md) | Arquitectura Hexagonal para aislar el dominio |
| [ADR-002](docs/adr/ADR-002.md) | Factory + Strategy para selección de procesador |
| [ADR-003](docs/adr/ADR-003.md) | Spring Events (Observer) para notificaciones desacopladas |
