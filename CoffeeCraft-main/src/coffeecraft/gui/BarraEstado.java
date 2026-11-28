package coffeecraft.gui;

import coffeecraft.modelo.EstadoPedido;
import coffeecraft.servicio.Reportes;
import coffeecraft.servicio.Sesion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Barra inferior: quién está en sesión, pedidos pendientes y reloj que se actualiza cada segundo. */
public class BarraEstado extends JPanel implements Actualizable {
    private final Contexto ctx;
    private final JLabel lblSesion = new JLabel();
    private final JLabel lblPendientes = new JLabel();
    private final JLabel lblReloj = new JLabel();
    private final Timer reloj;

    public BarraEstado(Contexto ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(20, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDE),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));

        Font fuente = Estilo.fuente(Font.PLAIN, 12);
        for (JLabel l : new JLabel[]{lblSesion, lblPendientes, lblReloj}) {
            l.setFont(fuente);
            l.setForeground(Estilo.TEXTO_SUAVE);
        }
        Sesion s = ctx.getSesion();
        lblSesion.setText("Sesión: " + s.getUsuario() + " · " + s.getRol() + " · turno " + s.getTurno());
        add(lblSesion, BorderLayout.WEST);
        lblPendientes.setHorizontalAlignment(JLabel.CENTER);
        add(lblPendientes, BorderLayout.CENTER);
        add(lblReloj, BorderLayout.EAST);

        final SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
        lblReloj.setText(formato.format(new Date()));
        reloj = new Timer(1000, e -> lblReloj.setText(formato.format(new Date())));
        reloj.start();
        actualizar();
    }

    @Override
    public void actualizar() {
        int[] porEstado = Reportes.pedidosPorEstado(ctx.getDatos().getUsuarios());
        int pendientes = porEstado[EstadoPedido.PENDIENTE.ordinal()];
        int enPreparacion = porEstado[EstadoPedido.EN_PREPARACION.ordinal()];
        lblPendientes.setText(pendientes + " pendiente(s) · " + enPreparacion + " en preparación");
    }

    public void detener() {
        reloj.stop();
    }
}