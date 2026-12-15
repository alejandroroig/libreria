# Arranque y pruebas de Librería desde IntelliJ

Este paquete presupone que ya has incorporado el código de AD 3.1 y PSP 3.1. No modifica tu aplicación. Las peticiones utilizan las rutas /libros/{id}/notas y /actividad, los DTO de la guía y autenticación JWT con accessToken. Si has renombrado rutas o campos, adáptalos antes.

## 1. Preparar los archivos de pruebas

Extrae el ZIP en una carpeta `http` de tu proyecto. Deben quedar juntos:

- pruebas.http
- comprobar-rabbitmq.http
- http-client.env.json
- http-client.private.env.json.example

Copia `http-client.private.env.json.example` como `http-client.private.env.json`. Sustituye el valor de adminPassword por la contraseña REAL del administrador ya existente en PostgreSQL. Conserva el entorno `local` en ambos archivos. No uses la contraseña de application-test.yml: ese perfil pertenece a los tests de integración.

Añade a tu .gitignore, si no está cubierto:

```gitignore
http/http-client.private.env.json
http/.idea/
.idea/httpRequests/
```

No publiques los historiales HTTP que contienen tokens. Los archivos públicos del paquete no incluyen contraseñas reales.

## 2. Arrancar Docker y los servicios

Abre Docker Desktop y espera a que el motor esté disponible. Desde la raíz de Librería:

```bash
docker version
docker compose -f .devcontainer/docker-compose.yml config --services
```

La lista debe incluir `postgres`, `mongodb` y `rabbitmq`. Si solo aparece PostgreSQL, todavía falta añadir los servicios de la guía anterior al mismo Compose. Esta prueba no necesita Redis.

Arranca solo los servicios de infraestructura:

```bash
docker compose -f .devcontainer/docker-compose.yml up -d postgres mongodb rabbitmq
docker compose -f .devcontainer/docker-compose.yml ps
```

Comprueba que están preparados, no solo que se han creado:

```bash
docker compose -f .devcontainer/docker-compose.yml exec -T postgres pg_isready -U libreria_user -d libreria_db
docker compose -f .devcontainer/docker-compose.yml exec -T mongodb mongosh --quiet --eval 'db.adminCommand({ping: 1})'
docker compose -f .devcontainer/docker-compose.yml exec -T rabbitmq rabbitmq-diagnostics -q ping
```

Si alguno todavía está arrancando, espera y repite. Para diagnosticar:

```bash
docker compose -f .devcontainer/docker-compose.yml logs --tail=80 postgres mongodb rabbitmq
```

En la configuración que hemos manejado, los puertos publicados son:

| Servicio | Desde Windows | Desde app en el Dev Container |
|---|---|---|
| PostgreSQL | localhost:5444 | postgres:5432 |
| MongoDB | localhost:27017 | mongodb:27017 |
| RabbitMQ AMQP | localhost:5672 | rabbitmq:5672 |
| RabbitMQ administración | http://localhost:15672 | Puerto publicado al host |

Comprueba tus puertos reales en Compose. El 15672 no es el puerto AMQP. Las credenciales de RabbitMQ deben coincidir entre Compose y Spring; las variables RABBITMQ_DEFAULT_USER/PASS inicializan un broker nuevo y no cambian automáticamente las cuentas de un volumen existente.

No ejecutes `down -v`: eliminaría los datos de los volúmenes. No hace falta vaciar ninguna base de datos para estas pruebas.

## 3. Elegir dónde se ejecuta Java

El HTTP Client puede estar en IntelliJ en Windows en ambos casos. Lo que cambia es dónde se ejecuta la JVM y, por tanto, qué hosts utiliza Spring.

### Opción A: Java en Windows, contenedores en Docker Desktop

En la copia de Librería examinada, application-dev.yml activa `dev` e importa opcionalmente application-dev-local.yml. Para ese diseño, activa **dev**, y utiliza el archivo local para sobrescribir los hosts.

En `src/main/resources/application-dev-local.yml`, integra estas propiedades con tus valores existentes. No dupliques claves spring o libreria dentro del mismo YAML:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5444/libreria_db
    username: libreria_user
    password: password123
  mongodb:
    uri: mongodb://localhost:27017/libreria_db
  rabbitmq:
    host: localhost
    port: 5672
    username: libreria
    password: libreria_demo

libreria:
  admin:
    password: "TU_PASSWORD_DE_ADMIN"
  jwt:
    secret: "TU_SECRETO_JWT_EXISTENTE_DE_AL_MENOS_32_BYTES"
