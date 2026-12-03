package org.example.patriota.repository;
import org.example.patriota.entity.ReporteFalla;import org.springframework.data.jpa.repository.EntityGraph;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.Optional;
public interface ReporteFallaRepository extends JpaRepository<ReporteFalla,Integer>{
 @EntityGraph(attributePaths={"cliente","pedidoDetalle","pedidoDetalle.pedido","fotos"}) List<ReporteFalla> findByCliente_IdUsuarioOrderByReportadoEnDesc(Integer clienteId);
 @EntityGraph(attributePaths={"cliente","pedidoDetalle","pedidoDetalle.pedido","fotos"}) List<ReporteFalla> findAllByOrderByReportadoEnDesc();
 boolean existsByPedidoDetalle_IdAndCliente_IdUsuarioAndEstadoIn(Integer detalleId,Integer clienteId,List<String> estados);
 @EntityGraph(attributePaths={"cliente","pedidoDetalle","pedidoDetalle.pedido","fotos"}) Optional<ReporteFalla> findById(Integer id);
}
