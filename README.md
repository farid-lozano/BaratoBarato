
# Sistema de Inventario Web - Minimarket "BARATO BARATO"

Proyecto Final del curso Desarrollo Web Integrado - Universidad Tecnológica del Perú (UTP).

## Descripción del proyecto

Sistema web desarrollado para digitalizar y automatizar la gestión de inventarios y las operaciones comerciales del minimarket BARATO BARATO.

Permite administrar productos, categorías, proveedores, movimientos de almacén, compras, ventas, caja, usuarios, auditoría y reportes mediante una interfaz moderna, profesional y adaptable.

## Tecnologías utilizadas

- Java 17.
- Apache Maven.
- Apache Tomcat 10.1.
- Jakarta Servlets.
- JSP y JSTL.
- Jakarta Faces (JSF).
- Facelets y BootsFaces.
- CDI y Managed Beans.
- HTML5, CSS3 y JavaScript.
- jQuery y Ajax.
- MySQL 8.
- JDBC.
- JPA e Hibernate.
- Gson para respuestas JSON.
- API RESTful.
- Apache POI.
- Logback.
- jBCrypt.
- JUnit 5.

## Arquitectura del sistema

El sistema utiliza una arquitectura por capas basada en MVC, complementada con los patrones DAO, DTO y Facade.

```text
Vista (JSP / JSF / Facelets)
            |
Controlador (Servlets / Managed Beans)
            |
          Facade
            |
    Servicios de negocio
            |
       DAO / JPA
            |
          MySQL
```

La fachada centraliza operaciones del módulo de productos. Los demás módulos conservan su estructura por capas.

## Estructura del proyecto

```text
BaratoBarato/
├── sql/
│   └── inventario_bb.sql
├── src/
│   ├── main/
│   │   ├── java/pe/edu/utp/inventario/
│   │   │   ├── academico/
│   │   │   ├── config/
│   │   │   ├── controlador/
│   │   │   ├── dao/
│   │   │   ├── fachada/
│   │   │   ├── filtro/
│   │   │   ├── modelo/
│   │   │   └── servicio/
│   │   ├── resources/
│   │   │   ├── META-INF/
│   │   │   │   └── persistence.xml
│   │   │   ├── db.properties
│   │   │   └── logback.xml
│   │   └── webapp/
│   │       ├── app/
│   │       ├── css/
│   │       ├── js/
│   │       ├── WEB-INF/
│   │       └── index.jsp
│   └── test/
│       └── java/
├── .gitignore
├── pom.xml
└── README.md
```

## Requisitos de instalación

- JDK 17.
- Apache Maven 3.9 o superior.
- MySQL Server 8.0.
- MySQL Workbench (opcional).
- Visual Studio Code.
- Extension Pack for Java.
- Navegador web actualizado.
- Conexión a Internet para descargar las dependencias iniciales.

## Instalación y configuración

### 1. Verificar Java y Maven

Ejecutar en la terminal:

```bash
java -version
mvn -version
```

### 2. Configurar la base de datos

Abrir MySQL Workbench y ejecutar el archivo:

```text
sql/inventario_bb.sql
```

Este script permite preparar la base de datos:

```text
inventario_bb
```

IMPORTANTE: ejecutar el script inicial únicamente en una instalación nueva. Si existe una base de datos con información, generar un respaldo antes de realizar cambios.

### 3. Configurar la conexión

Abrir el archivo:

```text
src/main/resources/db.properties
```

Configurar los siguientes parámetros:

```properties
db.url=jdbc:mysql://localhost:3306/inventario_bb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&characterEncoding=UTF-8
db.user=root
db.password=
```

Completar la contraseña local o utilizar variables de entorno.

En PowerShell:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = Read-Host "Contraseña de MySQL"
```

Verificar también la configuración de JPA en:

```text
src/main/resources/META-INF/persistence.xml
```

No publicar contraseñas reales en GitHub.

### 4. Ejecutar las pruebas unitarias

```bash
mvn test
```

### 5. Compilar y empaquetar el sistema

```bash
mvn clean package
```

El resultado esperado es:

```text
Tests run: 30
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Se generará el archivo:

```text
target/inventario.war
```

### 6. Iniciar el servidor

```bash
mvn cargo:run
```

Maven Cargo permite ejecutar el sistema utilizando Apache Tomcat 10.1.

### 7. Acceder al sistema

Abrir en el navegador:

http://localhost:8080/inventario/

Para detener el servidor, presionar Ctrl + C en la terminal.

## Roles de usuario

| Rol | Funcionalidades principales |
| --- | --- |
| ADMIN | Administración general, inventario, ventas, compras, usuarios, auditoría, caja y reportes. |
| ALMACEN | Gestión de productos, categorías, proveedores, compras, movimientos y reportes autorizados. |
| VENDEDOR | Consulta del catálogo, registro de ventas, boletas y caja. |

Utilizar las credenciales configuradas durante la instalación de la base de datos.

## Funcionalidades principales

