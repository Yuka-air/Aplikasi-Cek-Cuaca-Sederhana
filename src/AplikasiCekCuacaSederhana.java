/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author acer3
 */

import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;


public class AplikasiCekCuacaSederhana extends javax.swing.JFrame {
     DefaultTableModel model;
    List<String> favorit = new ArrayList<>();
    List<String[]> riwayat = new ArrayList<>();
    
    // Ganti dengan API key kamu sendiri (jika online)
    private final String API_KEY = "d4aa301adb93127007e118d1153d6baa"; 
    private final String FILE_CSV = "riwayat_cuaca.csv";
    
   
    /**
     * Creates new form AplikasiCekCuacaSederhana
     */
    public AplikasiCekCuacaSederhana() {
        initComponents();
        
        TextField1.addActionListener(new java.awt.event.ActionListener() {
    @Override
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        cekCuaca();
    }
});
        
        
        setLocationRelativeTo(null);
        setTitle("Aplikasi Cek Cuaca Sederhana");
        model = new DefaultTableModel(new String[]{"Kota", "Deskripsi", "Suhu (°C)", "Kelembapan (%)", "Angin (m/s)"}, 0);
        tblRiwayat.setModel(model);
    }

    // ================== LOGIKA UTAMA ===================
    
    private void cekCuaca() {
    String inputKota = TextField1.getText().trim();
    String kota;

    if (!inputKota.isEmpty()) {
        kota = inputKota;

        // Cek apakah kota sudah ada di ComboBox, kalau belum tambahkan
        boolean exists = false;
        for (int i = 0; i < cbKota.getItemCount(); i++) {
            if (cbKota.getItemAt(i).equalsIgnoreCase(kota)) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            cbKota.addItem(kota);
            JOptionPane.showMessageDialog(this, 
                "Kota \"" + kota + "\" ditambahkan ke daftar pilihan!",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        }

        // Kosongkan textfield setelah digunakan
        TextField1.setText("");
    } else {
        // Jika textfield kosong, gunakan kota yang dipilih di combo box
        kota = cbKota.getSelectedItem().toString();
    }

    try {
        // API OpenWeatherMap
        String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + kota +
                "&appid=" + API_KEY + "&units=metric&lang=id";
        
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setRequestMethod("GET");
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        
        JSONObject json = new JSONObject(sb.toString());
        String deskripsi = json.getJSONArray("weather").getJSONObject(0).getString("description");
        double suhu = json.getJSONObject("main").getDouble("temp");
        int kelembapan = json.getJSONObject("main").getInt("humidity");
        double angin = json.getJSONObject("wind").getDouble("speed");
        
        
        lblDeskripsi.setText(deskripsi);
        lblSuhu.setText(String.format("%.1f °C", suhu));
        lblKelembapan.setText(kelembapan + " %");
        lblAngin.setText(angin + " m/s");

        setIkonCuaca(deskripsi);
        // Simpan ke tabel dan list riwayat
        String[] data = {kota, deskripsi, String.valueOf(suhu), String.valueOf(kelembapan), String.valueOf(angin)};
        model.addRow(data);
        riwayat.add(data);
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Gagal mengambil data cuaca untuk kota: " + kota + 
            "\nPeriksa koneksi internet atau nama kota yang dimasukkan.",
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    
    
    private void simpanFavorit() {
    
    String inputKota = TextField1.getText().trim();
    String kota = "";

    if (!inputKota.isEmpty()) {
        kota = inputKota; // jika user mengetik manual
    } else if (cbKota.getSelectedItem() != null && !cbKota.getSelectedItem().toString().trim().isEmpty()) {
        kota = cbKota.getSelectedItem().toString(); // jika user memilih dari combo box
    } else {
        JOptionPane.showMessageDialog(this,
            "Masukkan atau pilih nama kota terlebih dahulu sebelum menyimpan favorit!",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE);
        return; // ⛔ hentikan eksekusi
    }

    // ✅ Simpan hanya jika kota valid
    if (!favorit.contains(kota)) {
        favorit.add(kota);
        cbKota.addItem(kota);
        JOptionPane.showMessageDialog(this, "Kota " + kota + " ditambahkan ke favorit!");
    } else {
        JOptionPane.showMessageDialog(this, "Kota sudah ada di favorit!");
    }

    // Kosongkan TextField agar bersih setelah menyimpan
    TextField1.setText("");
}

     
   private void simpanCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_CSV))) {
            pw.println("Kota,Deskripsi,Suhu,Kelembapan,Angin");
            for (String[] data : riwayat) {
                pw.println(String.join(",", data));
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke file CSV!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file!");
        }
    }
   
   private void muatCSV() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_CSV))) {
            model.setRowCount(0);
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                model.addRow(data);
                riwayat.add(data);
            }
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat dari file CSV!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat file!");
        }
    }
   
   private void clearHasil() {
    model.setRowCount(0);

    // Kosongkan teks label
    lblDeskripsi.setText("");
    lblSuhu.setText("");
    lblKelembapan.setText("");
    lblAngin.setText("");

    // Hapus ikon cuaca (tanpa menghapus komponennya)
    lblIkon.setIcon(null);
    lblIkon.setText("");
}

   
   
  // ================== GUNAKAN ICON GAMBAR (.PNG) ===================
   
