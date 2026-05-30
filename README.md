# Report Service 📊

Microservicio REST para la generación de reportes sobre hábitos de gasto y recomendaciones financieras, desarrollado con Spring Boot siguiendo arquitectura hexagonal.

## Tech Stack

| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.14 |
| Spring Security | JWT (stateless) |
| Spring Data JPA | Incluido |
| PostgreSQL | 15+ |
| Lombok | 1.18.36 |
| JJWT | 0.12.6 |
| SpringDoc OpenAPI | 2.8.8 |

## Arquitectura Hexagonal (Scaffold Bancolombia)

```
com.udea.reportservice/
│
├── application/                        → Capa de aplicación
│   └── config/                         → Configuración de beans y OpenAPI
│
├── domain/                             → Capa de dominio (lógica de negocio pura)
│   ├── model/                          → Entidades de dominio (POJOs)
│   ├── usecase/                        → Casos de uso (lógica de negocio)
│   ├── gateway/                        → Puertos de salida (interfaces)
│   └── exception/                      → Excepciones y constantes de dominio
│
└── infrastructure/                     → Capa de infraestructura
    ├── driven/                         → Adaptadores de salida (driven adapters)
    │   ├── persistence/
    │   │   ├── entity/                 → Entidades JPA (read-only)
    │   │   ├── repository/             → Repositorios Spring Data
    │   │   └── adapter/               → Implementación de gateways
    │   └── security/                   → Seguridad JWT
    │       ├── JwtProvider             → Parseo y validación de tokens
    │       ├── JwtAuthenticationFilter → Filtro HTTP de autenticación
    │       └── SecurityConfig          → Configuración Spring Security
    │
    └── entrypoint/                     → Adaptadores de entrada (driving adapters)
        └── rest/
            ├── controller/             → REST Controllers
            └── handler/               → Manejo global de excepciones
```

### Principios de la arquitectura

- **Dominio independiente**: No tiene dependencias de Spring ni de infraestructura
- **Puertos y adaptadores**: Los gateways (interfaces) definen contratos que la infraestructura implementa
- **Inyección de dependencias**: Los use cases se configuran como beans en la capa de aplicación
- **Seguridad como adaptador driven**: La validación JWT es un detalle de infraestructura
- **Base de datos compartida**: Lee directamente las tablas `expenses`, `incomes` y `categories` del income-service

## Autenticación

La autenticación se gestiona en el microservicio `financial-management` (puerto 8080). Este servicio **valida el token JWT** que viene en el header `Authorization: Bearer <token>`.

El token JWT debe contener el claim `userId` con el ID del usuario autenticado. El `userId` se extrae automáticamente del token, no se envía en el body del request.

> **Importante:** Todos los microservicios deben compartir la misma clave secreta JWT (`JWT_SECRET`).

## API Endpoints

Todos los endpoints (excepto Swagger) requieren header `Authorization: Bearer <token>`.

| Método | Ruta | Descripción | Response |
|--------|------|-------------|----------|
| GET | `/api/reports/monthly?year=&month=` | Reporte mensual por categoría | `200 OK` |
| GET | `/api/reports/comparison?year1=&month1=&year2=&month2=` | Comparación entre dos meses | `200 OK` |
| GET | `/api/recommendations?year=&month=` | Recomendaciones financieras del mes | `200 OK` |

### Ejemplo de request — Reporte mensual

```bash
curl -X GET "http://localhost:8082/api/reports/monthly?year=2025&month=6" \
  -H "Authorization: Bearer <token>"
```

### Ejemplo de response — Reporte mensual

```json
{
  "year": 2025,
  "month": 6,
  "totalExpense": 1500000,
  "distribution": [
    { "categoryId": 1, "categoryName": "Alimentación", "totalAmount": 600000, "percentage": 40.00 },
    { "categoryId": 2, "categoryName": "Transporte", "totalAmount": 450000, "percentage": 30.00 },
    { "categoryId": 3, "categoryName": "Entretenimiento", "totalAmount": 300000, "percentage": 20.00 },
    { "categoryId": 4, "categoryName": "Salud", "totalAmount": 150000, "percentage": 10.00 }
  ],
  "topCategories": [
    { "categoryId": 1, "categoryName": "Alimentación", "totalAmount": 600000, "percentage": 40.00 },
    { "categoryId": 2, "categoryName": "Transporte", "totalAmount": 450000, "percentage": 30.00 },
    { "categoryId": 3, "categoryName": "Entretenimiento", "totalAmount": 300000, "percentage": 20.00 }
  ]
}
```

