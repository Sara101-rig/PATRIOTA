package org.example.patriota.service;

import org.example.patriota.dto.LineaCarrito;
import org.example.patriota.entity.ProductoVariante;
import org.example.patriota.repository.ProductoVarianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class CarritoService {
    private final ProductoVarianteRepository variantes;
    public CarritoService(ProductoVarianteRepository variantes){this.variantes=variantes;}
    @Transactional(readOnly=true)
    public List<LineaCarrito> cargar(Map<Integer,Integer> cantidades){
        if(cantidades==null||cantidades.isEmpty())return List.of();List<LineaCarrito> result=new ArrayList<>();
        cantidades.forEach((id,qty)->variantes.findById(id).filter(v->v.getActiva()==1&&v.getProducto().getActivo()==1).ifPresent(v->{LineaCarrito line=new LineaCarrito();line.setIdVariante(v.getId());line.setReferencia(v.getProducto().getReferencia());line.setNombre(v.getProducto().getNombre());line.setTalla(v.getTalla());line.setColor(v.getColor());line.setImagen(v.getProducto().getImagenPrincipal());line.setPrecio(v.getProducto().getPrecio());line.setCantidad(qty);result.add(line);}));
        return result;
    }
    @Transactional(readOnly=true)
    public boolean disponible(Integer variante,Integer cantidad){return variantes.findById(variante).filter(v->v.getActiva()==1&&v.getProducto().getActivo()==1&&cantidad>0&&cantidad<=99).isPresent();}
}