```

Conserva tu secreto JWT real. Los textos TU_... son marcadores que debes sustituir. Estas credenciales RabbitMQ corresponden al ejemplo de la guía; usa las de tu broker si son distintas. No confirmes este archivo de configuración privada en Git.

En IntelliJ:

1. Selecciona JDK 21 y recarga Maven tras añadir las dependencias.
2. Abre Run → Edit Configurations y selecciona la clase principal de Librería.
3. En una configuración Spring Boot, establece Active profiles: `dev`.
4. Si utilizas una configuración Application, añade `--spring.profiles.active=dev` en Program arguments.
5. Arranca y espera a ver `Started LibreriaApplication` y el puerto 8080, sin errores de conexión.

Equivalente desde PowerShell, en la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Si en TU proyecto ya separaste los perfiles de otra forma, conserva ese diseño y usa el perfil que combine el desarrollo con los hosts localhost. No actives solo dev-local si depende de las propiedades definidas en dev. Lo esencial son las direcciones efectivas de la tabla anterior.

### Opción B: Java dentro del Dev Container

Reabre o reconstruye el Dev Container si has cambiado Compose. En el perfil activo `dev`, utiliza:

```yaml
spring:
  mongodb:
    uri: mongodb://mongodb:27017/libreria_db
  rabbitmq:
    host: rabbitmq
    port: 5672
    username: libreria
    password: libreria_demo
