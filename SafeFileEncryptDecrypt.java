package project;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;

public class SafeFileEncryptDecrypt {

    static final String HEADER = "SAFEFILE";

    // Generate AES key
    public static SecretKey getKey(String password) throws Exception {
        byte[] key = password.getBytes("UTF-8");
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        key = sha.digest(key);
        key = Arrays.copyOf(key, 16);
        return new SecretKeySpec(key, "AES");
    }

    // Encrypt single file
    public static void encryptFile(File file, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);

        FileInputStream fis = new FileInputStream(file);
        byte[] data = fis.readAllBytes();
        fis.close();

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bos.write(HEADER.getBytes());
        bos.write(data);

        byte[] encrypted = cipher.doFinal(bos.toByteArray());

        FileOutputStream fos = new FileOutputStream(file);
        fos.write(encrypted);
        fos.close();
    }

    // Decrypt single file
    public static void decryptFile(File file, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);

        FileInputStream fis = new FileInputStream(file);
        byte[] data = fis.readAllBytes();
        fis.close();

        byte[] decrypted = cipher.doFinal(data);

        String check = new String(decrypted).substring(0, HEADER.length());
        if (!check.equals(HEADER)) {
            System.out.println("❌ Wrong password for: " + file.getName());
            return;
        }

        byte[] original = Arrays.copyOfRange(decrypted, HEADER.length(), decrypted.length);

        FileOutputStream fos = new FileOutputStream(file);
        fos.write(original);
        fos.close();
    }

    // Process folder
    public static void processFolder(File folder, SecretKey key, boolean encrypt) {
        for (File file : folder.listFiles()) {
            if (file.isDirectory()) {  
                processFolder(file, key, encrypt); // recursive
            } else {
                try {
                    if (encrypt) {
                        encryptFile(file, key);
                        System.out.println("🔐 Encrypted: " + file.getName());
                    } else {
                        decryptFile(file, key);
                        System.out.println("🔓 Decrypted: " + file.getName());
                    }
                } catch (Exception e) {
                    System.out.println("❌ Error: " + file.getName());
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("1. Encrypt Folder");
            System.out.println("2. Decrypt Folder");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter folder path: ");
            String path = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            File folder = new File(path);
            if (!folder.exists() || !folder.isDirectory()) {
                System.out.println("❌ Invalid folder!");
                return;
            }

            SecretKey key = getKey(password);

            if (choice == 1) {
                processFolder(folder, key, true);
                System.out.println("✅ Folder Encrypted");
            } else if (choice == 2) {
                processFolder(folder, key, false);
                System.out.println("✅ Folder Decrypted");
            } else {
                System.out.println("Invalid choice");
            }

        } catch (Exception e) {
            System.out.println("❌ Error occurred");
        }

        sc.close();
    }
}