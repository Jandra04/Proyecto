# Instalación de MySQL

## Requisitos

Necesita MySQL 8 o superior, JDK 21, IntelliJ IDEA y el conector
lib/mysql-connector-j-9.5.0.jar.

## 1. Cree la base de datos

Ejecute el script desde la raíz del proyecto:

    mysql -u root -p < sql/script.sql

El script crea musica_app con sus tablas, llaves foráneas, restricciones e
índices. Solo elimina las tablas de esta aplicación.

## 2. Cree el usuario de la aplicación

Puede usar root o crear un usuario propio:

    CREATE USER IF NOT EXISTS 'musica'@'localhost' IDENTIFIED BY 'musica';
    CREATE USER IF NOT EXISTS 'musica'@'127.0.0.1' IDENTIFIED BY 'musica';
    GRANT ALL PRIVILEGES ON musica_app.* TO 'musica'@'localhost';
    GRANT ALL PRIVILEGES ON musica_app.* TO 'musica'@'127.0.0.1';
    FLUSH PRIVILEGES;

## 3. Configure la conexión

Copie el archivo de ejemplo:

    cp config/config.properties.example config/config.properties

Edite config/config.properties con sus datos:

    db.url=jdbc:mysql://localhost:3306/musica_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    db.user=musica
    db.password=musica

Mantenga config/config.properties fuera del repositorio.

## 4. Configure IntelliJ

El módulo incluye la librería lib/mysql-connector-j-9.5.0.jar.

Si IntelliJ no la reconoce:

1. Abra File > Project Structure > Modules > Dependencies.
2. Pulse el botón + y elija JARs or Directories.
3. Seleccione lib/mysql-connector-j-9.5.0.jar.

## 5. Ejecute la aplicación

1. Ejecute cr.ac.ucenfotec.ui.Main.
2. Registre el administrador.
3. Registre un usuario y confirme el bono de $4.99.
4. Agregue una canción, cómprela, califíquela y cree una lista.
5. Cierre y abra la aplicación. Los datos deben seguir allí.

La tabla usuario guarda el saldo. Las compras, recargas y calificaciones viven
en sus propias tablas. La aplicación reconstruye la colección desde las compras
y las canciones de cada lista desde la tabla lista_cancion.
