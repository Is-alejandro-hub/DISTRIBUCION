# Guia completa de instalacion y ejecucion (Windows 10)

Esta guia permite levantar el proyecto full-stack de Distribucion desde cero.

## 1) Requisitos de software

Instala en este orden:

1. Git for Windows
2. Java JDK 21 (Temurin 21 recomendado)
3. Maven 3.9+ (si no usas `mvnw`)
4. Node.js 20 LTS (incluye npm)
5. SQL Server 2019/2022 Developer Edition
6. SQL Server Management Studio (SSMS)

## 2) Verificacion rapida de herramientas

Abre PowerShell y valida:

```powershell
java -version
node -v
npm -v
```

Si usas Maven global:

```powershell
mvn -v
```

## 3) Base de datos SQL Server

1. Crea la base de datos `DistribucionDB`.
2. Crea un usuario SQL con permisos sobre esa base.
3. Asegura que SQL Server permita autenticacion SQL.

## 4) Variables de entorno requeridas (obligatorias)

Configura estas variables en Windows (Sistema -> Variables de entorno):

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `AES_SECRET`

Reglas de seguridad:

- `JWT_SECRET`: minimo 32 caracteres.
- `AES_SECRET`: exactamente 32 caracteres para AES-256.

Ejemplo de `DB_URL`:

```text
jdbc:sqlserver://NOMBRE_HOST;databaseName=DistribucionDB;encrypt=true;trustServerCertificate=true
```

Para la sesion actual de PowerShell (temporal):

```powershell
$env:DB_URL="jdbc:sqlserver://TU_HOST;databaseName=DistribucionDB;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="app_user"
$env:DB_PASSWORD="TuPasswordSeguro"
$env:JWT_SECRET="TuClaveJWTMuySeguraDeAlMenos32Caracteres"
$env:AES_SECRET="ClaveAES256DeExactamente32Bytes!!"
```

## 5) Levantar backend

```powershell
cd backend
./mvnw spring-boot:run
```

Notas:

- El backend corre en `http://localhost:8081`.
- El procedimiento almacenado `sp_CrearPedido` se crea desde `schema.sql` al iniciar.

## 6) Levantar frontend

```powershell
cd frontend
npm install
npm start
```

La app Angular abre en `http://localhost:4200`.

## 7) Credenciales iniciales

Si la base esta vacia, el inicializador crea:

- Usuario: `admin`
- Contrasena: `Admin123!`

## 8) Endpoints principales

Articulos:

- `GET /api/articulos`
- `GET /api/articulos/{id}`
- `POST /api/articulos`
- `PUT /api/articulos/{id}`
- `DELETE /api/articulos/{id}`

Pedidos:

- `POST /api/articulos/{id}/pedidos` (soporta `Idempotency-Key`)
- `PUT /api/pedidos/{id}`
- `DELETE /api/pedidos/{id}`
- `PUT /api/pedidos/{pedidoId}/reasignar/{nuevoArticuloId}`

## 9) Pruebas funcionales minimas

1. Login con `admin`.
2. Crear articulo.
3. Editar articulo.
4. Ver detalle de articulo.
5. Crear pedido en detalle.
6. Editar pedido (incluye cambio de articulo destino).
7. Eliminar pedido.
8. Eliminar articulo y verificar cascada en pedidos.

## 10) Solucion de problemas comunes

1. Error de puerto ocupado backend:

```powershell
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

2. Error de variable de entorno faltante:

- Verifica `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `AES_SECRET`.

3. Error de CORS:

- Frontend debe correr en `http://localhost:4200`.

4. Error de autenticacion:

- Asegura token vigente y reinicia sesion.