### Ejemplo de response — Sin datos

```json
{
  "message": "No hay datos disponibles para el período seleccionado",
  "suggestion": "Registra transacciones en el módulo de gastos para generar reportes"
}
```

### Ejemplo de request — Comparación entre meses

```bash
curl -X GET "http://localhost:8082/api/reports/comparison?year1=2025&month1=5&year2=2025&month2=6" \
  -H "Authorization: Bearer <token>"
```

### Ejemplo de response — Comparación

```json
{
  "year1": 2025,
  "month1": 5,
  "year2": 2025,
  "month2": 6,
  "comparisons": [
    {
      "categoryId": 1,
      "categoryName": "Alimentación",
      "amountMonth1": 500000,
      "amountMonth2": 600000,
      "difference": 100000,
      "increased": true
    },
    {
      "categoryId": 2,
      "categoryName": "Transporte",
      "amountMonth1": 450000,
      "amountMonth2": 300000,
      "difference": -150000,
      "increased": false
    }
  ]
}
```

### Validaciones

| Caso | Status | Mensaje |
|------|--------|---------|
| Mes fuera de rango (1-12) | `400` | El mes debe estar entre 1 y 12 |
| Año < 2025 o > año actual | `400` | El año debe ser mayor o igual a 2025 y no superior al año actual |
| Período futuro | `400` | No se puede consultar un período futuro |
| Mismos períodos en comparación | `400` | Los dos períodos a comparar no pueden ser iguales |
| Parámetro faltante | `400` | El parámetro 'X' es obligatorio |
| Parámetro no numérico | `400` | El parámetro 'X' debe ser un número entero válido |
| Sin token / token inválido | `401` | Unauthorized |

### Ejemplo de request — Recomendaciones

```bash
curl -X GET "http://localhost:8082/api/recommendations?year=2025&month=6" \
  -H "Authorization: Bearer <token>"
```

### Ejemplo de response — Recomendaciones

```json
[
  {
    "type": "CATEGORY_OVERSPENDING",
    "message": "Considera reducir gastos en Entretenimiento para mejorar tu ahorro",
    "category": "Entretenimiento",
    "currentPercentage": "35.00%",
    "recommendedPercentage": "30% o menos",
    "suggestions": null
  },
  {
    "type": "NO_SAVINGS",
    "message": "No estás ahorrando este mes, intenta reducir gastos variables",
    "category": "Entretenimiento",
    "currentPercentage": null,
    "recommendedPercentage": null,
    "suggestions": ["Reduce gastos en Entretenimiento"]
  },
  {
    "type": "HEALTHY_SAVINGS",
    "message": "Excelentes hábitos, considera invertir tu excedente de ahorro",
    "category": null,
    "currentPercentage": null,
    "recommendedPercentage": null,
    "suggestions": [
      "CDT (Certificado de Depósito a Término) - Riesgo bajo",
      "Fondos de inversión colectiva - Riesgo medio",
      "Acciones o ETFs - Riesgo alto"
    ]
  }
]
```

## Ejecutar la aplicación

```bash
./mvnw spring-boot:run
```

El servicio corre en el puerto **8082**.

## Documentación Swagger

Con la aplicación corriendo:

- Swagger UI: http://localhost:8082/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8082/v3/api-docs

> Usa el botón **Authorize** en Swagger UI para ingresar el token JWT antes de probar los endpoints.

## Relación con otros microservicios

| Microservicio | Puerto | Descripción |
|---------------|--------|-------------|
| financial-management | 8080 | Gestión de usuarios y autenticación (emite JWT) |
| income-service | 8081 | Gestión de ingresos, gastos, categorías y presupuestos |
| report-service | 8082 | Reportes de hábitos de gasto y recomendaciones (lee BD de income-service) |
