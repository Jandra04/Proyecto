# Servicio de streaming musical

Aplicación de escritorio en Java para comprar, organizar y reproducir canciones.
Usa una interfaz de consola y guarda los datos en MySQL.

Proyecto del curso **Programación Orientada a Objetos** de la Universidad
CENFOTEC.

## Funcionalidades

El administrador registra y elimina canciones del catálogo. El usuario crea su
cuenta, recibe un bono de $4.99 y compra canciones. El sistema valida edad,
contraseña, correo, cédula y nacionalidad.

El usuario busca canciones por nombre, género o artista. Escucha 30 segundos sin
comprar y reproduce la canción completa después de comprarla. También califica
canciones compradas, crea listas de reproducción y arma una cola con canciones y
listas.

La aplicación calcula la calificación promedio de cada lista y muestra el Top 3
por calificación, compras y presencia en listas. El administrador reproduce
canciones y listas de cualquier usuario. Ambos tipos de cuenta cambian su
contraseña.

MySQL conserva usuarios, catálogo, compras, recargas, calificaciones y listas.

## Arquitectura

El proyecto aplica MVC y DAO. Estas son las carpetas principales:

    src/cr/ac/ucenfotec/
    ├── bl/                  Entidades, reglas y excepciones
    ├── accesodatos/         DAO, JDBC y persistencia
    ├── controlador/         Controlador y formularios
    ├── infraestructura/     Reproductor de audio
    └── ui/                  Main y vista de consola

El flujo principal:

    Vista -> Controlador -> Aplicacion -> Persistencia -> DAO -> MySQL
                         -> ReproductorAudio

## Instalación

Necesita JDK 21, IntelliJ IDEA, MySQL 8 y el conector
lib/mysql-connector-j-9.5.0.jar.

1. Cree la base de datos:

       mysql -u root -p < sql/script.sql

2. Copie la configuración:

       cp config/config.properties.example config/config.properties

3. Edite config/config.properties con el usuario y la contraseña de MySQL.
   Use root con contraseña vacía si su servidor lo permite.

Consulte la [guía de instalación](docs/INSTALACION_BD.md) para el detalle.

## Ejecución

En IntelliJ:

1. Abra el proyecto con JDK 21.
2. Confirme que el módulo incluye lib/mysql-connector-j-9.5.0.jar.
3. Ejecute cr.ac.ucenfotec.ui.Main.

El primer arranque pide registrar el administrador. La aplicación bloquea las
demás acciones hasta completar ese registro.

Desde terminal:

    javac -cp "lib/*" -d out $(find src -name "*.java")
    java -cp "out:lib/*" cr.ac.ucenfotec.ui.Main

En Windows:

    dir /s /b src\*.java > sources.txt
    javac -cp "lib/*" -d out @sources.txt
    java -cp "out;lib/*" cr.ac.ucenfotec.ui.Main

## Audio e imágenes

El reproductor usa javax.sound.sampled.Clip y acepta archivos WAV PCM. Indique
la ruta del WAV al registrar una canción. El repositorio incluye
assets/audio/catalog_01.wav, catalog_02.wav y catalog_03.wav como demo.

Las canciones sin compra reproducen una vista previa aleatoria de 30 segundos.
Si el usuario no elige avatar o la canción no tiene carátula, la aplicación usa
assets/imagenes/default_avatar.png y assets/imagenes/default_cover.png.

## Documentación

- [Diagrama de clases UML](docs/UML.pdf)
- [Fuente del diagrama](docs/UML.puml)
- [Instalación de MySQL](docs/INSTALACION_BD.md)
- [Casos de prueba](docs/CASOS_PRUEBA.md)

La aplicación funciona sin conexión web. Solo necesita el servidor local de
MySQL. La aplicación guarda las contraseñas como texto por tratarse de un
proyecto académico.
