package project;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class SafeFileGui extends JFrame {

    private JTextField folderField;
    private JPasswordField passwordField;
    private JTextArea logArea;
    private JProgressBar progressBar;

    public SafeFileGui() {
        setTitle("Safe File Encryptor 🔐");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        add(mainPanel);

        // ===== Title =====
        JLabel title = new JLabel("🔐 Safe File Encryptor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(title);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // ===== Folder =====
        JPanel folderPanel = new JPanel(new BorderLayout(10, 10));
        folderPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        folderField = new JTextField();
        JButton browseBtn = new JButton("Browse");

        folderPanel.add(new JLabel("Folder:"), BorderLayout.WEST);
        folderPanel.add(folderField, BorderLayout.CENTER);
        folderPanel.add(browseBtn, BorderLayout.EAST);

        mainPanel.add(folderPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // ===== Password =====
        JPanel passPanel = new JPanel(new BorderLayout(10, 10));
        passPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        passwordField = new JPasswordField();

        passPanel.add(new JLabel("Password:"), BorderLayout.WEST);
        passPanel.add(passwordField, BorderLayout.CENTER);

        mainPanel.add(passPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // ===== Buttons =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));

        JButton encryptBtn = new JButton("Encrypt 🔐");
        JButton decryptBtn = new JButton("Decrypt 🔓");

        encryptBtn.setPreferredSize(new Dimension(140, 40));
        decryptBtn.setPreferredSize(new Dimension(140, 40));

        buttonPanel.add(encryptBtn);
        buttonPanel.add(decryptBtn);

        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // ===== Progress Bar =====
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        mainPanel.add(progressBar);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // ===== Log Area =====
        logArea = new JTextArea(8, 40);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(logArea);

        mainPanel.add(scrollPane);

        // ===== Actions =====
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                folderField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        encryptBtn.addActionListener(e -> process(true));
        decryptBtn.addActionListener(e -> process(false));
    }

    private void process(boolean encrypt) {
        String path = folderField.getText();
        String password = new String(passwordField.getPassword());

        if (path.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields!");
            return;
        }

        File folder = new File(path);
        if (!folder.exists() || !folder.isDirectory()) {
            JOptionPane.showMessageDialog(this, "Invalid folder!");
            return;
        }

        new Thread(() -> {
            try {
                logArea.setText("");
                var key = SafeFileEncryptDecrypt.getKey(password);

                int total = countFiles(folder);
                int processed = processRecursive(folder, key, encrypt, 0, total);

                log("✅ Done!");

            } catch (Exception e) {
                log("❌ Error occurred");
            }
        }).start();
    }

    private int processRecursive(File file, javax.crypto.SecretKey key, boolean encrypt, int processed, int total) {
        if (file.isDirectory()) {
            for (File f : file.listFiles()) {
                processed = processRecursive(f, key, encrypt, processed, total);
            }
        } else {
            try {
                if (encrypt) {
                    SafeFileEncryptDecrypt.encryptFile(file, key);
                    log("🔐 " + file.getName());
                } else {
                    SafeFileEncryptDecrypt.decryptFile(file, key);
                    log("🔓 " + file.getName());
                }
            } catch (Exception e) {
                log("❌ " + file.getName());
            }

            processed++;
            int progress = (int) ((processed * 100.0) / total);
            progressBar.setValue(progress);
        }
        return processed;
    }

    private int countFiles(File folder) {
        int count = 0;
        for (File file : folder.listFiles()) {
            if (file.isDirectory()) count += countFiles(file);
            else count++;
        }
        return count;
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> logArea.append(msg + "\n"));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

            UIManager.put("control", new Color(50, 50, 50));
            UIManager.put("nimbusBase", new Color(18, 18, 18));
            UIManager.put("nimbusLightBackground", new Color(30, 30, 30));
            UIManager.put("text", new Color(230, 230, 230));

        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new SafeFileGui().setVisible(true));
    }
}