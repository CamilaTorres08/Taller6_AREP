# Taller 6 - Aplicación de Gestión de Propiedades con Arquitectura Segura

## Introducción

Este proyecto implementa una aplicación web segura para la gestión de propiedades inmobiliarias, 
desarrollada como parte del [Taller 5](https://github.com/CamilaTorres08/Taller5_AREP.git). 
La aplicación sigue las mejores prácticas de seguridad y está diseñada para ser desplegada en AWS.

### Arquitectura del Sistema

La aplicación implementa una arquitectura de dos servidores con enfoque en seguridad:

- **Servidor 1 (Apache)**: Sirve el cliente HTML+JavaScript de forma asíncrona a través de conexiones TLS seguras
- **Servidor 2 (Spring Framework)**: Maneja los servicios backend con endpoints RESTful protegidos por TLS
- **Servidor 3 (MySQL)**: Base de datos que almacena la información de las propiedades y los usuarios.

## Características de Seguridad Implementadas

### Autenticación y Autorización
- **Autenticación de usuarios** con Spring Security
- **Almacenamiento seguro de contraseñas** usando BCrypt con factor de costo 10
- **Gestión de sesiones** con cookies seguras (HttpOnly, Secure, SameSite)
- **Protección CSRF** configurada para APIs REST

### Encriptación y Comunicación Segura
- **TLS/SSL** para todas las comunicaciones
- **Certificados Let's Encrypt** para conexiones HTTPS
- **CORS configurado** para permitir comunicación segura entre dominios
- **Validación de datos** en todos los endpoints

### Configuración de Seguridad
```java
// Configuración de cookies seguras
sessionCookieConfig.setHttpOnly(true);
sessionCookieConfig.setSecure(true);
sessionCookieConfig.setAttribute("SameSite", "None");

// Encriptación de contraseñas
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(10);
}
```

## Tecnologías Utilizadas

### Backend
- **Spring Boot 3.5.6** - Framework principal
- **Spring Security** - Autenticación y autorización
- **Spring Data JPA** - Persistencia de datos
- **H2 Database** - Base de datos en memoria (desarrollo)
- **MySQL** - Base de datos de producción
- **Java 21** - Lenguaje de programación

### Frontend
- **HTML5** - Estructura de la aplicación
- **JavaScript (ES6+)** - Lógica del cliente
- **Tailwind CSS** - Framework de estilos
- **Fetch API** - Comunicación asíncrona con el backend

### DevOps
- **Docker** - Containerización
- **Maven** - Gestión de dependencias
- **AWS** - Plataforma de despliegue

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/edu/eci/arep/taller6/
│   │   ├── config/
│   │   │   └── WebSecurityConfig.java          # Configuración de seguridad
│   │   ├── controller/
│   │   │   ├── PropertyController.java         # API REST para propiedades
│   │   │   ├── RegisterController.java         # API REST para usuarios
│   │   │   └── ErrorHandler.java               # Manejo de errores
│   │   ├── model/
│   │   │   ├── Property.java                   # Entidad de propiedades
│   │   │   ├── SystemUser.java                 # Entidad de usuarios
│   │   │   └── DTO/                            # Objetos de transferencia de datos
│   │   ├── service/                            # Lógica de negocio
│   │   ├── repository/                         # Acceso a datos
│   │   └── exception/                          # Excepciones personalizadas
│   └── resources/
│       ├── static/                             # Archivos estáticos (HTML, CSS, JS)
│       └── application.properties              # Configuración de la aplicación
└── test/                                       # Pruebas unitarias
```

## Instalación y Configuración

### Prerrequisitos
- Java 21 o superior
- Maven 3.6+
- Docker (opcional)
- MySQL (para producción)

### Instalación Local

1. **Clonar el repositorio**
```bash
git clone <repository-url>
cd Taller6_AREP
```

2. **Compilar el proyecto**
```bash
mvn clean compile
```

3. **Ejecutar las pruebas**
```bash
mvn test
```

4. **Ejecutar la aplicación**
```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

### Configuración de Base de Datos

#### Desarrollo (H2)
La aplicación está configurada para usar H2 en memoria por defecto. Accede a la consola H2 en:
`http://localhost:8080/h2-console`

#### Producción (MySQL)
Para usar MySQL, descomenta las siguientes líneas en `application.properties`:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${MYSQL_USER}
spring.datasource.password=${MYSQL_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

## Despliegue con Docker

### Construir la imagen
```bash
mvn clean package
docker build -t taller6-app .
```

### Ejecutar el contenedor
```bash
docker run -p 8080:8080 taller6-app
```

## Despliegue en AWS

### Configuración del Servidor Apache (Frontend)

1. **Instalar Apache**
```bash
sudo yum update -y
sudo yum install -y httpd
sudo systemctl start httpd
sudo systemctl enable httpd
```

2. **Configurar SSL con Let's Encrypt**
```bash
sudo yum install -y certbot python3-certbot-apache
sudo certbot --apache -d your-domain.com
```

3. **Configurar archivos estáticos**
```bash
sudo cp -r src/main/resources/static/* /var/www/html/
```

### Configuración del Servidor Spring (Backend)

1. **Configurar SSL para Spring Boot**
```bash
# Generar certificado para el backend
sudo certbot certonly --standalone -d api.your-domain.com
```

2. **Configurar application.properties para producción**
```properties
server.port=8443
server.ssl.key-store=/etc/letsencrypt/live/api.your-domain.com/keystore.p12
server.ssl.key-store-password=your-password
server.ssl.key-store-type=PKCS12
```

## API Endpoints

### Autenticación
- `POST /api/register` - Registrar nuevo usuario
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/logout` - Cerrar sesión
- `GET /api/register/me` - Obtener información del usuario actual

### Propiedades
- `GET /api/properties` - Obtener propiedades con filtros y paginación
- `GET /api/properties/{id}` - Obtener propiedad por ID
- `POST /api/properties` - Crear nueva propiedad
- `PUT /api/properties/{id}` - Actualizar propiedad
- `DELETE /api/properties/{id}` - Eliminar propiedad

### Parámetros de Filtrado
- `location` - Filtrar por ubicación
- `price` - Filtrar por precio máximo
- `sizeProperty` - Filtrar por tamaño mínimo
- `page` - Número de página
- `size` - Tamaño de página

## Pruebas

### Ejecutar todas las pruebas
```bash
mvn test
```

### Ejecutar pruebas específicas
```bash
mvn test -Dtest=PropertyControllerTest
```

### Pruebas de integración
```bash
mvn verify
```

## Funcionalidades de la Aplicación

### Gestión de Usuarios
- Registro de nuevos usuarios con validación
- Autenticación segura con hash de contraseñas
- Gestión de sesiones con cookies seguras

### Gestión de Propiedades
- **CRUD completo** de propiedades inmobiliarias
- **Búsqueda y filtrado** por ubicación, precio y tamaño
- **Paginación** para manejo eficiente de grandes volúmenes
- **Interfaz responsive** con diseño moderno

### Características del Frontend
- **Carga asíncrona** de datos
- **Interfaz intuitiva** con Tailwind CSS
- **Modales** para edición y visualización
- **Validación en tiempo real**
- **Manejo de errores** con mensajes informativos

## Configuración de Seguridad

### Variables de Entorno Requeridas
```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/taller6"
export MYSQL_USER="your-username"
export MYSQL_PASSWORD="your-password"
```

### Configuración de CORS
```java
configuration.setAllowedOrigins(Arrays.asList("https://your-frontend-domain.com"));
configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
configuration.setAllowCredentials(true);
```

## Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

## Autores

- Andrea Camila Torres González
