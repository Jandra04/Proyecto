# Casos de prueba

## Caso 1: registro del administrador y validaciones

**Objetivo:** comprobar el primer arranque, las validaciones de registro y el
bono de bienvenida.

**Preparación:** cree la base con sql/script.sql y déjela sin administrador ni
usuarios.

**Pasos:**

1. Ejecute cr.ac.ucenfotec.ui.Main.
2. Compruebe que la aplicación exige registrar el administrador antes de
   cualquier otra acción.
3. Registre el administrador con correo admin@test.com, usuario admin y
   contraseña Admin1!x.
4. Intente registrar usuarios con edad menor, contraseña abc y confirmación
   distinta. La aplicación rechaza los tres intentos.
5. Registre un usuario válido:
   - correo: ana@test.com
   - usuario: ana
   - contraseña: Abcdef1!
   - nombre: Ana Perez
   - nacimiento: 2000-01-01
   - nacionalidad: Costa Rica
   - cédula: 123456789
   - avatar: vacío
6. Inicie sesión con ana y Abcdef1!.

**Resultado:**

- La aplicación guarda al administrador una sola vez.
- Cada registro inválido muestra su error.
- El usuario válido entra a la aplicación.
- El saldo inicial es $4.99.
- El avatar es assets/imagenes/default_avatar.png.
- La aplicación muestra las listas del usuario, vacías al inicio.

## Caso 2: compra, reproducción, lista y persistencia

**Objetivo:** comprobar el flujo de compra, audio, calificación, listas, Top 3 y
persistencia.

**Preparación:** registre el administrador e inicie sesión con esa cuenta.

**Pasos:**

1. Agregue dos canciones:
   - "Song One", precio 3.00, audio assets/audio/catalog_01.wav, género Rock,
     artista "The Band" (banda), compositor "Comp One", álbum "Album One".
   - "Song Two", precio 2.50, audio assets/audio/catalog_02.wav, género Pop,
     artista "Solo" (solista), compositor "Comp Two", sin álbum.
2. Cierre la sesión del administrador.
3. Inicie sesión como ana.
4. Reproduzca "Song One" sin comprarla. La aplicación ofrece 30 segundos.
5. Compre "Song One". El saldo baja de $4.99 a $1.99.
6. Reproduzca "Song One" otra vez. La aplicación reproduce la canción completa.
7. Califique "Song One" con 4.5.
8. Cree la lista "Favoritas" y agregue "Song One".
9. Compruebe que la lista muestra una calificación promedio de 4.5.
10. Abra el Top 3. "Song One" aparece en las tres listas.
11. Agregue "Song One" y "Favoritas" a la cola, revísela y vacíela.
12. Cierre la aplicación y ábrala de nuevo.
13. Inicie sesión como ana.

**Resultado:**

- La vista previa dura 30 segundos y la reproducción completa usa el WAV.
- La compra descuenta el saldo y aparece en el historial.
- La aplicación guarda la calificación y una segunda calificación actualiza el
  promedio sin duplicar el voto.
- La lista conserva su canción y su promedio.
- La aplicación calcula el Top 3 cuando el usuario lo consulta.
- La cola acepta canciones y listas.
- Después de reiniciar, el usuario conserva saldo, colección, calificación y
  lista.
- El administrador puede ver y reproducir la lista de ana.
