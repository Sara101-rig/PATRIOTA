package org.example.patriota.repository;
import org.example.patriota.entity.CategoriaProducto;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto,Integer>{List<CategoriaProducto> findByActivaOrderByNombre(Integer activa);}
