package org.example.patriota.service;

import org.example.patriota.entity.Pedido;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardResumenService {
    private static final int CHART_BOTTOM = 190;
    private static final int CHART_HEIGHT = 135;
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag("es-CO"));

    public Map<String, Object> ventasUltimosSieteDias(List<Pedido> pedidos) {
        LocalDate hoy = LocalDate.now();
        LocalDate primerDia = hoy.minusDays(6);
        List<BigDecimal> valores = new ArrayList<>(7);
        BigDecimal totalSemana = BigDecimal.ZERO;
        BigDecimal maximoDia = BigDecimal.ZERO;

        for (int indice = 0; indice < 7; indice++) {
            LocalDate dia = primerDia.plusDays(indice);
            BigDecimal totalDia = pedidos.stream()
                    .filter(pedido -> pedido.getFechaPedido() != null
                            && pedido.getFechaPedido().toLocalDate().equals(dia))
                    .map(Pedido::getTotal)
                    .filter(total -> total != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            valores.add(totalDia);
            totalSemana = totalSemana.add(totalDia);
            if (totalDia.compareTo(maximoDia) > 0) maximoDia = totalDia;
        }

        List<Map<String, Object>> puntos = new ArrayList<>(7);
        StringBuilder polilinea = new StringBuilder();
        for (int indice = 0; indice < valores.size(); indice++) {
            LocalDate dia = primerDia.plusDays(indice);
            BigDecimal valor = valores.get(indice);
            double proporcion = maximoDia.signum() == 0
                    ? 0.0
                    : valor.divide(maximoDia, 4, RoundingMode.HALF_UP).doubleValue();
            int x = 30 + indice * 90;
            int y = CHART_BOTTOM - (int) Math.round(proporcion * CHART_HEIGHT);
            Map<String, Object> punto = new LinkedHashMap<>();
            punto.put("x", x);
            punto.put("y", y);
            punto.put("etiqueta", dia.format(DAY_LABEL).replace(".", ""));
            punto.put("valor", valor);
            puntos.add(punto);
            if (indice > 0) polilinea.append(' ');
            polilinea.append(x).append(',').append(y);
        }

        String puntosSvg = polilinea.toString();
        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("puntos", puntos);
        resumen.put("polilinea", puntosSvg);
        resumen.put("area", puntosSvg + " 570,205 30,205");
        resumen.put("total", totalSemana);
        return resumen;
    }
}
