# DESPLEGAR_PATRIOTA

Proyecto para desplegar la aplicación web PATRIOTA, construida con Java 17, Spring Boot, Thymeleaf y MySQL.

## Desplegar en Railway

Railway detecta el proyecto Java mediante `pom.xml`; `railpack.json` indica el comando para iniciar la aplicación. La aplicación escucha el puerto que Railway asigne en `PORT` y usa `8081` como puerto local predeterminado.

1. Crea un proyecto en Railway y agrega un servicio MySQL.
2. Conecta el repositorio `Sara101-rig/DESPLEGAR_PATRIOTA` como servicio web y deja la raíz del servicio en `/`.
3. En las variables del servicio web, configura:

   - `DB_URL`: `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useUnicode=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true`
   - `DB_USERNAME`: `${{MySQL.MYSQLUSER}}`
   - `DB_PASSWORD`: `${{MySQL.MYSQLPASSWORD}}`
   - `SESSION_COOKIE_SECURE`: `true`

   Si el servicio de base de datos tiene otro nombre, reemplaza `MySQL` por ese nombre en las referencias. No guardes credenciales reales en Git; `.env.example` contiene solo nombres de ejemplo.

4. Antes del primer arranque, prepara en MySQL el esquema que usa la aplicación e importa sus datos iniciales si los necesita. Hibernate no crea ni modifica tablas al iniciar (`ddl-auto=none`) y Spring SQL init está desactivado. La carpeta `database/` contiene migraciones incrementales, no un volcado completo del esquema original; tendrás que exportar/importar la estructura de tu MySQL local o crear la base en Railway antes de arrancar. Varios scripts usan el nombre local `loren_nails`, así que revisa la selección de esquema antes de ejecutarlos en Railway.
   Si falla al guardar el descuento mayorista con `Data truncation` en `descuento_mayorista_por_prenda`, abre y ejecuta `database/fix_regla_venta_descuento.sql` con seleccionado el mismo esquema PATRIOTA indicado en `DB_URL`.
5. Opcionalmente, configura `PATRIOTA_SMTP_USER` y `PATRIOTA_SMTP_APP_PASSWORD` para habilitar el envío real de códigos de recuperación por correo.
6. En el servicio web, configura `/health` como ruta de verificación de salud de Railway. El endpoint responde `UP` cuando la base de datos contesta y `DOWN` con HTTP 503 si no está disponible.
7. Despliega el servicio web y revisa los registros de Railway. Si la base de datos no tiene el esquema requerido, la aplicación no podrá iniciar correctamente. La recuperación de contraseña no enviará códigos hasta que las credenciales SMTP estén configuradas.

## Ejecución local

Requiere Java 17 y MySQL. Configura `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en el entorno local, o usa los valores predeterminados definidos para desarrollo en `application.properties`.

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```
