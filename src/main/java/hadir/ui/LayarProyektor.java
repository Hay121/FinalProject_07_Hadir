package hadir.ui;

import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;

/**
 * Jendela layar penuh tanpa bingkai untuk proyektor. Jika laptop tersambung ke dua layar,
 * jendela dibuka di layar terakhir, yang biasanya proyektor. Tombol Esc menutupnya.
 */
public class LayarProyektor extends JFrame {

    public LayarProyektor(TampilanSesi tampilan) {
        super("Hadir: layar proyektor");
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        KanvasProyektor kanvas = new KanvasProyektor(tampilan);
        setContentPane(kanvas);
        GraphicsDevice[] semuaLayar = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        setBounds(semuaLayar[semuaLayar.length - 1].getDefaultConfiguration().getBounds());
        kanvas.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "tutup");
        kanvas.getActionMap().put("tutup", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
}
