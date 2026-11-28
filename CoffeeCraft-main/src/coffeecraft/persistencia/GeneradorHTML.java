package coffeecraft.persistencia;

import coffeecraft.modelo.EstadoPedido;
import coffeecraft.modelo.Pedido;
import coffeecraft.modelo.TipoBebida;
import coffeecraft.modelo.Usuario;
import coffeecraft.servicio.Reportes;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** Genera un reporte de ventas como página HTML (un archivo de texto con etiquetas). */
public class GeneradorHTML {
    private GeneradorHTML() {
    }

    public static void guardar(List<Usuario> usuarios, String autor, File archivo) throws IOException {
        try (PrintWriter salida = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            salida.print(generar(usuarios, autor));
        }
    }

    public static String generar(List<Usuario> usuarios, String autor) {
        double[] totales = Reportes.totalesPorPedido(usuarios);
        StringBuilder h = new StringBuilder();
        h.append("<!DOCTYPE html>\n<html lang=\"es\">\n<head>\n<meta charset=\"UTF-8\">\n");
        h.append("<title>Reporte de ventas - CoffeeCraft</title>\n<style>\n");
        h.append("body{font-family:Segoe UI,Arial,sans-serif;background:#FBF4EC;color:#2B1D12;margin:0;padding:32px}\n");
        h.append("h1{color:#4A2C1A;margin:0 0 4px}h2{color:#8B5A33;margin-top:32px}\n");
        h.append(".sub{color:#8C7B6B;margin-bottom:24px}\n");
        h.append(".kpis{display:flex;gap:16px}.kpi{background:#fff;border:1px solid #EADBCB;border-radius:10px;padding:14px 20px}\n");
        h.append(".kpi b{display:block;font-size:26px;color:#8B5A33}\n");
        h.append("table{border-collapse:collapse;width:100%;background:#fff}\n");
        h.append("th{background:#4A2C1A;color:#fff;text-align:left;padding:8px 10px}\n");
        h.append("td{padding:7px 10px;border-bottom:1px solid #EADBCB}\n");
        h.append("td.num,th.num{text-align:right}\n</style>\n</head>\n<body>\n");

        h.append("<h1>CoffeeCraft - Reporte de ventas</h1>\n");
        h.append("<div class=\"sub\">Generado el ")
                .append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()))
                .append(" por ").append(escapar(autor)).append("</div>\n");

        h.append("<div class=\"kpis\">\n");
        kpi(h, "Clientes", String.valueOf(usuarios.size()));
        kpi(h, "Pedidos", String.valueOf(totales.length));
        kpi(h, "Ingresos", moneda(Reportes.suma(totales)));
        kpi(h, "Ticket promedio", moneda(Reportes.promedio(totales)));
        h.append("</div>\n");

        h.append("<h2>Bebidas vendidas por tipo</h2>\n<table>\n<tr><th>Bebida</th><th class=\"num\">Cantidad</th></tr>\n");
        TipoBebida[] tipos = TipoBebida.values();
        int[] porTipo = Reportes.bebidasPorTipo(usuarios);
        for (int i = 0; i < tipos.length; i++) {
            h.append("<tr><td>").append(escapar(tipos[i].getNombre())).append("</td><td class=\"num\">")
                    .append(porTipo[i]).append("</td></tr>\n");
        }
        h.append("</table>\n");

        h.append("<h2>Mejores clientes</h2>\n<table>\n<tr><th>#</th><th>Cliente</th>"
                + "<th class=\"num\">Pedidos</th><th class=\"num\">Gastado</th></tr>\n");
        Usuario[] top = Reportes.topClientes(usuarios, 5);
        for (int i = 0; i < top.length; i++) {
            h.append("<tr><td>").append(i + 1).append("</td><td>").append(escapar(top[i].getNombre()))
                    .append("</td><td class=\"num\">").append(top[i].cantidadPedidos())
                    .append("</td><td class=\"num\">").append(moneda(top[i].totalGastado())).append("</td></tr>\n");
        }
        h.append("</table>\n");

        h.append("<h2>Últimos pedidos</h2>\n<table>\n<tr><th>N°</th><th>Cliente</th><th>Estado</th>"
                + "<th class=\"num\">Bebidas</th><th class=\"num\">Total</th></tr>\n");
        List<Pedido> pedidos = new ArrayList<>();
        List<String> duenos = new ArrayList<>();
        for (Usuario u : usuarios) {
            for (Pedido p : u.verHistorial()) {
                pedidos.add(p);
                duenos.add(u.getNombre());
            }
        }
        List<Integer> orden = new ArrayList<>();
        for (int i = 0; i < pedidos.size(); i++) {
            orden.add(i);
        }
        final List<Pedido> ref = pedidos;
        Collections.sort(orden, (a, b) -> ref.get(b).getId() - ref.get(a).getId());
        for (int k = 0; k < Math.min(15, orden.size()); k++) {
            Pedido p = pedidos.get(orden.get(k));
            EstadoPedido e = p.getEstado();
            h.append("<tr><td>").append(p.getId()).append("</td><td>").append(escapar(duenos.get(orden.get(k))))
                    .append("</td><td>").append(escapar(e.getEtiqueta())).append("</td><td class=\"num\">")
                    .append(p.cantidadBebidas()).append("</td><td class=\"num\">")
                    .append(moneda(p.calcularTotal())).append("</td></tr>\n");
        }
        h.append("</table>\n</body>\n</html>\n");
        return h.toString();
    }

    private static void kpi(StringBuilder h, String titulo, String valor) {
        h.append("<div class=\"kpi\"><b>").append(escapar(valor)).append("</b>")
                .append(escapar(titulo)).append("</div>\n");
    }

    private static String moneda(double v) {
        return String.format("S/ %.2f", v);
    }

    /** Evita que un nombre con símbolos como &lt; o &amp; rompa la página. */
    static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
