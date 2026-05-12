# Instalacion local de smtp-service

## Que es

Worker Spring Boot que procesa la tabla `UNIDEV_EMAIL_QUEUE` y envia correos por Resend. No expone API HTTP publica; trabaja por polling contra la base de datos.

## Requisitos

- Java 21
- Maven
- Oracle Database accesible
- Cuenta de Resend

## Archivo `.env`

Puedes partir de `smtp-service/.env.example`. Un ejemplo completo:

```env
DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1
DB_USER=UNIDEV
DB_PASSWORD=tu_password

RESEND_API_KEY=tu_api_key
RESEND_FROM_EMAIL=no-reply@tu-dominio.com
RESEND_REPLY_TO=soporte@tu-dominio.com
RESEND_BASE_URL=https://api.resend.com

SMTP_POLL_MS=10000
SMTP_BATCH_SIZE=25
SMTP_MODULE_ID=1
SMTP_MAX_ERROR_LENGTH=2000
SMTP_MAX_RETRIES=5
SMTP_RECOVER_MINUTES=10
SMTP_RECOVER_INTERVAL_MS=300000
SMTP_RETRY_DELAY_MINUTES=1
```

## Notas importantes

- `RESEND_FROM_EMAIL` es obligatorio para envio real.
- La tabla `UNIDEV_EMAIL_QUEUE` debe existir previamente.
- Este proyecto asume el mismo Oracle que usa el backend principal.

## Instalacion

```bash
mvn clean install
```

Si Maven no resuelve `ojdbc11`, instala el driver manualmente en tu repositorio local:

```bash
mvn install:install-file \
  -Dfile=/ruta/ojdbc11-21.11.0.0.jar \
  -DgroupId=com.oracle.database.jdbc \
  -DartifactId=ojdbc11 \
  -Dversion=21.11.0.0 \
  -Dpackaging=jar \
  -DgeneratePom=true
```

## Ejecutar en local

```bash
mvn spring-boot:run
```

## Dependencias que espera

- Oracle con la tabla `UNIDEV_EMAIL_QUEUE`
- Credenciales validas de Resend

## Problemas comunes

- Si no envia correos, revisa `RESEND_API_KEY` y `RESEND_FROM_EMAIL`.
- Si arranca pero no procesa nada, revisa que existan registros `PENDIENTE` en `UNIDEV_EMAIL_QUEUE`.
