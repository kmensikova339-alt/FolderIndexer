import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.*;

public class Main {

    static int totalFiles = 0;
    static long totalSize = 0;

    static Map<String, List<String>> filesByHash = new HashMap<>();

    public static void scan(File file) {

        if (file.isFile()) {

            totalFiles++;
            totalSize += file.length();

            try {
                String hash = getHash(file);

                filesByHash
                        .computeIfAbsent(hash, k -> new ArrayList<>())
                        .add(file.getAbsolutePath());

            } catch (Exception e) {
                System.out.println("Ошибка: " + file.getAbsolutePath());
            }

            return;
        }

        File[] children = file.listFiles();

        if (children == null)
            return;

        for (File child : children) {
            scan(child);
        }
    }

    public static String getHash(File file) throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        FileInputStream fis =
                new FileInputStream(file);

        byte[] buffer = new byte[8192];
        int bytesRead;

        while ((bytesRead = fis.read(buffer)) != -1) {
            digest.update(buffer, 0, bytesRead);
        }

        fis.close();

        byte[] hashBytes = digest.digest();

        StringBuilder sb = new StringBuilder();

        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }

    public static void main(String[] args) {

        String path =
                "C:\\Users\\kmen\\OneDrive\\Desktop";

        File root = new File(path);

        if (!root.exists()) {
            System.out.println("Папка не найдена");
            return;
        }

        System.out.println("Сканирование началось...");
        System.out.println();

        long startTime = System.currentTimeMillis();

        scan(root);

        long endTime = System.currentTimeMillis();

        System.out.println("Сканирование завершено");
        System.out.println();

        System.out.println("Количество файлов: "
                + totalFiles);

        System.out.println("Общий размер: "
                + totalSize + " байт");

        System.out.println("Время работы: "
                + (endTime - startTime) + " мс");

        System.out.println();
        System.out.println("=== ДУБЛИКАТЫ ===");
        System.out.println();

        boolean found = false;

        for (Map.Entry<String, List<String>> entry
                : filesByHash.entrySet()) {

            if (entry.getValue().size() > 1) {

                found = true;

                System.out.println(
                        "Найдена группа дубликатов:");

                for (String filePath : entry.getValue()) {
                    System.out.println(filePath);
                }

                System.out.println();
            }
        }

        if (!found) {
            System.out.println("Дубликаты не найдены.");
        }
    }
}