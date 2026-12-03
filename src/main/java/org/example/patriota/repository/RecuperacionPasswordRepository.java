package org.example.patriota.repository;

import org.example.patriota.entity.RecuperacionPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;
import jakarta.persistence.LockModeType;

public interface RecuperacionPasswordRepository extends JpaRepository<RecuperacionPassword,Integer> {
    Optional<RecuperacionPassword> findByTokenHashAndUsadoEnIsNull(String tokenHash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RecuperacionPassword r join fetch r.usuario u where lower(u.correo) = lower(:correo) and r.usadoEn is null order by r.creadoEn desc")
    List<RecuperacionPassword> buscarPendientesPorCorreo(@Param("correo") String correo);
    @org.springframework.data.jpa.repository.Modifying
    @Query("update RecuperacionPassword r set r.usadoEn = :ahora where r.usuario.idUsuario = :usuarioId and r.usadoEn is null")
    void invalidarPendientes(@Param("usuarioId") Integer usuarioId, @Param("ahora") LocalDateTime ahora);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RecuperacionPassword r where r.tokenHash = :hash and r.usadoEn is null")
    Optional<RecuperacionPassword> buscarParaCanje(@Param("hash") String hash);
}
