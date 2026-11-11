package com.lanhouse.relatorios.repository;

import com.lanhouse.relatorios.model.SessaoLeitura;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SessaoLeituraRepository extends Repository<SessaoLeitura, Long> {

    @Query("""
            select s from SessaoLeitura s
            join fetch s.pc
            join fetch s.usuario
            where s.inicio >= :de and s.inicio < :ate
            order by s.inicio desc
            """)
    List<SessaoLeitura> buscarPorPeriodo(@Param("de") LocalDateTime de,
                                         @Param("ate") LocalDateTime ate,
                                         Pageable pageable);

    @Query("""
            select s from SessaoLeitura s
            join fetch s.pc
            join fetch s.usuario
            where s.usuario.id = :usuarioId and s.inicio >= :de and s.inicio < :ate
            order by s.inicio desc
            """)
    List<SessaoLeitura> buscarPorUsuarioEPeriodo(@Param("usuarioId") Long usuarioId,
                                                 @Param("de") LocalDateTime de,
                                                 @Param("ate") LocalDateTime ate,
                                                 Pageable pageable);

    // Sessões que tocaram o intervalo [de, ate): começaram antes do fim e não terminaram antes do começo.
    @Query("""
            select s from SessaoLeitura s
            join fetch s.pc
            where s.inicio < :ate and (s.fim is null or s.fim >= :de)
            """)
    List<SessaoLeitura> buscarQueTocaramPeriodo(@Param("de") LocalDateTime de,
                                                @Param("ate") LocalDateTime ate);
}
