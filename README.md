# Distribucion

Aplicacion full-stack para administracion de articulos y pedidos de distribucion.

Stack principal:

- Backend: Spring Boot + Java 21 + SQL Server
- Frontend: Angular
- Base de datos: SQL Server

Esta guia esta pensada para instalar, configurar y ejecutar el proyecto en otra computadora con Windows desde cero.

## 1. Requisitos previos

Instala este software antes de ejecutar el proyecto:

1. Git for Windows
2. Java JDK 21
   Recomendado: Eclipse Temurin 21
3. Node.js 20 LTS
4. SQL Server 2019 o 2022 Developer Edition
5. SQL Server Management Studio (SSMS)


## 2. Verificar instalacion de herramientas

Abre PowerShell y ejecuta:

```powershell
java -version
node -v
npm -v
```


## 3. Obtener el proyecto

Si ya tienes el proyecto como archivo comprimido, extráelo y abre la carpeta raiz del proyecto, por ejemplo:

```text
C:\Proyectos\distribucion
```

## 4. Crear y preparar la base de datos

Abre SQL Server Management Studio y realiza lo siguiente:

1. Crea la base de datos `DistribucionDB`.
2. Crea un usuario SQL con permisos de lectura y escritura sobre esa base.
3. Asegura que la instancia permita autenticacion SQL Server, no solo autenticacion integrada.

Ejemplo de datos que debes conocer para conectar la aplicacion:

- Host o servidor SQL Server
- Nombre de base de datos: `DistribucionDB`
- Usuario SQL
- Contraseña SQL

## 5. Configurar variables de entorno en Windows

El backend usa variables de entorno. Deben existir antes de iniciar la aplicacion.

Variables requeridas:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `AES_SECRET`

Reglas importantes:

- `JWT_SECRET`: minimo 32 caracteres.
- `AES_SECRET`: exactamente 32 caracteres.

Ejemplo de `DB_URL`:

```text
jdbc:sqlserver://NOMBRE_HOST;databaseName=DistribucionDB;encrypt=true;trustServerCertificate=true
```

### configurarlas solo en la terminal actual

Usa esta opcion si solo quieres probar la aplicacion en esa sesion de PowerShell.

```powershell
$env:DB_URL="jdbc:sqlserver://TU_HOST;databaseName=DistribucionDB;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="app_user"
$env:DB_PASSWORD="TuPasswordSeguro"
$env:JWT_SECRET="TuClaveJWTMuySeguraDeAlMenos32Caracteres"
$env:AES_SECRET="0123456789ABCDEF0123456789ABCDEF"
```

Valida que `AES_SECRET` tenga exactamente 32 bytes:

```powershell
[Text.Encoding]::UTF8.GetByteCount($env:AES_SECRET)
```

El resultado debe ser:

```text
32
```


## 6. Instalar y ejecutar el backend

Desde la raiz del proyecto:

```powershell
cd backend
.\mvnw spring-boot:run
```

El backend debe iniciar en:

```text
http://localhost:8081
```

Notas importantes del backend:

- Al iniciar, se ejecuta `schema.sql`.
- El procedimiento almacenado `sp_CrearPedido` se crea automaticamente al arrancar.
- Si la base de datos esta vacia, se crea un usuario inicial y un articulo de ejemplo.

Si prefieres compilar primero:

```powershell
cd backend
.\mvnw clean compile
```

## 7. Instalar y ejecutar el frontend

Abre otra terminal distinta y desde la raiz del proyecto ejecuta:

```powershell
cd frontend
npm install
npm start
```

O si prefieres:

```powershell
cd frontend
ng serve
```

El frontend debe iniciar en:

```text
http://localhost:4200
```

## 8. Credenciales iniciales

Si la base de datos no tiene usuarios, al arrancar el backend se crea este acceso inicial:

- Usuario: `admin`
- Contraseña: `Admin123!`

## 9. Flujo recomendado de arranque en otra computadora

Cada vez que vayas a levantar el proyecto desde cero:

1. Verifica que SQL Server este iniciado.
2. Verifica que existan las variables de entorno requeridas.
3. Inicia el backend en una terminal.
4. Inicia el frontend en otra terminal.
5. Entra a `http://localhost:4200`.
6. Inicia sesion con `admin / Admin123!` si es la primera ejecucion sobre una base vacia.


## Endpoints principales del backend

Articulos:

- `GET /api/articulos`
- `GET /api/articulos/{id}`
- `POST /api/articulos`
- `PUT /api/articulos/{id}`
- `DELETE /api/articulos/{id}`

Pedidos:

- `POST /api/articulos/{id}/pedidos`
- `PUT /api/pedidos/{id}`
- `DELETE /api/pedidos/{id}`
- `PUT /api/pedidos/{pedidoId}/reasignar/{nuevoArticuloId}`

Autenticacion:

- `POST /api/auth/login`
- `POST /api/auth/register`

