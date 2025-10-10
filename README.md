# Diseño de aplicaciones seguras

## Introducción

Este proyecto implementa una aplicación web segura para la gestión de propiedades inmobiliarias, 
desarrollada como parte del [Taller 5](https://github.com/CamilaTorres08/Taller5_AREP.git). 
La aplicación sigue las mejores prácticas de seguridad y está diseñada para ser desplegada en AWS.

### Arquitectura del Sistema

<img src=images/diagrama.png />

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
@Bean
public ServletContextInitializer servletContextInitializer() {
    return servletContext -> {
        SessionCookieConfig sessionCookieConfig = servletContext.getSessionCookieConfig();
        sessionCookieConfig.setHttpOnly(true);
        sessionCookieConfig.setSecure(true);
        sessionCookieConfig.setName("JSESSIONID");
        sessionCookieConfig.setPath("/");
        sessionCookieConfig.setAttribute("SameSite", "None");
    };
}

// Encriptación de contraseñas
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(10);
}

// CORS 
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080"));
    //configuration.setAllowedOrigins(Arrays.asList("https://taller6arepcamilatorres.duckdns.org"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}

// Autenticación 
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            .authorizeHttpRequests(requests -> requests
                    .requestMatchers("/api/register", "/api/auth/login").permitAll()
                    .requestMatchers("/api/**").authenticated()
                    .anyRequest().permitAll()
                    //...Ver archivo WebSecurityConfig
            );
}
```
#### Variables de Entorno Requeridas
```bash
SPRING_DATASOURCE_URL="jdbc:mysql://<ip>/properties?useSSL=false&serverTimezone=UTC"
MYSQL_USER="your-username"
MYSQL_PASSWORD="your-password"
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
git clone https://github.com/CamilaTorres08/Taller6_AREP.git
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

1. Construir la imagen
```bash
mvn clean package
docker build -t taller6-app .
```

3. Subir la imagen al repositorio de Docker Hub

```bash
docker tag taller6-app <Nombre_del_repositorio>
docker push <Nombre_del_repositorio>
```

## Despliegue en AWS
Para configurar SSL, se debe crear dos dominios, uno para el servidor de Apache (frontend) y otro para 
el backend (Springboot). 
Para obtener el dominio, se usa [Duck DNS](https://www.duckdns.org/) y se especifica la IP pública de la EC2
respectivamente. 

### Configuración del Servidor Apache (Frontend)

1. **Configurar Security Groups**

```
- Type: HTTP, Protocol: TCP, Port: 80, Source: 0.0.0.0/0
- Type: HTTPS, Protocol: TCP, Port: 443, Source: 0.0.0.0/0
```

2. **Instalar Apache**

```bash
sudo yum update -y
sudo yum install -y httpd
sudo systemctl start httpd
sudo systemctl enable httpd
```

3. **Configurar SSL con Let's Encrypt**
```bash
sudo yum install -y certbot python3-certbot-apache
sudo certbot --apache -d <dominio.duckdns.org> --email <email@example.com> --agree-tos
```

4. **Configurar y verificar el VirtualHost**

```bash
sudo nano /etc/httpd/conf.d/myapp.conf

<IfModule mod_ssl.c>
<VirtualHost *:443>
    ServerName <dominio>.duckdns.org
    DocumentRoot /var/www/html/myapp
    
    <Directory /var/www/html/myapp>
        Options -Indexes +FollowSymLinks
        AllowOverride All
        Require all granted
        
        RewriteEngine On
        RewriteBase /
        RewriteRule ^index\.html$ - [L]
        RewriteCond %{REQUEST_FILENAME} !-f
        RewriteCond %{REQUEST_FILENAME} !-d
        RewriteRule . /index.html [L]
    </Directory>
    
    ErrorLog /var/log/httpd/myapp-error.log
    CustomLog /var/log/httpd/myapp-access.log combined
    
    # SSL Configuration
    SSLCertificateFile /etc/letsencrypt/live/<dominio>.duckdns.org/fullchain.pem
    SSLCertificateKeyFile /etc/letsencrypt/live/<dominio>.duckdns.org/privkey.pem
    Include /etc/letsencrypt/options-ssl-apache.conf
</VirtualHost>
</IfModule>
```
5. **Configurar archivos estáticos**

Se debe guardar los archivos estáticos en /var/www/html

```bash
sudo mkdir -p /var/www/html/myapp

# Crear index.html, login.html, archivos javascript, etc
nano /var/www/html/myapp/index.html
```

**Nota**: Los fetch (o llamados al backend) deben usar la url del dominio del backend <dominio_back>.duckdns.org

6. **Acceder en el navegador** 

`https://<dominio_front>.duckdns.org`

### Configuración del Servidor Spring (Backend)

#### Subir la aplicación con docker

(Mismos pasos realizados en [Taller 5](https://github.com/CamilaTorres08/Taller5_AREP.git))

```
docker run -d --name taller6 --restart unless-stopped -p 8080:8080 -e SPRING_DATASOURCE_URL="jdbc:mysql://<IP_EC2_DB>/taller5?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" -e SPRING_DATASOURCE_USERNAME=<USUARIO> -e SPRING_DATASOURCE_PASSWORD=<CONTRASEÑA> <REPOSITORIO_IMAGEN>
```

#### Configurar el certificado

1. **Instalar Nginx**

```bash
sudo yum install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```
2. **Configurar HTTP en Nginx**

```bash
sudo nano /etc/nginx/conf.d/springboot.conf

upstream springboot {
    server localhost:8080;
}

server {
    listen 80;
    server_name miapp-backend.duckdns.org;
    
    location / {
        proxy_pass http://springboot;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

sudo nginx -t
sudo systemctl reload nginx
```

3. **Abrir puertos en Security Groups** 

```
- HTTP (80) - 0.0.0.0/0
- HTTPS (443) - 0.0.0.0/0
```

4. **Configurar SSL para Spring Boot**
```bash
sudo dnf install -y certbot python3-certbot-nginx
# Generar certificado para el backend
sudo certbot certonly --standalone -d <dominio_back>.duckdns.org
```

5. **Probar**
```
https://<miapp-backend>.duckdns.org
```

[Video depliegue](https://pruebacorreoescuelaingeduco-my.sharepoint.com/:v:/g/personal/andrea_torres-g_mail_escuelaing_edu_co/Eav5QavgFFhChRvG4zv_wDkBfL8Oqnt30wMP2lglwHM-zg?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=PXLqwv)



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

### Pruebas manuales



https://github.com/user-attachments/assets/38f08dad-1253-453c-b2a3-f46da99426aa



### Pruebas automáticas

Se incluye pruebas con JUnit y Mockito para validar el funcionamiento del framework. 
Las pruebas de unidad y de contexto están en `src/test/java/...`.

#### Ejecutar todas las pruebas

```bash
mvn test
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

## Autores

- Andrea Camila Torres González
