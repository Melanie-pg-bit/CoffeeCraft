package coffeecraft.persistencia;

import coffeecraft.modelo.EstadoPedido;
import coffeecraft.modelo.Pedido;
import coffeecraft.modelo.Usuario;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Resumen de ventas en formato binario con DataOutputStream / DataInputStream:
 * se guardan datos primitivos (int, long, double...) tal cual, no como texto.
 * El orden de lectura debe ser EXACTAMENTE el mismo que el de escritura.
 */
public class ResumenBinario {
    private static final int MARCA = 0xC0FFEE01; // identifica que el archivo es de CoffeeCraft

    private ResumenBinario() {
    }

    /** Un pedido resumido. */
    public static class Registro {
        public final int id;
        public final String cliente;
        public final long fecha;
        public final EstadoPedido estado;
        public final int bebidas;
        public final double total;
        public final int minutos;

        Registro(int id, String cliente, long fecha, EstadoPedido estado, int bebidas, double total, int minutos) {
            this.id = id;
            this.cliente = cliente;
            this.fecha = fecha;
            this.estado = estado;
            this.bebidas = bebidas;
            this.total = total;
            this.minutos = minutos;
        }
    }

    /** Lo que se obtiene al leer el archivo. */
    public static class Resumen {
        public final long generado;
        public final List<Registro> registros;

        Resumen(long generado, List<Registro> registros) {
            this.generado = generado;
            this.registros = registros;
        }

        public double ingresos() {
            double suma = 0;
            for (Registro r : registros) {
                suma += r.total;
            }
            return suma;
        }
    }

    public static void guardar(List<Usuario> usuarios, File archivo) throws IOException {
        int cantidad = 0;
        for (Usuario u : usuarios) {
            cantidad += u.cantidadPedidos();
        }
        try (DataOutputStream salida = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivo)))) {
            salida.writeInt(MARCA);
            salida.writeLong(System.currentTimeMillis());
            salida.writeInt(cantidad);
            for (Usuario u : usuarios) {
                for (Pedido p : u.verHistorial()) {
                    salida.writeInt(p.getId());
                    salida.writeUTF(u.getNombre());
                    salida.writeLong(p.getFecha().getTime());
                    salida.writeByte(p.getEstado().ordinal());
                    salida.writeInt(p.cantidadBebidas());
                    salida.writeDouble(p.calcularTotal());
                    salida.writeInt(p.calcularTiempoEntrega());
                }
            }
        }
    }

    public static Resumen leer(File archivo) throws IOException {
        try (DataInputStream entrada = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            if (entrada.readInt() != MARCA) {
                throw new IOException("El archivo no es un resumen de CoffeeCraft.");
            }
            long generado = entrada.readLong();
            int cantidad = entrada.readInt();
            EstadoPedido[] estados = EstadoPedido.values();
            List<Registro> registros = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                int id = entrada.readInt();
                String cliente = entrada.readUTF();
                long fecha = entrada.readLong();
                EstadoPedido estado = estados[entrada.readByte()];
                int bebidas = entrada.readInt();
                double total = entrada.readDouble();
                int minutos = entrada.readInt();
                registros.add(new Registro(id, cliente, fecha, estado, bebidas, total, minutos));
            }
            return new Resumen(generado, registros);
        }
    }

    /** Texto legible del resumen, para mostrarlo en pantalla. */
    public static String comoTexto(Resumen r, long bytes) {
        StringBuilder sb = new StringBuilder();
        sb.append("RESUMEN BINARIO DE VENTAS\n");
        sb.append("Generado: ").append(new Date(r.generado)).append('\n');
        sb.append("Tamaño del archivo: ").append(bytes).append(" bytes\n");
        sb.append("Pedidos: ").append(r.registros.size())
                .append("   Ingresos: S/ ").append(String.format("%.2f", r.ingresos())).append("\n\n");
        sb.append(String.format("%-5s %-24s %-16s %7s %10s %6s%n", "N°", "Cliente", "Estado", "Bebidas", "Total", "Min"));
        for (Registro x : r.registros) {
            sb.append(String.format("%-5d %-24s %-16s %7d %10.2f %6d%n",
                    x.id, x.cliente, x.estado.getEtiqueta(), x.bebidas, x.total, x.minutos));
        }
        return sb.toString();
    }
}