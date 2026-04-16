# 📋 API de Gestión de Tareas - Daniel Bastidas

[![Java](https://img.shields.io/badge/Java-21-blue?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.5-green?style=flat-square&logo=spring)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-24.0.0-blue?style=flat-square&logo=docker)](https://www.docker.com/)
[![Swagger](https://img.shields.io/badge/Swagger-3.0.0-yellow?style=flat-square&logo=swagger)](https://swagger.io/)
[![H2 Database](https://img.shields.io/badge/H2%20DB-2.1.214-lightblue?style=flat-square)](https://h2database.com/)
[![MapStruct](https://img.shields.io/badge/MapStruct-1.6.3-orange?style=flat-square&logo=mapstruct)](https://mapstruct.org/)
[![Maven](https://img.shields.io/badge/Maven-3.11.0-C60C69?style=flat-square&logo=apache-maven)](https://maven.apache.org/)

---

## 📌 Descripción

API REST para gestión de tareas desarrollada con Spring Boot. Incluye CRUD completo, validación de datos, manejo de errores y persistencia en H2 (base de datos en memoria). Diseñada bajo principios de arquitectura limpia y preparada para despliegue en contenedores.

---

## 🛠️ Tecnologías Principales

- **Spring Boot 4.0.5** - Framework web
- **Docker** - Contenerización para despliegue consistente.
- **Swagger/OpenAPI** - Documentación interactiva
- **MapStruct 1.6.3** - Mapeo de objetos de alto rendimiento.
- **H2 Database** - BD en memoria
- **Maven** - Gestión de dependencias
- **JUnit 5 + Mockito** - Testing


---

## 🚀 Inicio Rápido

### Requisitos Previos
- JDK 21+
- Maven 3.6+ (o usar Maven Wrapper incluido)
- Docker Desktop (opcional, para ejecución en contenedores).

## Opción A: Ejecución Local (Maven)

### 1. Compilar el Proyecto
```bash

cd api-tareas
./mvnw clean compile
```

### 2. Ejecutar Pruebas 🧪
Incluye 24 pruebas unitarias con cobertura ~95%.

```bash

./mvnw test
```
**Resultado esperado**: `Tests run: 24, Failures: 0, Errors: 0`

### 3. Ejecutar la Aplicación
```bash

./mvnw spring-boot:run
```

### 4. Acceder a la Aplicación
- **API Base**: `http://localhost:8080`
- **Documentación Swagger**: `http://localhost:8080/swagger-ui.html`
- **Consola H2 (Base de Datos)**: `http://localhost:8080/h2-console`
  - Usa esto para verificar la conexión y ver los datos iniciales.
  - **JDBC URL**: `jdbc:h2:mem:tareasdb`
  - **Usuario**: `sa`
  - **Contraseña**: (vacío)

---

## Opción B: Ejecución con Docker 🐳

### 1. Construir la imagen optimizada
```bash

# 1. Desde la carpeta raíz del proyecto y con Docker Desktop corriendo o con el Docker Engine activo:
docker build -t api-tareas .
```
> 💡 **Nota**: Durante la Build se ejecutarán los test unitarios. Si alguno falla la imagen no se generará.

### 2. Levantar el contenedor
```bash

docker run -p 8080:8080 api-tareas
```
### 3. Acceder a la Aplicación
- **API Base**: `http://localhost:8080`
- **Documentación Swagger**: `http://localhost:8080/swagger-ui.html`
- **Consola H2 (Base de Datos)**: `http://localhost:8080/h2-console`
  - Usa esto para verificar la conexión y ver los datos iniciales.
  - **JDBC URL**: `jdbc:h2:mem:tareasdb`
  - **Usuario**: `sa`
  - **Contraseña**: (vacío)

---

## 📖 Comprobar permanencia en la base de datos H2
> 💡 **Nota sobre los datos**: La aplicación cuenta con un componente de inicialización automática (*Data Seeding*) que puebla la base de datos con tareas de ejemplo al arrancar. Esto permite que los endpoints sean funcionales y testeables desde el primer segundo sin necesidad de cargas manuales.
#### `http://localhost:8080/h2-console`
####   Confirma que la URL de conexión es correcta, probar conexión y luego conectar.
  ![connectionTest1.png](docs/img/connectionTest1.png)


#### Una vez conectado, ejecuta una consulta simple para comprobar que la tabla se inicializó con datos. 

![connectionTest2.png](docs/img/connectionTest2.png)

---

## 📖 Comprobar documentacion Swagger
#### `http://localhost:8080/swagger-ui.html`
#### Verifica que la documentación se carga correctamente y muestra los endpoints disponibles.
![swaggerTest1.png](docs/img/swaggerTest1.png)
#### Podrás hacer pruebas directamente desde la interfaz de Swagger UI,lo que facilita la interacción con la API sin necesidad de herramientas externas como Postman.
#### Respuesta de `GET /api/tareas`
![swaggerTest2.png](docs/img/swaggerTest2.png)

#### Respuesta de `POST /api/tareas` y el cuerpo JSON de la tarea
![swaggerTest3.png](docs/img/swaggerTest3.png)

---

## 📚 Endpoints Principales

- **GET** `/api/tareas` - Listar tareas (opcional: `?estado=PENDIENTE|COMPLETADA`)
- **GET** `/api/tareas/{id}` - Obtener tarea por ID
- **POST** `/api/tareas` - Crear tarea (JSON: `titulo`, `descripcion`, `estado`)
- **PATCH** `/api/tareas/{id}/estado?nuevoEstado=COMPLETADA` - Actualizar estado
- **DELETE** `/api/tareas/{id}` - Eliminar tarea

---

## 💡 Decisiones de Arquitectura y Diseño

### Patrones Aplicados
- ✅ **Arquitectura Multinivel o Capas**: Separación entre controladores (REST), servicios (Lógica) y repositorios (Datos).
- ✅ **DTOs vs Entidades**: Separación de concerns
- ✅ **MapStruct**: Mapeo de objetos por generación de código en tiempo de compilación (más eficiente que la reflexión).
- ✅ **Global Exception Handler**: Manejo centralizado
- ✅ **Validación de Enums**: La API es flexible con los estados (insensible a mayúsculas) y devuelve errores descriptivos con los valores permitidos si el dato es inválido.
- ✅ **Validación Multiestrato**: Entrada + Negocio + Excepciones

### Tecnologías Justificadas
- ✅ **Java 21 & Records**: Long Term Support (LTS) version más reciente, Aprovecho `Records` para los `DTOs` y programación funcional, lo que reduce el código boilerplate y mejora la legibilidad.
- ✅ **Spring Boot**: Reduce boilerplate, autoconfiguradores
- ✅ **Docker**: Portabilidad total gracias a la contenerización. La API es agnóstica al sistema operativo.
- ✅ **H2**: No requiere instalación, perfecta para pruebas
- ✅ **JUnit 5 + Mockito**: Testing moderno y robusto
- ✅ **Swagger**: Documentación interactiva y testeo directo

---

## 📈 Métricas del Proyecto

- **Líneas de Código**: ~1,500
- **Pruebas Unitarias**: 24 (100% pasando)
- **Cobertura**: ~95%
- **Dependencias Maven**: 15+
- **Tiempo Compilación**: ~6 segundos
- **Tiempo Inicio**: ~7 segundos

---



## 📋 Requisitos Cumplidos

✅ **1. Crear una tarea** - POST /api/tareas  
✅ **2. Listar todas las tareas** - GET /api/tareas  
✅ **3. Actualizar estado de tarea** - PATCH /api/tareas/{id}/estado  
✅ **4. Eliminar una tarea** - DELETE /api/tareas/{id}  
✅ **5. Persistencia** - H2 en memoria  
✅ **6. Validación de datos** - Título obligatorio + Bean Validation  
✅ **7. Manejo de errores** - HTTP codes + JSON responses  
✅ **8. Testing unitario** - 24 pruebas completas  
✅ **9. Build Maven** - Compilación exitosa  
✅ **10. README** - Documentación profesional  

---


## 🗂️ Estructura del Proyecto

```
api-tareas/
├── src/main/java/com/informa/api_tareas/
│   ├── controller/       # Endpoints REST
│   ├── service/          # Lógica de negocio
│   ├── entity/           # Entidades JPA
│   ├── repository/       # Acceso a datos
│   └── config/           # Configuraciones
├── src/test/java/        # Pruebas
├── resources/
│   └── application.yaml  # Configuración
├── pom.xml               # Dependencias Maven
├── Dockerfile            # Plano de la imagen Docker
├── README.md             # Manual del proyecto
└── docs/img/             # imágenes para README
```

---



**Fecha**: Abril 2026  
**Versión**: 1.0.0  
**Estado**: ✅ COMPLETO Y TESTADO  
**Autor**: Daniel Bastidas