private void setIkonCuaca(String deskripsi) {
    deskripsi = deskripsi.toLowerCase();
    String pathGambar = "";

    if (deskripsi.contains("hujan")) {
        pathGambar = "icons/rain.png";
    } else if (deskripsi.contains("berawan")) {
        pathGambar = "icons/cloud.png";
    } else if (deskripsi.contains("cerah")) {
        pathGambar = "icons/sunny.png";
    } else {
        pathGambar = "icons/partly.png";
    }

    // Load gambar dari file
    ImageIcon icon = new ImageIcon(pathGambar);
    lblIkon.setIcon(icon);
}



   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbKota = new javax.swing.JComboBox<>();
        btnCek = new javax.swing.JButton();
        btnSimpanFav = new javax.swing.JButton();
        TextField1 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblIkon = new javax.swing.JLabel();
        lblSuhu = new javax.swing.JLabel();
        lblKelembapan = new javax.swing.JLabel();
        lblAngin = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        btnSimpanFile = new javax.swing.JButton();
        btnMuatFile = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        btnClear = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel2.setText("Pilih Kota :");

        btnCek.setText("Cek Cuaca");
        btnCek.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekActionPerformed(evt);
            }
        });

        btnSimpanFav.setText("Simpan Favorit");
        btnSimpanFav.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanFavActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(86, 86, 86)
                .addComponent(jLabel2)
                .addGap(32, 32, 32)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbKota, 0, 218, Short.MAX_VALUE)
                    .addComponent(TextField1))
                .addGap(53, 53, 53)
                .addComponent(btnCek)
                .addGap(40, 40, 40)
                .addComponent(btnSimpanFav)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(btnCek)
                    .addComponent(btnSimpanFav)
                    .addComponent(TextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbKota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Aplikasi Cek Cuaca Sederhana");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel3.setText("Cuaca :");

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel4.setText("Suhu :");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel5.setText("Kelembapan :");

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabel6.setText("Kecepatan Angin :");

        lblIkon.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N

        lblSuhu.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N

        lblKelembapan.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N

        lblAngin.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N

        lblDeskripsi.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(32, 32, 32)
                        .addComponent(lblAngin))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(56, 56, 56)
                        .addComponent(lblKelembapan))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(38, 38, 38)
                        .addComponent(lblSuhu))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(92, 92, 92)
                        .addComponent(lblIkon)
                        .addGap(81, 81, 81)
                        .addComponent(lblDeskripsi)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(lblIkon)
                    .addComponent(lblDeskripsi))
                .addGap(39, 39, 39)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(lblSuhu))
                .addGap(37, 37, 37)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(lblKelembapan))
                .addGap(30, 30, 30)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(lblAngin))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        btnSimpanFile.setText("Simpan CSV");
        btnSimpanFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanFileActionPerformed(evt);
            }
        });

        btnMuatFile.setText("Muat Data");
        btnMuatFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatFileActionPerformed(evt);
            }
        });

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblRiwayat);

        btnClear.setText("Clear Hasil");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(232, 232, 232)
                .addComponent(btnSimpanFile)
                .addGap(6, 6, 6)
                .addComponent(btnMuatFile, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(202, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanFile)
                    .addComponent(btnMuatFile)
                    .addComponent(btnClear))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 476, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(34, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(313, 313, 313)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(31, 31, 31)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(59, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekActionPerformed
        cekCuaca();
    }//GEN-LAST:event_btnCekActionPerformed

    private void btnSimpanFavActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanFavActionPerformed
        simpanFavorit();
    }//GEN-LAST:event_btnSimpanFavActionPerformed

    private void btnSimpanFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanFileActionPerformed
        simpanCSV();
    }//GEN-LAST:event_btnSimpanFileActionPerformed

    private void btnMuatFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatFileActionPerformed
        muatCSV();
    }//GEN-LAST:event_btnMuatFileActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearHasil();
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhana.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhana.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhana.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhana.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AplikasiCekCuacaSederhana().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField TextField1;
    private javax.swing.JButton btnCek;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnMuatFile;
    private javax.swing.JButton btnSimpanFav;
    private javax.swing.JButton btnSimpanFile;
    private javax.swing.JComboBox<String> cbKota;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAngin;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblIkon;
    private javax.swing.JLabel lblKelembapan;
    private javax.swing.JLabel lblSuhu;
    private javax.swing.JTable tblRiwayat;
    // End of variables declaration//GEN-END:variables
}


