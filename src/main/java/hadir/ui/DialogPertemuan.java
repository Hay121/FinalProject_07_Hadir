package hadir.ui;

import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

import hadir.model.Pertemuan;

/**
 * Dialog mengoreksi pertemuan yang sudah ada: tanggal, jam mulai, topik, dan batas terlambat.
 * Mengubah jam mulai atau batas membuat status hasil pindai QR dihitung ulang oleh Pertemuan.
 */
public class DialogPertemuan extends DialogDasar {

    private final Pertemuan pertemuan;
    private final JTextField isianTopik = new JTextField(26);
    private final JSpinner pilihanTanggal = new JSpinner(new SpinnerDateModel());
    private final JSpinner pilihanJam = new JSpinner(new SpinnerDateModel());
    private final JSpinner pilihanBatas;

    public DialogPertemuan(Window induk, Pertemuan pertemuan) {
        super(induk, "Ubah pertemuan " + pertemuan.getNomor());
        this.pertemuan = pertemuan;
        isianTopik.setText(pertemuan.getTopik());
        Date waktu = Date.from(LocalDateTime.of(pertemuan.getTanggal(), pertemuan.getJamMulai()).atZone(ZoneId.systemDefault()).toInstant());
        pilihanTanggal.setEditor(new JSpinner.DateEditor(pilihanTanggal, "d MMMM yyyy"));
        pilihanTanggal.setValue(waktu);
        pilihanJam.setEditor(new JSpinner.DateEditor(pilihanJam, "HH.mm"));
        pilihanJam.setValue(waktu);
        pilihanBatas = new JSpinner(new SpinnerNumberModel(pertemuan.getBatasTerlambatMenit(), 0, 180, 5));
        JPanel barisBatas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisBatas.setOpaque(false);
        barisBatas.add(pilihanBatas);
        barisBatas.add(Tema.labelRedup("   menit setelah jam mulai"));
        TataFormulir formulir = new TataFormulir();
        formulir.tambah("Topik", isianTopik, null);
        formulir.tambah("Tanggal", pilihanTanggal, null);
        formulir.tambah("Jam mulai", pilihanJam, null);
        formulir.tambah("Batas terlambat", barisBatas, "Status Hadir dan Terlambat dari pindai QR dihitung ulang.");
        susun(formulir, "Simpan");
    }

    @Override
    protected String simpan() {
        LocalDate tanggal = ((Date) pilihanTanggal.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime jam = ((Date) pilihanJam.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        if (tanggal.isAfter(LocalDate.now())) {
            return "Tanggal pertemuan tidak boleh setelah hari ini.";
        }
        pertemuan.ubah(tanggal, jam, isianTopik.getText(), (Integer) pilihanBatas.getValue());
        return null;
    }
}
