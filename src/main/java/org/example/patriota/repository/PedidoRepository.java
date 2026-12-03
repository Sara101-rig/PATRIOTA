package org.example.patriota.repository;
import org.example.patriota.entity.Pedido;import org.springframework.data.jpa.repository.EntityGraph;import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Lock;import org.springframework.data.jpa.repository.Query;import org.springframework.data.repository.query.Param;import jakarta.persistence.LockModeType;import java.util.List;import java.util.Optional;
public interface PedidoRepository extends JpaRepository<Pedido,Integer>{
 @Query("select count(p) from Pedido p where p.cliente.idUsuario=:clienteId and p.fechaEntregaEstimada is not null and p.conductorEntrega is not null and (p.estadoSeguimiento is null or p.estadoSeguimiento <> 'ENTREGADO')") long contarEntregasProgramadas(@Param("clienteId") Integer clienteId);
 @EntityGraph(attributePaths={"detalles","detalles.variante","detalles.variante.producto","cliente","vendedor"}) List<Pedido> findByCliente_IdUsuarioOrderByFechaPedidoDesc(Integer clienteId);
 @EntityGraph(attributePaths={"detalles","detalles.variante","detalles.variante.producto","cliente","vendedor"}) List<Pedido> findAllByOrderByFechaPedidoDesc();
 @Query("select count(p) from Pedido p where p.vendedor is null or p.vendedor.idUsuario=:vendedorId") long contarDisponiblesParaVendedor(@Param("vendedorId") Integer vendedorId);
 @EntityGraph(attributePaths={"detalles","detalles.variante","detalles.variante.producto","cliente","vendedor"}) Optional<Pedido> findByIdAndCliente_IdUsuario(Integer id,Integer clienteId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Pedido p where p.id=:id") Optional<Pedido> bloquearPorId(@Param("id") Integer id);
}
