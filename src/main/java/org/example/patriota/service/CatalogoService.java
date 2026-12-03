package org.example.patriota.service;

import org.example.patriota.entity.Producto;
import org.example.patriota.repository.ProductoRepository;
import org.example.patriota.repository.CategoriaProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;

@Service
public class CatalogoService {
    private final ProductoRepository productos;
    private final CategoriaProductoRepository categorias;
    public CatalogoService(ProductoRepository productos,CategoriaProductoRepository categorias){this.productos=productos;this.categorias=categorias;}
    @Transactional(readOnly=true)
    public List<Producto> listar(String consulta){
        String q=consulta==null||consulta.isBlank()?null:consulta.trim();
        List<Producto> resultado=productos.listarActivos(q);
        for(Producto producto:resultado){
            producto.getVariantes().sort(Comparator
                    .comparingInt((org.example.patriota.entity.ProductoVariante variante)->ordenTalla(variante.getTalla()))
                    .thenComparing(org.example.patriota.entity.ProductoVariante::getColor,String.CASE_INSENSITIVE_ORDER));
        }
        return resultado;
    }
    private int ordenTalla(String talla){
        if(talla==null)return Integer.MAX_VALUE;
        return switch(talla.trim().toUpperCase()){
            case "S"->0;
            case "M"->1;
            case "L"->2;
            case "XL"->3;
            default->4;
        };
    }
    @Transactional(readOnly=true)
    public List<org.example.patriota.entity.CategoriaProducto> categorias(){return categorias.findByActivaOrderByNombre(1);}
}
