package org.example.patriota.service;

import org.example.patriota.entity.*;
import org.example.patriota.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

@Service
public class ReporteFallaService {
    private final PedidoDetalleRepository detalles;private final ReporteFallaRepository reportes;private final ReporteFallaFotoRepository fotos;private final UsuarioRepository usuarios;private final PedidoHistorialRepository historial;private final Path uploadRoot;
    public ReporteFallaService(PedidoDetalleRepository detalles,ReporteFallaRepository reportes,ReporteFallaFotoRepository fotos,UsuarioRepository usuarios,PedidoHistorialRepository historial,@Value("${patriota.upload-dir:${user.home}/patriota-uploads}") String uploadDir){this.detalles=detalles;this.reportes=reportes;this.fotos=fotos;this.usuarios=usuarios;this.historial=historial;this.uploadRoot=Paths.get(uploadDir).toAbsolutePath().normalize();}
    @Transactional(readOnly=true) public List<PedidoDetalle> lineasEntregadas(Integer pedido,Integer cliente){return detalles.findByPedido_IdAndPedido_Cliente_IdUsuarioAndPedido_EstadoSeguimiento(pedido,cliente,"ENTREGADO");}
    @Transactional(readOnly=true) public List<ReporteFalla> listarCliente(Integer cliente){return reportes.findByCliente_IdUsuarioOrderByReportadoEnDesc(cliente);}
    @Transactional(readOnly=true) public List<ReporteFalla> listarTodos(){return reportes.findAllByOrderByReportadoEnDesc();}
    @Transactional public ReporteFalla crear(Integer detalleId,Integer clienteId,String descripcion,MultipartFile foto){
        if(descripcion==null||descripcion.isBlank()||descripcion.length()>4000)throw new IllegalArgumentException("Describe la falla (máximo 4000 caracteres).");if(foto==null||foto.isEmpty())throw new IllegalArgumentException("Adjunta una fotografía para enviar el reporte.");if(foto.getSize()>8L*1024*1024)throw new IllegalArgumentException("La foto no puede superar 8 MB.");String mime=foto.getContentType();if(!List.of("image/jpeg","image/png","image/webp").contains(mime))throw new IllegalArgumentException("Adjunta una imagen JPG, PNG o WEBP.");
        byte[] imageBytes;try{imageBytes=foto.getBytes();}catch(IOException e){throw new IllegalArgumentException("No se pudo leer la fotografía.",e);}String detected=detectarTipoImagen(imageBytes);if(!mime.equals(detected))throw new IllegalArgumentException("El contenido del archivo no coincide con una imagen JPG, PNG o WEBP válida.");
        PedidoDetalle d=detalles.findById(detalleId).orElseThrow(()->new IllegalArgumentException("Prenda no encontrada."));if(!Objects.equals(d.getPedido().getCliente().getIdUsuario(),clienteId)||!"ENTREGADO".equals(d.getPedido().getEstadoSeguimiento()))throw new IllegalArgumentException("Solo puedes reportar fallas de prendas entregadas en tus pedidos.");if(reportes.existsByPedidoDetalle_IdAndCliente_IdUsuarioAndEstadoIn(detalleId,clienteId,List.of("RECIBIDO","EN_REVISION")))throw new IllegalArgumentException("Ya existe un reporte abierto para esta prenda.");
        String extension=switch(mime){case "image/jpeg"->"jpg";case "image/png"->"png";default->"webp";};String filename=UUID.randomUUID()+"."+extension;Path destination=uploadRoot.resolve(filename).normalize();if(!destination.startsWith(uploadRoot))throw new IllegalStateException("Ruta de archivo no válida.");
        try{Files.createDirectories(uploadRoot);foto.transferTo(destination);}catch(IOException e){throw new IllegalStateException("No se pudo guardar la fotografía.",e);}
        try{ReporteFalla r=new ReporteFalla();r.setPedidoDetalle(d);r.setCliente(d.getPedido().getCliente());r.setDescripcion(descripcion.trim());r.setEstado("RECIBIDO");r.setReportadoEn(LocalDateTime.now());r.setFechaLimiteRespuesta(cuatroDiasHabiles(LocalDate.now()));ReporteFallaFoto f=new ReporteFallaFoto();f.setReporte(r);f.setRutaArchivo(filename);f.setTipoMime(mime);f.setSubidoEn(LocalDateTime.now());r.getFotos().add(f);return reportes.save(r);}catch(RuntimeException e){try{Files.deleteIfExists(destination);}catch(IOException ignored){}throw e;}
    }
    private String detectarTipoImagen(byte[] bytes){
        if(bytes.length>=3&&(bytes[0]&0xff)==0xff&&(bytes[1]&0xff)==0xd8&&(bytes[2]&0xff)==0xff)return "image/jpeg";
        if(bytes.length>=8&&(bytes[0]&0xff)==0x89&&bytes[1]=='P'&&bytes[2]=='N'&&bytes[3]=='G'&&(bytes[4]&0xff)==0x0d&&(bytes[5]&0xff)==0x0a&&(bytes[6]&0xff)==0x1a&&(bytes[7]&0xff)==0x0a)return "image/png";
        if(bytes.length>=12&&bytes[0]=='R'&&bytes[1]=='I'&&bytes[2]=='F'&&bytes[3]=='F'&&bytes[8]=='W'&&bytes[9]=='E'&&bytes[10]=='B'&&bytes[11]=='P')return "image/webp";
        return "";
    }
    @Transactional public void responder(Integer id,Integer adminId,String solucion,String respuesta){if((!"CAMBIO".equals(solucion)&&!"ARREGLO".equals(solucion))||respuesta==null||respuesta.isBlank()||respuesta.length()>4000)throw new IllegalArgumentException("Selecciona cambio o arreglo y escribe una respuesta (máximo 4000 caracteres).");ReporteFalla r=reportes.findById(id).orElseThrow(()->new IllegalArgumentException("Reporte no encontrado."));if(!List.of("RECIBIDO","EN_REVISION").contains(r.getEstado()))throw new IllegalArgumentException("El reporte ya fue respondido.");r.setSolucion(solucion);r.setRespuestaAdministrador(respuesta.trim());r.setEstado("RESPONDIDO");r.setRespondidoEn(LocalDateTime.now());PedidoHistorial h=new PedidoHistorial();h.setPedido(r.getPedidoDetalle().getPedido());h.setUsuario(usuarios.findById(adminId).orElse(null));h.setEstado("REPORTE_RESPONDIDO");h.setNota("Reporte #"+id+" respondido: "+solucion);h.setCreadoEn(LocalDateTime.now());historial.save(h);}
    @Transactional(readOnly=true) public FotoAcceso foto(Integer id,Integer usuarioId,boolean admin){ReporteFallaFoto foto=fotos.findById(id).orElseThrow(()->new IllegalArgumentException("Foto no encontrada."));if(!admin&&!Objects.equals(foto.getReporte().getCliente().getIdUsuario(),usuarioId))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"No tienes acceso a esta fotografía.");Path path=uploadRoot.resolve(foto.getRutaArchivo()).normalize();if(!path.startsWith(uploadRoot)||!Files.isRegularFile(path))throw new IllegalArgumentException("Archivo no disponible.");return new FotoAcceso(path,foto.getTipoMime());}
    private LocalDate cuatroDiasHabiles(LocalDate start){LocalDate d=start;int count=0;while(count<4){d=d.plusDays(1);if(d.getDayOfWeek()!=DayOfWeek.SATURDAY&&d.getDayOfWeek()!=DayOfWeek.SUNDAY)count++;}return d;}
    public record FotoAcceso(Path path,String mime){}
}

