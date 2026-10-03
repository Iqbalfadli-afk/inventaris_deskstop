package views;

import controllers.AuthController;
import controllers.InventoryController;
import models.User;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Vector;

public class MainFrame extends JFrame {
    private InventoryController controller;
    private AuthController authController;
    private User userLogin;
    private JTable tabelLaporan;
    private DefaultTableModel tableModel;

    public MainFrame(User user) {
        this.userLogin = user;
        this.controller = new InventoryController();
        this.authController = new AuthController();

        // 1. PENGATURAN JENDELA
        setTitle("Sistem Manajemen Inventaris Barang - Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Header info user
        JLabel lblWelcome = new JLabel("Login Sebagai: " + userLogin.getUsername() + " (" + userLogin.getRole() + ")");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblWelcome.setBounds(30, 15, 500, 25);
        add(lblWelcome);

        // ==========================================
        // 2. PANEL TOMBOL AKSI (SISI KIRI - DENGAN TOMBOL HAPUS)
        // ==========================================
        JButton btnTambahBarang = new JButton("Kelola Barang Baru");
        JButton btnTambahKategori = new JButton("Kelola Kategori");
        JButton btnBarangMasuk = new JButton("Barang Masuk (+)");
        JButton btnBarangKeluar = new JButton("Barang Keluar (-)");
        JButton btnRefresh = new JButton("Refresh Tabel");
        JButton btnHapusBarang = new JButton("Hapus Barang (X)"); // Tombol Baru
        JButton btnTambahStaff = new JButton("Tambah Akun Staff");
        JButton btnClose = new JButton("Keluar Aplikasi");

        // Mengatur Posisi Tombol (Jarak Y renggang secara simetris)
        btnTambahBarang.setBounds(30, 60, 190, 40);
        btnTambahKategori.setBounds(30, 115, 190, 40);
        btnBarangMasuk.setBounds(30, 170, 190, 40);
        btnBarangKeluar.setBounds(30, 225, 190, 40);
        btnRefresh.setBounds(30, 280, 190, 40);
        btnHapusBarang.setBounds(30, 335, 190, 40); // Posisi tombol hapus
        btnTambahStaff.setBounds(30, 390, 190, 40);  // Digeser ke bawah
        
        // Tombol Close di paling bawah
        btnClose.setBounds(30, 570, 190, 40);
        btnClose.setBackground(new Color(255, 102, 102));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Beri warna pembeda untuk tombol hapus agar waspada saat klik
        btnHapusBarang.setBackground(new Color(255, 153, 51));
        btnHapusBarang.setForeground(Color.WHITE);
        btnHapusBarang.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Tambahkan ke frame
        add(btnTambahBarang);
        add(btnTambahKategori);
        add(btnBarangMasuk);
        add(btnBarangKeluar);
        add(btnRefresh);
        add(btnHapusBarang); 
        add(btnTambahStaff);
        add(btnClose);

        // ==========================================
        // 3. PANEL TABEL (SISI KANAN)
        // ==========================================
        JLabel lblTabel = new JLabel("Laporan Stok Gudang Real-time:");
        lblTabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTabel.setBounds(250, 35, 300, 20);
        add(lblTabel);

        String[] kolom = {"ID Barang", "Nama Barang", "ID Kat", "Kategori", "Stok"};
        
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Mengunci tabel agar read-only
            }
        };

