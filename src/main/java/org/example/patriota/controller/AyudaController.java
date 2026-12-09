package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class AyudaController {
    @GetMapping("/ayuda")
    public String ayudaCliente(HttpSession session, Model model) {
        return mostrar(session, model, 3, "Cliente", cliente());
    }

    @GetMapping("/vendedor/ayuda")
    public String ayudaVendedor(HttpSession session, Model model) {
        return mostrar(session, model, 2, "Vendedor", vendedor());
    }

    @GetMapping("/admin/ayuda")
    public String ayudaAdministrador(HttpSession session, Model model) {
        return mostrar(session, model, 1, "Administrador", administrador());
    }

    private String mostrar(HttpSession session, Model model, int rol, String etiqueta, List<TemaAyuda> temas) {
        model.addAttribute("rolAyuda", rol);
        model.addAttribute("etiquetaRolAyuda", etiqueta);
        model.addAttribute("nombreAyuda", session.getAttribute("nombreUsuario"));
        model.addAttribute("temasAyuda", temas);
        model.addAttribute("temaAyudaInicial", temas.get(0).getTitulo());
        return "centro-ayuda";
    }

    private List<TemaAyuda> cliente() {
        return List.of(
            t("Crear cuenta e iniciar sesión", "Accede a tu cuenta para comprar y consultar tus pedidos.", "Tu información es personal y solo verás tus compras.", "Abre “Crear cuenta” y completa tus datos.", "Inicia sesión con el correo y la contraseña registrados.", "Si olvidaste la contraseña, solicita el código de recuperación en tu correo."),
            t("Buscar prendas en el catálogo", "Encuentra productos y consulta sus opciones antes de comprar.", "Las opciones dependen de la disponibilidad del producto.", "Entra en “Catálogo” y busca por referencia o nombre.", "Abre la prenda para ver precio, tallas, colores y disponibilidad.", "Selecciona la variante que deseas agregar al carrito."),
            t("Confirmar un pedido contraentrega", "Revisa tu selección y los datos para la entrega.", "El pago se realiza contraentrega.", "Agrega las prendas al carrito e ingresa a “Ver mi carrito”.", "Verifica productos, cantidades y total.", "Completa la información de entrega y confirma el pedido."),
            t("Consultar fecha y estado de entrega", "Sigue el avance de una compra desde tu cuenta.", "El vendedor actualiza la fecha estimada y el estado del envío.", "Abre “Mis pedidos”.", "Selecciona el pedido para consultar fecha estimada, conductor y estado.", "Vuelve a revisar el detalle si recibes una actualización."),
            t("Reportar una falla", "Envía evidencia para que administración revise el caso.", "Adjunta una foto clara del problema reportado.", "Abre un pedido entregado en “Mis pedidos”.", "Elige “Reportar falla”, describe el inconveniente y adjunta la fotografía.", "Consulta la respuesta en “Mis reportes”.")
        );
    }

    private List<TemaAyuda> vendedor() {
        return List.of(
            t("Consultar pedidos asignados", "Revisa los datos de compra para preparar cada pedido.", "Solo debes gestionar los pedidos asignados a tu cuenta.", "Abre “Mis pedidos” en tu panel.", "Busca el pedido y entra a su detalle.", "Verifica prendas, cantidades y datos de contacto y entrega."),
            t("Definir o cambiar la fecha estimada", "Mantén al cliente informado sobre cuándo recibirá su pedido.", "Actualiza la fecha cuando cambie la coordinación de la entrega.", "Entra en “Seguimiento” y abre el pedido.", "Acuerda una fecha realista con el cliente.", "Registra la fecha estimada y guarda el seguimiento."),
            t("Marcar un pedido como enviado", "Registra el despacho cuando el pedido ya vaya en camino.", "Cambia el estado después de confirmar la salida del pedido.", "Abre el pedido preparado en “Seguimiento”.", "Confirma la fecha y los datos del despacho.", "Actualiza el estado a “Enviado”."),
            t("Confirmar la entrega", "Cierra el seguimiento cuando el cliente haya recibido la compra.", "Usa este estado solo después de confirmar la entrega.", "Busca el pedido que figura como “Enviado”.", "Confirma que el cliente recibió el pedido.", "Actualiza el estado a “Entregado”."),
            t("Atender una solicitud mayorista", "Coordina el pedido después de la decisión administrativa.", "La aprobación y el descuento mayorista los define administración.", "Revisa el pedido y la cantidad solicitada.", "Espera la aprobación administrativa si es una solicitud mayorista.", "Tras la aprobación, acuerda y registra la fecha estimada de entrega.")
        );
    }

    private List<TemaAyuda> administrador() {
        return List.of(
            t("Editar productos y precios", "Administra la información comercial visible en el catálogo.", "Los precios y la información del catálogo los modifica administración.", "Abre “Productos” en el panel.", "Busca la prenda y selecciona editar.", "Actualiza precio, referencia, tallas o colores y guarda."),
            t("Actualizar inventario", "Mantén las existencias registradas por talla o variante.", "Comprueba la variante seleccionada antes de guardar.", "Busca el producto por nombre o referencia.", "Edita las cantidades disponibles por talla o variante.", "Guarda y revisa que la disponibilidad quede correcta."),
            t("Gestionar cuentas de vendedores", "Controla las cuentas que acceden al panel de vendedor.", "Asigna el rol de vendedor únicamente a las cuentas correspondientes.", "Entra en “Vendedores”.", "Crea una cuenta o abre una cuenta existente.", "Completa o actualiza los datos y guarda."),
            t("Aprobar una solicitud mayorista", "Revisa la solicitud y registra tu decisión comercial.", "Las solicitudes mayoristas requieren aprobación administrativa; la regla configurada parte de 6 prendas.", "Abre “Mayoristas” y revisa productos y cantidades.", "Comprueba la regla de descuento vigente.", "Aprueba o rechaza la solicitud. Después, el vendedor coordina la fecha de entrega."),
            t("Responder un reporte de falla", "Revisa la evidencia del cliente y comunica la solución definida.", "El plazo operativo previsto para responder es de 3 a 4 días hábiles.", "Entra en “Reportes de fallas” y abre el reporte.", "Revisa la descripción, la foto y el pedido.", "Registra la decisión —por ejemplo, reparación o cambio— y responde al cliente."),
            t("Supervisar pedidos y entregas", "Consulta el avance de operación y apoya ante retrasos.", "El vendedor registra la fecha estimada y los cambios de estado.", "Consulta el resumen administrativo o el tablero de seguimiento.", "Revisa pedidos por atender, enviados y entregados.", "Solicita al vendedor actualizar información cuando sea necesario.")
        );
    }

    private TemaAyuda t(String titulo, String introduccion, String nota, String... pasos) {
        return new TemaAyuda(titulo, introduccion, nota, List.of(pasos));
    }

    public static class TemaAyuda {
        private final String titulo;
        private final String introduccion;
        private final String nota;
        private final List<String> pasos;
        public TemaAyuda(String titulo, String introduccion, String nota, List<String> pasos) {
            this.titulo = titulo; this.introduccion = introduccion; this.nota = nota; this.pasos = pasos;
        }
        public String getTitulo() { return titulo; }
        public String getIntroduccion() { return introduccion; }
        public String getNota() { return nota; }
        public List<String> getPasos() { return pasos; }
    }
}
