package coffeecraft.gui;

import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Barra de menú con atajos de teclado: Archivo, Ir a y Ayuda. */
public class BarraMenu extends JMenuBar {

    public BarraMenu(Contexto ctx, Navegador navegador, Runnable cerrarSesion, Runnable salir) {
        int ctrl = Toolkit.getDefaultToolkit().getMenuShortcutKeyMask();

        JMenu archivo = new JMenu("Archivo");
        archivo.setMnemonic(KeyEvent.VK_A);
        JMenuItem guardar = item("Guardar datos", KeyStroke.getKeyStroke(KeyEvent.VK_S, ctrl));
        guardar.addActionListener(e -> {
            if (ctx.guardar()) {
                ctx.anotar("Datos guardados manualmente");
                Dialogos.info(SwingUtilities.getWindowAncestor(this), "Datos guardados.");
            }
        });
        JMenuItem cerrar = item("Cerrar sesión", KeyStroke.getKeyStroke(KeyEvent.VK_L, ctrl));
        cerrar.addActionListener(e -> cerrarSesion.run());
        JMenuItem terminar = item("Salir", KeyStroke.getKeyStroke(KeyEvent.VK_Q, ctrl));
        terminar.addActionListener(e -> salir.run());
        archivo.add(guardar);
        archivo.add(cerrar);
        archivo.addSeparator();
        archivo.add(terminar);
        add(archivo);

        JMenu ir = new JMenu("Ir a");
        ir.setMnemonic(KeyEvent.VK_I);
        agregarDestino(ir, navegador, "Dashboard", VentanaPrincipal.DASHBOARD, KeyEvent.VK_1, ctrl);
        agregarDestino(ir, navegador, "Menú", VentanaPrincipal.MENU, KeyEvent.VK_2, ctrl);
        agregarDestino(ir, navegador, "Diseñar bebida", VentanaPrincipal.DISENAR, KeyEvent.VK_3, ctrl);
        agregarDestino(ir, navegador, "Clientes", VentanaPrincipal.CLIENTES, KeyEvent.VK_4, ctrl);
        agregarDestino(ir, navegador, "Pedidos", VentanaPrincipal.PEDIDOS, KeyEvent.VK_5, ctrl);
        if (ctx.esAdministrador()) { // estas tres pantallas solo existen para el administrador
            agregarDestino(ir, navegador, "Bitácora", VentanaPrincipal.BITACORA, KeyEvent.VK_6, ctrl);
            agregarDestino(ir, navegador, "Respaldos", VentanaPrincipal.RESPALDOS, KeyEvent.VK_7, ctrl);
            agregarDestino(ir, navegador, "Base de datos", VentanaPrincipal.BASEDATOS, KeyEvent.VK_8, ctrl);
        }
        add(ir);

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setMnemonic(KeyEvent.VK_Y);
        JMenuItem acerca = item("Acerca de CoffeeCraft", KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        acerca.addActionListener(e -> DialogoAcercaDe.mostrar(SwingUtilities.getWindowAncestor(this)));
        ayuda.add(acerca);
        add(ayuda);
    }

    private static JMenuItem item(String texto, KeyStroke atajo) {
        JMenuItem it = new JMenuItem(texto);
        it.setAccelerator(atajo);
        return it;
    }

    private static void agregarDestino(JMenu menu, final Navegador nav, String texto,
                                       final String pantalla, int tecla, int ctrl) {
        JMenuItem it = item(texto, KeyStroke.getKeyStroke(tecla, ctrl));
        it.addActionListener(e -> nav.ir(pantalla));
        menu.add(it);
    }
}
