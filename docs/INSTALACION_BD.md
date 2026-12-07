# Instalación de la base de datos

## Requisitos

- MySQL 8 o MariaDB 10.6 o superior.
- JDK 21.
- IntelliJ IDEA.
- Conector `lib/mysql-connector-j-9.5.0.jar`.

## 1. Crear la base de datos

Desde la raíz del proyecto:

```bash
mysql -u root -p < sql/script.sql
```

El script crea la base `musica_app`, las tablas, llaves foráneas,
restricciones e índices. Solo elimina las tablas de esta aplicación.

## 2. Crear el usuario de la aplicación (opcional)

Si no se quiere usar `root`:

```sql
CREATE USER IF NOT EXISTS 'musica'@'localhost' IDENTIFIED BY 'musica';
CREATE USER IF NOT EXISTS 'musica'@'127.0.0.1' IDENTIFIED BY 'musica';
GRANT ALL PRIVILEGES ON musica_app.* TO 'musica'@'localhost';
GRANT ALL PRIVILEGES ON musica_app.* TO 'musica'@'127.0.0.1';
FLUSH PRIVILEGES;
```

## 3. Configurar la conexión

Copiar:

```bash
cp config/config.properties.example config/config.properties
```

Editar `config/config.properties` con los datos locales. Ejemplo:

```properties
db.url=jdbc:mysql://localhost:3306/musica_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=musica
db.password=musica
```

`config/config.properties` es local y no debe subirse al repositorio.

## 4. Verificar IntelliJ

El módulo ya tiene agregada la librería:

```text
lib/mysql-connector-j-9.5.0.jar
```

Si IntelliJ no la reconoce:

1. `File > Project Structure > Modules > Dependencies`.
2. `+ > JARs or Directories`.
3. Seleccionar `lib/mysql-connector-j-9.5.0.jar`.

## 5. Estructura de persistencia

| Paquete | Responsabilidad |
|---|---|
| `accesodatos.ConexionBD` | Conexión JDBC y lectura de configuración |
| `accesodatos.dao` | Interfaces DAO |
| `accesodatos.mysql` | Implementaciones JDBC |
| `accesodatos.dto` | Registros auxiliares para compras y calificaciones |
| `accesodatos.Persistencia` | Carga y guardado de la aplicación completa |

La tabla `usuario` guarda el saldo actual. Las compras, recargas y
calificaciones se guardan en sus propias tablas. La colección del usuario
se reconstruye a partir de las compras, y las canciones de cada lista se
reconstruyen desde `lista_cancion`.

## 6. Prueba rápida

1. Ejecutar `sql/script.sql`.
2. Configurar `config/config.properties`.
3. Crear un administrador desde la aplicación.
4. Registrar un usuario y verificar el bono de $4.99.
5. Agregar una canción, comprarla, calificarla y crear una lista.
6. Cerrar y volver a abrir la aplicación: los datos deben conservarse.
