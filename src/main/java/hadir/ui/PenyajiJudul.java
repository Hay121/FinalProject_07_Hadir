package hadir.ui;

import java.awt.Component;
import java.util.function.IntPredicate;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

/**
 * Menyejajarkan judul kolom dengan isinya: rata kiri untuk teks, rata tengah untuk kolom yang isinya
 * di tengah seperti P1 sampai P6 di rekap. Penyaji bawaan tema tetap dipakai untuk latar dan garisnya.
 */
public class PenyajiJudul implements TableCellRenderer {

    private final TableCellRenderer bawaan;
    private final IntPredicate kolomTengah;

    private PenyajiJudul(TableCellRenderer bawaan, IntPredicate kolomTengah) {
        this.bawaan = bawaan;
        this.kolomTengah = kolomTengah;
    }

    public static void pasang(JTable tabel, IntPredicate kolomTengah) {
        TableCellRenderer bawaan = tabel.getTableHeader().getDefaultRenderer();
        tabel.getTableHeader().setDefaultRenderer(new PenyajiJudul(bawaan, kolomTengah));
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
        Component komponen = bawaan.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
        if (komponen instanceof JLabel) {
            boolean tengah = kolomTengah.test(tabel.convertColumnIndexToModel(kolom));
            ((JLabel) komponen).setHorizontalAlignment(tengah ? SwingConstants.CENTER : SwingConstants.LEFT);
        }
        return komponen;
    }
}
