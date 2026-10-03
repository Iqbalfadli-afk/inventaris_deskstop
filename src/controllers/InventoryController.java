package controllers;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Vector;

public class InventoryController {

    // 1. Logika Tambah/Kelola Data Barang
    public boolean tambahBarang(String id, String nama, int idKategori, int stok) {
        Connection conn = Database.getConnection();
        String query = "INSERT INTO barang (id_barang, nama_barang, id_kategori, stok) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setInt(3, idKategori);
            ps.setInt(4, stok);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal tambah barang: " + e.getMessage());
            return false;
        }
    }

    // 2. Logika Transaksi Barang Masuk / Keluar (Mengupdate Stok Otomatis)
    public boolean catatTransaksi(String idBarang, int idUser, String jenis, int jumlah) {
        Connection conn = Database.getConnection();
        String queryTx = "INSERT INTO transaksi (id_barang, id_user, jenis_transaksi, jumlah) VALUES (?, ?, ?, ?)";
        
        // Logika Matematika: Jika MASUK stok ditambah (+), jika KELUAR stok dikurang (-)
        String queryStok = jenis.equalsIgnoreCase("MASUK") ? 
                "UPDATE barang SET stok = stok + ? WHERE id_barang = ?" : 
                "UPDATE barang SET stok = stok - ? WHERE id_barang = ?";

        try {
            conn.setAutoCommit(false); // Memulai DB Transaction

            // Catat mutasi barang
            PreparedStatement psTx = conn.prepareStatement(queryTx);
            psTx.setString(1, idBarang);
            psTx.setInt(2, idUser);
            psTx.setString(3, jenis.toUpperCase());
            psTx.setInt(4, jumlah);
            psTx.executeUpdate();

            // Sinkronisasi update stok di tabel barang
            PreparedStatement psStok = conn.prepareStatement(queryStok);
            psStok.setInt(1, jumlah);
            psStok.setString(2, idBarang);
            psStok.executeUpdate();

            conn.commit(); // Simpan permanen jika keduanya sukses
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {} // Batalkan jika ada yang error
            System.err.println("Transaksi Gagal: " + e.getMessage());
            return false;
        }
    }
    

// 3. Logika Tambah Kategori
    public boolean tambahKategori(String namaKategori) {
        Connection conn = Database.getConnection();
        String query = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, namaKategori);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal tambah kategori: " + e.getMessage());
            return false;
        }
    }


public ArrayList<Vector<Object>> getLaporanStok() {
    ArrayList<Vector<Object>> dataLaporan = new ArrayList<>();
    Connection conn = Database.getConnection();
    // Menambahkan b.id_kategori ke dalam SELECT
    String query = "SELECT b.id_barang, b.nama_barang, b.id_kategori, k.nama_kategori, b.stok " +
                   "FROM barang b LEFT JOIN kategori k ON b.id_kategori = k.id_kategori";
    try {
        PreparedStatement ps = conn.prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("id_barang"));
            row.add(rs.getString("nama_barang"));
            row.add(rs.getInt("id_kategori"));    
            row.add(rs.getString("nama_kategori"));
            row.add(rs.getInt("stok"));
            dataLaporan.add(row);
        }
    } catch (SQLException e) {
        System.err.println("Gagal mengambil laporan: " + e.getMessage());
    }
    return dataLaporan;
}

public boolean hapusBarang(String idBarang) {
    Connection conn = Database.getConnection();
    String query = "DELETE FROM barang WHERE id_barang = ?";
    try {
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, idBarang);
        int rowsAffected = ps.executeUpdate();
        
        // Jika ada baris yang terhapus, return true
        return rowsAffected > 0;
    } catch (SQLException e) {
        System.err.println("DATABASE ERROR (Hapus Barang): " + e.getMessage());
        return false;
    }
}
}