- Inicio de sesión y control de acceso por roles.
- Panel de control con indicadores comerciales.
- Gestión de productos y categorías.
- Gestión de proveedores.
- Control de entradas y salidas de mercadería.
- Alertas de stock mínimo.
- Catálogo de productos desarrollado con JSF.
- Registro de compras.
- Registro de ventas.
- Generación de boletas internas.
- Gestión de caja.
- Consolidación de operaciones comerciales.
- Administración de usuarios.
- Registro de auditoría.
- Reportes imprimibles.
- Búsqueda dinámica mediante Ajax y jQuery.
- Validación de datos y reglas de negocio.
- Diseño moderno Glass Glossy.

## API RESTful

Ruta base:

```text
http://localhost:8080/inventario/app/api/productos
```

| Método | Endpoint | Descripción |
| --- | --- | --- |
| GET | /app/api/productos | Listar productos. |
| GET | /app/api/productos/{id} | Consultar un producto. |
| POST | /app/api/productos | Registrar un producto. |
| PUT | /app/api/productos/{id} | Actualizar un producto. |

La API requiere una sesión autenticada.

Las operaciones POST y PUT requieren permisos de ADMIN o ALMACEN y un token CSRF válido.

Las respuestas utilizan formato JSON.

### Resultados verificados

- GET: 200 OK.
- POST: 201 Created.
- PUT: 200 OK.

## Ajax y jQuery

El módulo de productos utiliza peticiones asíncronas para realizar búsquedas, registros y actualizaciones.

Esto permite mejorar la experiencia del usuario y reducir las recargas completas de la interfaz.

## Persistencia de datos

El sistema utiliza JDBC mediante el patrón DAO para las operaciones comerciales y JPA con Hibernate para las consultas del catálogo de productos.

La configuración de persistencia se encuentra en:

```text
src/main/resources/META-INF/persistence.xml
```

## Seguridad

- Contraseñas protegidas mediante BCrypt.
- Autenticación basada en sesiones.
- Autorización mediante roles.
- Consultas SQL parametrizadas.
- Protección CSRF en operaciones de modificación.
- Validación de datos en el servidor.
- Cookies HttpOnly.
- Cabeceras de seguridad HTTP.
- Control de acceso a vistas protegidas.
- Registro de operaciones mediante auditoría.
- Baja lógica de productos.
- Control transaccional de movimientos de stock.

## Pruebas unitarias

Las pruebas fueron desarrolladas utilizando JUnit 5.

| Clase de prueba | Pruebas aprobadas |
| --- | ---: |
| ProductoModeloTest | 5 |
| UsuarioModeloTest | 4 |
| MovimientoServiceTest | 7 |
| ProductoServiceTest | 11 |
| ProveedorServiceTest | 3 |
| Total | 30 |

Resultados de la compilación final:

- Pruebas ejecutadas: 30.
- Pruebas aprobadas: 30.
- Fallos: 0.
- Errores: 0.
- Pruebas omitidas: 0.
- Estado: BUILD SUCCESS.

Las pruebas unitarias no sustituyen las pruebas de integración y seguridad.

## Respaldo de la base de datos

Para generar un respaldo en Windows mediante PowerShell:

```powershell
$carpeta = Join-Path (Split-Path (Get-Location).Path -Parent) "Respaldos_BaratoBarato"

New-Item -ItemType Directory -Force -Path $carpeta

$archivo = Join-Path $carpeta "backup_inventario_bb.sql"

& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -u root -p --single-transaction --routines --triggers --events --result-file="$archivo" inventario_bb

Get-ChildItem $archivo
```

Verificar que mysqldump termine sin errores y que el archivo generado contenga información.

Conservar el respaldo fuera del repositorio público.

Se generó un respaldo de la base de datos el 7 de diciembre de 2026. La restauración del respaldo debe verificarse en una base de datos de prueba.

## Reportes

El sistema permite consultar y generar reportes relacionados con:

- Inventario general.
- Productos con stock bajo.
- Valorización de inventario.
- Entradas y salidas.
- Historial de movimientos.
- Operaciones comerciales.

Los reportes pueden imprimirse o guardarse en formato PDF utilizando las opciones del navegador.

## Consideraciones de uso

- Abrir caja antes de registrar ventas cuando corresponda.
- El stock de productos existentes se modifica mediante movimientos autorizados.
- Las boletas generadas son documentos internos.
- Los pagos no cuentan con integración bancaria.
- No ejecutar el script inicial sobre una base de datos existente.
- No publicar credenciales, respaldos con datos privados ni archivos compilados en GitHub.

## Estado del proyecto

- Sistema web implementado.
- Arquitectura MVC, DAO, DTO y Facade incorporada.
- API REST y Ajax verificados.
- Catálogo JSF operativo.
- 30 pruebas unitarias aprobadas.
- Compilación y empaquetado WAR exitosos.
- Respaldo MySQL generado.
- Publicación en GitHub pendiente.

## Institución

Universidad Tecnológica del Perú (UTP).

Curso: Desarrollo Web Integrado.

Proyecto Final: Sistema de Inventario Web para el Minimarket "BARATO BARATO".

2026
