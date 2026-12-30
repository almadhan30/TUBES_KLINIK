package view;

import java.awt.GridLayout;
import java.util.function.Supplier;
import javax.swing.*;
import model.User;

public class MenuView extends JFrame {

    public MenuView(User user) {
        setTitle("Menu - Klinik Pratama");
        setSize(300, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(0, 1, 8, 8));

        tombol("Data Pasien", () -> new PasienView(user));
        tombol("Pendaftaran", () -> new PendaftaranView(user));
        tombol("Data Obat", ObatView::new);
        tombol("Resep", ResepView::new);
        tombol("Pembayaran", PembayaranView::new);
    }

    private void tombol(String teks, Supplier<JFrame> jendela) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> jendela.get().setVisible(true));
        add(b);
    }
}