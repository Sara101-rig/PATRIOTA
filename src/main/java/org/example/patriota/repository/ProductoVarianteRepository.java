package org.example.patriota.repository;
import org.example.patriota.entity.ProductoVariante;import org.springframework.data.jpa.repository.EntityGraph;import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Lock;import org.springframework.data.repository.query.Param;import jakarta.persistence.LockModeType;import java.util.Optional;
public interface ProductoVarianteRepository extends JpaRepository<ProductoVariante,Integer>{
 @Override @EntityGraph(attributePaths="producto") Optional<ProductoVariante> findById(Integer id);
 Optional<ProductoVariante> findByProducto_IdAndTallaIgnoreCaseAndColorIgnoreCase(Integer productoId,String talla,String color);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @EntityGraph(attributePaths="producto") @org.springframework.data.jpa.repository.Query("select v from ProductoVariante v where v.id=:id and v.activa=1 and v.producto.activo=1") Optional<ProductoVariante> buscarActivaConBloqueo(@Param("id") Integer id);
}