        tabelLaporan = new JTable(tableModel);
        tabelLaporan.setRowHeight(35);
        tabelLaporan.setIntercellSpacing(new Dimension(10, 5));
        tabelLaporan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabelLaporan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabelLaporan.getTableHeader().setPreferredSize(new Dimension(0, 45));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tabelLaporan.getColumnCount(); i++) {
            tabelLaporan.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Proporsi lebar kolom sesuai permintaan sebelumnya
        tabelLaporan.getColumnModel().getColumn(0).setPreferredWidth(100); 
        tabelLaporan.getColumnModel().getColumn(1).setPreferredWidth(200); 
        tabelLaporan.getColumnModel().getColumn(2).setPreferredWidth(60);  
        tabelLaporan.getColumnModel().getColumn(3).setPreferredWidth(360); 
        tabelLaporan.getColumnModel().getColumn(4).setPreferredWidth(80);  

        JScrollPane scrollPane = new JScrollPane(tabelLaporan);
        scrollPane.setBounds(250, 60, 800, 550);
        add(scrollPane);

        // ==========================================
        // 4. LOGIKA HAK AKSES
        // ==========================================
        if (userLogin.getRole().equalsIgnoreCase("STAFF")) {
            btnTambahBarang.setEnabled(false);
            btnTambahKategori.setEnabled(false);
            btnHapusBarang.setEnabled(false); // Staff tidak boleh menghapus barang
            btnTambahStaff.setEnabled(false);
        }

        refreshTabel();

        // ==========================================
        // 5. EVENT LISTENERS
        // ==========================================

        // Aksi Hapus Barang
        btnHapusBarang.addActionListener(e -> {
            String idHapus = JOptionPane.showInputDialog("Masukkan ID Barang yang ingin dihapus:");
            if (idHapus != null && !idHapus.trim().isEmpty()) {
                // Beri pop-up konfirmasi peringatan agar tidak salah hapus
                int konfirmasi = JOptionPane.showConfirmDialog(
                    null, 
                    "Menghapus barang ini juga akan menghapus riwayat transaksinya.\nYakin ingin menghapus barang dengan ID: " + idHapus + "?", 
                    "Peringatan Hapus", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE
                );

                if (konfirmasi == JOptionPane.YES_OPTION) {
                    if (controller.hapusBarang(idHapus)) {
                        JOptionPane.showMessageDialog(null, "Barang dengan ID '" + idHapus + "' berhasil dihapus dari tabel!");
                        refreshTabel(); // Muat ulang tabel agar data langsung hilang di layar
                    } else {
                        JOptionPane.showMessageDialog(null, "Gagal menghapus! ID Barang tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnTambahKategori.addActionListener(e -> {
            String namaKat = JOptionPane.showInputDialog("Masukkan Nama Kategori Baru:");
            if (namaKat != null && !namaKat.trim().isEmpty()) {
                if (controller.tambahKategori(namaKat)) {
                    JOptionPane.showMessageDialog(null, "Kategori '" + namaKat + "' berhasil ditambahkan!");
                    refreshTabel();
                }
            }
        });

        btnTambahBarang.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Masukkan ID Barang:");
            String nama = JOptionPane.showInputDialog("Masukkan Nama Barang:");
            String idKatStr = JOptionPane.showInputDialog("Masukkan ID Kategori (Lihat kolom ID Kat):");
            String stokStr = JOptionPane.showInputDialog("Stok Awal:");
            
            try {
                if(id != null && nama != null && idKatStr != null && stokStr != null) {
                    int idKategori = Integer.parseInt(idKatStr);
                    int stok = Integer.parseInt(stokStr);
                    if (controller.tambahBarang(id, nama, idKategori, stok)) {
                        JOptionPane.showMessageDialog(null, "Barang baru berhasil didaftarkan!");
                        refreshTabel();
                    } else {
                        JOptionPane.showMessageDialog(null, "Gagal! Pastikan ID Barang unik.");
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Input salah! Gunakan angka untuk Stok/ID Kat.");
            }
        });

        btnBarangMasuk.addActionListener(e -> {
            String idBarang = JOptionPane.showInputDialog("Masukkan ID Barang:");
            String jmlStr = JOptionPane.showInputDialog("Jumlah Barang Masuk:");
            if (idBarang != null && jmlStr != null) {
                int jumlah = Integer.parseInt(jmlStr);
                int idUserInt = Integer.parseInt(userLogin.getIdUser());
                if (controller.catatTransaksi(idBarang, idUserInt, "MASUK", jumlah)) {
                    JOptionPane.showMessageDialog(null, "Stok berhasil ditambahkan!");
                    refreshTabel();
                } else {
                    JOptionPane.showMessageDialog(null, "Transaksi Gagal.");
                }
            }
        });

        btnBarangKeluar.addActionListener(e -> {
            String idBarang = JOptionPane.showInputDialog("Masukkan ID Barang:");
            String jmlStr = JOptionPane.showInputDialog("Jumlah Barang Keluar:");
            if (idBarang != null && jmlStr != null) {
                int jumlah = Integer.parseInt(jmlStr);
                int idUserInt = Integer.parseInt(userLogin.getIdUser());
                if (controller.catatTransaksi(idBarang, idUserInt, "KELUAR", jumlah)) {
                    JOptionPane.showMessageDialog(null, "Stok berhasil dikurangi!");
                    refreshTabel();
                } else {
                    JOptionPane.showMessageDialog(null, "Gagal! Stok tidak cukup.");
                }
            }
        });

        btnRefresh.addActionListener(e -> {
            refreshTabel();
            JOptionPane.showMessageDialog(null, "Data diperbarui!");
        });

        btnTambahStaff.addActionListener(e -> {
            String userBaru = JOptionPane.showInputDialog("Masukkan Username Staff Baru:");
            if (userBaru != null && !userBaru.trim().isEmpty()) {
                String passBaru = JOptionPane.showInputDialog("Masukkan Password Staff Baru:");
                if (passBaru != null && !passBaru.trim().isEmpty()) {
                    if (authController.tambahStaff(userBaru, passBaru)) {
                        JOptionPane.showMessageDialog(null, "Akun Staff '" + userBaru + "' berhasil dibuat!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Gagal! Username mungkin sudah ada.");
                    }
                }
            }
        });

        btnClose.addActionListener(e -> {
            int pilihan = JOptionPane.showConfirmDialog(null, "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private void refreshTabel() {
        tableModel.setRowCount(0);
        ArrayList<Vector<Object>> data = controller.getLaporanStok();
        for (Vector<Object> row : data) {
            tableModel.addRow(row);
        }
    }
}