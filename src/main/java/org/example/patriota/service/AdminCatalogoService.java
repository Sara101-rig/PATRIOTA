package org.example.patriota.service;

import org.example.patriota.dto.AdminProductoForm;
import org.example.patriota.entity.*;
import org.example.patriota.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminCatalogoService {
    private static final List<String> COLORES=List.of("VERDE MILITAR","NEGRO","ARENA","BEIGE","AZUL OSCURO","GRIS","BLANCO","ROJO / BLANCO","VERDE MILITAR / CAMUFLADO");
    private final ProductoRepository productos;private final ProductoVarianteRepository variantes;private final CategoriaProductoRepository categorias;
    public AdminCatalogoService(ProductoRepository productos,ProductoVarianteRepository variantes,CategoriaProductoRepository categorias){this.productos=productos;this.variantes=variantes;this.categorias=categorias;}
    @Transactional(readOnly=true) public List<Producto> listar(){return productos.listarTodosConVariantes();}
    @Transactional(readOnly=true) public List<CategoriaProducto> categorias(){return categorias.findByActivaOrderByNombre(1);}
    @Transactional public Producto guardar(AdminProductoForm f){
        String referencia=f.getReferencia()==null?"":f.getReferencia().trim().replaceFirst("(?i)^REF\\. ","");
        if(!referencia.matches("[A-Za-z0-9-]{1,30}")||f.getNombre()==null||f.getNombre().isBlank()||f.getNombre().length()>150)throw new IllegalArgumentException("La referencia debe tener hasta 30 letras, números o guiones; el nombre es obligatorio.");
        if(f.getPrecio()==null||f.getPrecio().signum()<0)throw new IllegalArgumentException("Ingresa un precio válido, igual o mayor que cero.");
        if(f.getColor()!=null&&!f.getColor().isBlank()&&!COLORES.contains(f.getColor().trim().toUpperCase()))throw new IllegalArgumentException("Selecciona un color permitido.");
        Producto p=f.getId()==null?new Producto():productos.findById(f.getId()).orElseThrow(()->new IllegalArgumentException("Prenda no encontrada."));
        p.setReferencia(referencia);p.setNombre(f.getNombre().trim());p.setDescripcion(f.getDescripcion());p.setPrecio(f.getPrecio());p.setImagenPrincipal(blankToNull(f.getImagenPrincipal()));p.setImagenSecundaria(blankToNull(f.getImagenSecundaria()));p.setActivo(p.getActivo()==null?1:p.getActivo());
        if(f.getCategoriaId()!=null)p.setCategoria(categorias.findById(f.getCategoriaId()).orElseThrow(()->new IllegalArgumentException("Categoría no encontrada.")));
        Producto saved=productos.save(p);
        if(f.getTalla()!=null&&!f.getTalla().isBlank()&&f.getColor()!=null&&!f.getColor().isBlank()){
            ProductoVariante v=variantes.findByProducto_IdAndTallaIgnoreCaseAndColorIgnoreCase(saved.getId(),f.getTalla().trim(),f.getColor().trim()).orElseGet(ProductoVariante::new);
            v.setProducto(saved);v.setTalla(f.getTalla().trim());v.setColor(f.getColor().trim().toUpperCase());v.setActiva(1);variantes.save(v);
        }
        return saved;
    }
    @Transactional public void activar(Integer id,Integer activo){Producto p=productos.findById(id).orElseThrow(()->new IllegalArgumentException("Prenda no encontrada."));p.setActivo(activo==1?1:0);}
    private String blankToNull(String v){return v==null||v.isBlank()?null:v.trim();}
}
