# Arquitectura SMTP Service

## Objetivo
Procesar la cola de correos `UNIDEV_EMAIL_QUEUE` y enviar mensajes SMTP usando el contenido ya almacenado en `MENSAJE`.

Este servicio no crea tablas ni administra plantillas. Solo consume la cola que genera y mantiene el backend de UniDev.

## Componentes
- **Scheduler**: `EmailQueueProcessor`
  - Ejecuta el ciclo de envio con `@Scheduled`.
  - Hace recovery de registros `ENVIANDO` viejos.
- **Servicio de cola**: `EmailQueueService`
  - Reclama pendientes y controla estados.
  - Aplica reintentos y programas.
- **Repositorio JPA**: `EmailQueueRepository`
  - Consultas nativas con bloqueo `FOR UPDATE SKIP LOCKED`.
- **SMTP**: `EmailSender`
  - Envia via `JavaMailSender`.

## Flujo principal
1. `claimPending()` selecciona pendientes (FIFO) y los bloquea.
2. Marca `ENVIANDO`.
3. Envia SMTP por cada item.
4. Marca `ENVIADO` o `ERROR`.
5. Si falla y hay reintentos disponibles, regresa a `PENDIENTE` con `FECHA_PROGRAMADO`.

## Recovery
Cada `SMTP_RECOVER_INTERVAL_MS`:
- Si `ENVIANDO` viejo y `REINTENTOS < SMTP_MAX_RETRIES` -> `PENDIENTE`.
- Si `REINTENTOS >= SMTP_MAX_RETRIES` -> `ERROR`.

## Control de concurrencia
- `FOR UPDATE SKIP LOCKED` evita que dos instancias reclamen el mismo registro.
- Actualizacion a `ENVIANDO` condicionada por `PENDIENTE` + `ID_MODULO`.

## Configuracion clave
- `SMTP_POLL_MS`: intervalo del scheduler principal.
- `SMTP_BATCH_SIZE`: tamano del lote.
- `SMTP_MAX_RETRIES`: limite de reintentos.
- `SMTP_RETRY_DELAY_MINUTES`: retraso antes de reintentar.
- `SMTP_RECOVER_MINUTES`: umbral para recuperar `ENVIANDO`.
- `SMTP_RECOVER_INTERVAL_MS`: intervalo del recovery.

## Estados
- `PENDIENTE` -> listo para envio.
- `ENVIANDO` -> en proceso.
- `ENVIADO` -> envio exitoso.
- `ERROR` -> fallo definitivo.

## Limitaciones conocidas
- Envio sincronico (sin paralelismo).
- Sin metricas externas (solo logs).
