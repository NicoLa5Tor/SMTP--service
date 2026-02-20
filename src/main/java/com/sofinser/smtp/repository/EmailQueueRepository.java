package com.sofinser.smtp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sofinser.smtp.model.EmailQueueItem;

public interface EmailQueueRepository extends JpaRepository<EmailQueueItem, Long> {

  @Query(value = "select * from SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "where id in (" +
      "  select id from (" +
      "    select id from SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "    where estado_envio = :status " +
      "    and id_modulo = :moduleId " +
      "    and (fecha_programado is null or fecha_programado <= sysdate) " +
      "    order by fecha_programado nulls first, fecha_creacion asc, id asc" +
      "  ) where rownum <= :limit" +
      ") " +
      "for update skip locked", nativeQuery = true)
  List<EmailQueueItem> findPendingForUpdate(
      @Param("status") String status,
      @Param("moduleId") long moduleId,
      @Param("limit") int limit);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'ENVIANDO' " +
      "where id in (:ids) and estado_envio = 'PENDIENTE' and id_modulo = :moduleId",
      nativeQuery = true)
  int markAsSending(@Param("ids") List<Long> ids, @Param("moduleId") long moduleId);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'ENVIADO', error_envio = null, fecha_envio = sysdate " +
      "where id = :id", nativeQuery = true)
  void markAsSent(@Param("id") long id);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'ERROR', error_envio = :error, reintentos = :retries, fecha_envio = sysdate " +
      "where id = :id", nativeQuery = true)
  void markAsError(
      @Param("id") long id,
      @Param("error") String error,
      @Param("retries") int retries);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'PENDIENTE', error_envio = :error, reintentos = :retries, " +
      "fecha_programado = :nextDate " +
      "where id = :id", nativeQuery = true)
  void markAsPending(
      @Param("id") long id,
      @Param("error") String error,
      @Param("retries") int retries,
      @Param("nextDate") java.sql.Timestamp nextDate);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'PENDIENTE' " +
      "where estado_envio = 'ENVIANDO' " +
      "and id_modulo = :moduleId " +
      "and fecha_creacion < (sysdate - (:minutes / 1440)) " +
      "and nvl(reintentos, 0) < :maxRetries", nativeQuery = true)
  int recoverStuck(@Param("moduleId") long moduleId,
      @Param("minutes") int minutes,
      @Param("maxRetries") int maxRetries);

  @Modifying
  @Query(value = "update SNIES_HECAA_V3.SN_NOT_CONTROL_ENVIOS " +
      "set estado_envio = 'ERROR', error_envio = :error, fecha_envio = sysdate " +
      "where estado_envio = 'ENVIANDO' " +
      "and id_modulo = :moduleId " +
      "and fecha_creacion < (sysdate - (:minutes / 1440)) " +
      "and nvl(reintentos, 0) >= :maxRetries", nativeQuery = true)
  int markStuckAsError(@Param("moduleId") long moduleId,
      @Param("minutes") int minutes,
      @Param("maxRetries") int maxRetries,
      @Param("error") String error);
}