```

El datasource apunta a postgres:5432. Si application-dev-local.yml se importa también dentro del contenedor, comprueba que no esté sobrescribiendo esas direcciones con localhost. Mantén en él las credenciales privadas que necesites, pero usa los hosts adecuados para este modo de ejecución.

En una terminal DENTRO del Dev Container, desde /workspace:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No arranques a la vez otra instancia en Windows. El puerto 8080 debe estar reenviado al host, como en la configuración del Dev Container. Desde IntelliJ, baseUrl sigue siendo http://localhost:8080.

## 4. Comprobaciones previas de código y datos

- El código debe compilar; utiliza Spring Boot 4 y los imports tools.jackson de la guía.
- El repositorio de notas sigue siendo MongoRepository<NotaLectura, String>.
- @MongoId(FieldType.OBJECT_ID) sustituye a @Id sobre el campo de la nota. No necesita @GeneratedValue ni cambios en el DTO.
- Hibernate debe poder crear la tabla actividad: el perfil dev que examinamos utiliza ddl-auto: update.
- Mantén spring.sql.init.mode: never si no quieres que data.sql reinicie el catálogo. Las pruebas crean su propia editorial y libro.
- Debe existir un usuario administrador. Si UsuariosSeed solo lo crea cuando no existe, cambiar libreria.admin.password no cambia la contraseña del usuario ya guardado. Usa su contraseña real en el archivo privado HTTP.
- Mantén explícitamente las reglas de seguridad para POST de editoriales (ADMIN), POST de libros (ADMIN), PUT y DELETE de libros (ADMIN), POST de notas (autenticado), GET de notas y resumen (públicos), y GET de actividad (ADMIN).
- Las reglas específicas se colocan antes de cualquier regla más general que pudiera capturarlas y antes de anyRequest().denyAll().

## 5. Ejecutar pruebas.http

1. Abre `http/pruebas.http` en IntelliJ.
2. Selecciona **local** en el selector de entorno del HTTP Client.
3. Asegúrate de haber copiado y rellenado http-client.private.env.json.
4. Pulsa **Run All Requests in File**. IntelliJ ejecuta las peticiones secuencialmente.
5. Mira la pestaña **Tests** y los errores de los handlers. Si una petición falla, detén la ejecución y revisa ese paso; no interpretes los fallos posteriores como problemas independientes.

El archivo obtiene y guarda automáticamente:

| Variable | Contenido |
|---|---|
| demoAdminToken | JWT del administrador |
| demoUserToken | JWT del nuevo usuario |
| demoUsuario / demoPassword | Credenciales del usuario generado para esta ejecución |
| demoEditorialId | Editorial creada por la prueba |
| demoLibroId | Libro temporal |
| demoNotaId | Primera nota creada |

No necesitas copiar ids ni tokens. La primera petición renueva los datos de ejecución y elimina las variables dependientes anteriores. Si repites desde el inicio, crea otro conjunto de datos. Para continuar una prueba interrumpida, ejecuta las peticiones en orden desde el punto que conozcas; no ejecutes de nuevo la inicial esperando conservar los ids anteriores.

Se comprueban lecturas públicas, permisos 401/403, creación y consulta, JSONB, validaciones de notas, autor obtenido del token, formato del id, resumen, actualización y borrado. Las respuestas 400, 401, 403 y 404 son casos esperados: un estado rojo en la vista HTTP no sustituye al resultado de la aserción en Tests.

El usuario genera un nombre distinto en cada ejecución. El flujo no envía cookies ni establece Authorization global: cada petición lleva su Bearer solo si lo necesita. Si utilizas scripts ajenos que fijan una cabecera Authorization global, elimínala antes de comprobar accesos anónimos.

## 6. Verificar RabbitMQ después

Tras terminar el archivo principal, abre **comprobar-rabbitmq.http**, selecciona el mismo entorno local y ejecuta su única petición. Debe encontrar las actividades CREADO, ACTUALIZADO y ELIMINADO para demoLibroId.

Esta comprobación está separada a propósito: el HTTP 201/200/204 no espera a que el consumidor termine. Si falta una actividad, espera unos segundos y repite SOLO este segundo archivo. Si sigue faltando, revisa los logs; no es correcto darla por válida simplemente porque RabbitMQ esté arrancado.

También abre http://localhost:15672. Busca catalogo.exchange, el binding libro.* y actividad.libro.queue. La cola puede tener cero mensajes porque ya se hayan consumido; la comprobación funcional es que se hayan guardado las actividades correctas.

## 7. Comprobar el tipo real y las notas huérfanas en MongoDB

HTTP comprueba que el id es String de 24 hexadecimales. Eso, por sí solo, NO demuestra que Mongo almacene BSON ObjectId. Tras el paso 22, o al terminar todas las peticiones, mira el id de la nota en la salida del handler y abre:

```bash
docker compose -f .devcontainer/docker-compose.yml exec mongodb mongosh libreria_db
```

Sustituye el id del ejemplo por demoNotaId:

```javascript
const notaId = "PEGA_EL_ID_DE_24_HEXADECIMALES"
db.nota_lectura.findOne({ _id: ObjectId(notaId) })
db.nota_lectura.aggregate([
  { $match: { _id: ObjectId(notaId) } },
  { $project: { _id: 1, tipoId: { $type: "$_id" }, libroId: 1 } }
])
```

Debe devolver la nota y tipoId: "objectId". Para comprobar las notas huérfanas, utiliza el demoLibroId mostrado por la prueba:

```javascript
db.nota_lectura.find({ libroId: 123 })
```

Sustituye 123 por el id real. Deben seguir las dos notas aunque el libro ya esté borrado. Esto es lo esperado en AD 3.1: el borrado en cascada se construye en la siguiente sesión. El GET de notas devuelve 404 porque el servicio comprueba primero el libro en PostgreSQL, no porque haya desaparecido el documento Mongo.

## 8. Resultado y limpieza

Cada ejecución crea un usuario, una editorial, un libro y dos notas. El archivo elimina el libro al final. Permanecen el usuario, la editorial, las dos notas y el historial de actividad. Una ejecución interrumpida también puede dejar el libro. No se toca el catálogo anterior ni se borran colecciones.

Para repetir no necesitas limpiar ni reiniciar: ejecuta el principal desde el inicio y después el de RabbitMQ. Los nombres nuevos evitan colisiones. Si caducan los tokens o reinicias IntelliJ, vuelve a ejecutar el principal. No reinicies la aplicación a mitad del recorrido.

Al terminar, detén la JVM desde IntelliJ y, si quieres detener los servicios conservando sus volúmenes:

```bash
docker compose -f .devcontainer/docker-compose.yml stop postgres mongodb rabbitmq
```

## 9. Diagnóstico rápido

| Síntoma | Revisar |
|---|---|
| Conexión rechazada a localhost:8080 | JVM arrancada, puerto y reenvío del Dev Container |
| No resuelve postgres/mongodb/rabbitmq desde Windows | Perfil de ejecución y hosts localhost |
| Puerto PostgreSQL incorrecto | Desde Windows es 5444 en el Compose examinado |
| Login de administrador con 401 | Contraseña existente en PostgreSQL y archivo privado HTTP |
| Editorial pública o POST de editorial con 403 | Reglas de SecurityConfig y su orden |
| Notas con 404 en el primer listado | Ruta /notas y libro creado en paso 13 |
| Respuesta 500 al guardar nota | Conexión Mongo, imports y log de la aplicación |
| Fallo AMQP al crear/editar/borrar | RabbitMQ preparado, cuenta válida y puerto 5672 |
| Actividades ausentes | Exchange, binding, cola, consumer y errores de persistencia |
| Variables sin resolver | Entorno local y ejecución ordenada de peticiones previas |

Documentación del HTTP Client: https://www.jetbrains.com/help/idea/http-client-in-product-code-editor.html

Este paquete se ha revisado estáticamente. Su preparación no equivale a haber superado las pruebas contra tu aplicación. No verifica fallos de red, duplicados, reentregas ni atomicidad entre PostgreSQL y RabbitMQ.
