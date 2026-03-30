# smtp-service

Servicio SMTP que procesa la cola `UNIDEV_EMAIL_QUEUE` y envia correos con el contenido ya almacenado en `MENSAJE`.

## Requisitos
- Java 21
- Maven instalado
- Driver Oracle `ojdbc11` instalado en tu repositorio local

Para registrar el driver en `~/.m2`:

```bash
mvn install:install-file \
  -Dfile=/ruta/ojdbc11-21.11.0.0.jar \
  -DgroupId=com.oracle.database.jdbc \
  -DartifactId=ojdbc11 \
  -Dversion=21.11.0.0 \
  -Dpackaging=jar \
  -DgeneratePom=true
```

## Configuracion
Copia `.env.example` a `.env` y completa credenciales:

- Base de datos UniDev: `DB_URL`, `DB_USER`, `DB_PASSWORD`
- SMTP: `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_FROM`
- Scheduler: `SMTP_POLL_MS`, `SMTP_BATCH_SIZE`, `SMTP_MODULE_ID`
- Recovery: `SMTP_MAX_RETRIES`, `SMTP_RECOVER_MINUTES`, `SMTP_RECOVER_INTERVAL_MS`, `SMTP_RETRY_DELAY_MINUTES`

La tabla esperada por el servicio es `UNIDEV_EMAIL_QUEUE`, pero este servicio no la crea ni administra. Esa estructura la define y mantiene el backend de UniDev.

## Procesamiento
- Seleccion FIFO por `FECHA_PROGRAMADO` (nulls first), `FECHA_CREACION`, `ID`.
- Marca `ENVIANDO` antes de enviar.
- Envia SMTP con `ASUNTO` y `MENSAJE` (HTML).

## Ejecucion

```bash
mvn spring-boot:run
```

## Estados
- Lee `PENDIENTE` y cambia a `ENVIANDO`.
- Si envia ok -> `ENVIADO`.
- Si falla y `REINTENTOS < SMTP_MAX_RETRIES` -> vuelve a `PENDIENTE` y programa `FECHA_PROGRAMADO` con `SMTP_RETRY_DELAY_MINUTES`.
- Si falla y `REINTENTOS >= SMTP_MAX_RETRIES` -> `ERROR`.

## Recovery ENVIANDO
- Cada `SMTP_RECOVER_INTERVAL_MS` revisa `ENVIANDO` viejos.
- Si estan viejos y `REINTENTOS < SMTP_MAX_RETRIES` -> vuelve a `PENDIENTE`.
- Si superan reintentos -> `ERROR`.
