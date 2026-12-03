package org.example.patriota.repository;

import org.example.patriota.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;



public interface ProductoRepository extends JpaRepository<Producto,Integer> {
    @Query("select distinct p from Producto p left join fetch p.categoria left join fetch p.variantes v where p.activo = 1 and (v is null or v.activa = 1) and (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')) or lower(p.referencia) like lower(concat('%', :q, '%'))) order by p.nombre")
    List<Producto> listarActivos(@Param("q") String q);
    @Query("select distinct p from Producto p left join fetch p.categoria left join fetch p.variantes order by p.nombre")
    List<Producto> listarTodosConVariantes();
    @Query("select distinct p from Producto p left join fetch p.variantes where p.id = :id") Optional<Producto> buscarConVariantes(@Param("id") Integer id);
}
