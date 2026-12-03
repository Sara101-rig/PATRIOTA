package org.example.patriota.repository;
import org.example.patriota.entity.PedidoDetalle;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle,Integer>{List<PedidoDetalle> findByPedido_IdAndPedido_Cliente_IdUsuarioAndPedido_EstadoSeguimiento(Integer pedidoId,Integer clienteId,String estado);}
