import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

public class HashIntegrityChecker extends JFrame {

    private JTextField txtFile;
    private JTextField txtFileAsli;
    private JTextField txtFileModif;

    private JTextArea txtHasilHash;
    private JLabel lblHasil;

    public HashIntegrityChecker() {

        setTitle("Aplikasi Pengecekan Integritas File");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "APLIKASI PENGECEKAN INTEGRITAS FILE",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setOpaque(true);
        title.setBackground(new Color(52, 73, 94));
        title.setForeground(Color.WHITE);

        add(title, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // ===============================
        // GENERATE HASH
        // ===============================

        JPanel panelHash = new JPanel();
        panelHash.setBorder(
                BorderFactory.createTitledBorder("Generate Hash File"));

        txtFile = new JTextField(40);

        JButton btnBrowse = new JButton("Browse File");
        JButton btnGenerate = new JButton("Generate MD5 & SHA-256");

        panelHash.add(txtFile);
        panelHash.add(btnBrowse);
        panelHash.add(btnGenerate);

        txtHasilHash = new JTextArea(10, 60);
        txtHasilHash.setEditable(false);

        JScrollPane scrollHash =
                new JScrollPane(txtHasilHash);

        // ===============================
        // PERBANDINGAN FILE
        // ===============================

        JPanel panelCompare = new JPanel();
        panelCompare.setLayout(new GridLayout(4, 3, 10, 10));
        panelCompare.setBorder(
                BorderFactory.createTitledBorder(
                        "Perbandingan Integritas File"));

        txtFileAsli = new JTextField();
        txtFileModif = new JTextField();

        JButton btnAsli = new JButton("Browse File Asli");
        JButton btnModif = new JButton("Browse File Modifikasi");

        JButton btnBandingkan = new JButton("Bandingkan");

        panelCompare.add(new JLabel("File Asli"));
        panelCompare.add(txtFileAsli);
        panelCompare.add(btnAsli);

        panelCompare.add(new JLabel("File Modifikasi"));
        panelCompare.add(txtFileModif);
        panelCompare.add(btnModif);

        panelCompare.add(new JLabel(""));
        panelCompare.add(btnBandingkan);
        panelCompare.add(new JLabel(""));

        lblHasil = new JLabel(
                "Belum Ada Perbandingan",
                SwingConstants.CENTER);

        lblHasil.setFont(
                new Font("Arial", Font.BOLD, 18));

        // ===============================
        // EVENT
        // ===============================

        btnBrowse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();

            if (fc.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                txtFile.setText(
                        fc.getSelectedFile().getAbsolutePath());
            }
        });

        btnGenerate.addActionListener(e -> {

            try {

                String path = txtFile.getText();

                String md5 = generateHash(path, "MD5");
                String sha = generateHash(path, "SHA-256");

                txtHasilHash.setText(
                        "===== HASH FILE =====\n\n" +
                                "MD5:\n" +
                                md5 +
                                "\n\nSHA-256:\n" +
                                sha);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage());

            }

        });

        btnAsli.addActionListener(e -> {

            JFileChooser fc = new JFileChooser();

            if (fc.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                txtFileAsli.setText(
                        fc.getSelectedFile().getAbsolutePath());
            }

        });

        btnModif.addActionListener(e -> {

            JFileChooser fc = new JFileChooser();

            if (fc.showOpenDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                txtFileModif.setText(
                        fc.getSelectedFile().getAbsolutePath());
            }

        });

        btnBandingkan.addActionListener(e -> {

            try {

                String md5Asli =
                        generateHash(txtFileAsli.getText(), "MD5");

                String md5Modif =
                        generateHash(txtFileModif.getText(), "MD5");

                String shaAsli =
                        generateHash(txtFileAsli.getText(), "SHA-256");

                String shaModif =
                        generateHash(txtFileModif.getText(), "SHA-256");

                if (md5Asli.equals(md5Modif)
                        && shaAsli.equals(shaModif)) {

                    lblHasil.setForeground(
                            new Color(0, 128, 0));

                    lblHasil.setText(
                            "✓ FILE SAMA (INTEGRITAS TERJAGA)");

                } else {

                    lblHasil.setForeground(Color.RED);

                    lblHasil.setText(
                            "✗ FILE BERBEDA (TELAH DIMODIFIKASI)");
                }

                txtHasilHash.setText(
                        "===== FILE ASLI =====\n\n" +
                                "MD5 : " + md5Asli +
                                "\n\nSHA-256 : " + shaAsli +

                                "\n\n\n===== FILE MODIFIKASI =====\n\n" +
                                "MD5 : " + md5Modif +
                                "\n\nSHA-256 : " + shaModif);

            }

            catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage());

            }

        });

        mainPanel.add(panelHash);
        mainPanel.add(scrollHash);
        mainPanel.add(panelCompare);
        mainPanel.add(lblHasil);

        add(mainPanel, BorderLayout.CENTER);
    }

    private String generateHash(
            String filePath,
            String algorithm)
            throws Exception {

        MessageDigest md =
                MessageDigest.getInstance(algorithm);

        FileInputStream fis =
                new FileInputStream(new File(filePath));

        byte[] buffer = new byte[1024];
        int read;

        while ((read = fis.read(buffer)) != -1) {

            md.update(buffer, 0, read);

        }

        fis.close();

        byte[] hashBytes = md.digest();

        StringBuilder sb =
                new StringBuilder();

        for (byte b : hashBytes) {

            sb.append(
                    String.format("%02x", b));

        }

        return sb.toString();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new HashIntegrityChecker()
                    .setVisible(true);

        });

    }
}