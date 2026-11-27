import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        KurikulumGraph graph = new KurikulumGraph();
        Scanner input = new Scanner(System.in);

        // 1. Memuat data master kurikulum dan prasyarat
        loadMataKuliah("matakuliah.csv", graph);
        loadPrasyarat("prasyarat.csv", graph);

        System.out.println("=== SISTEM REKOMENDASI MATA KULIAH ===");
        System.out.println("Total Mata Kuliah Wajib Terdaftar: " + graph.getTotalMK() + " MK");
        System.out.println("\nPilih file data mahasiswa:");
        System.out.println("1. mhs_01.txt");
        System.out.println("2. mhs_02.txt");
        System.out.println("3. mhs_03.txt");
        System.out.print("Masukkan pilihan (1-3) atau ketik nama file (misal mhs_01.txt): ");

        String pilihan = input.nextLine().trim();
        String fileMhs;

        switch (pilihan) {
            case "1":
                fileMhs = "mhs_01.txt";
                break;
            case "2":
                fileMhs = "mhs_02.txt";
                break;
            case "3":
                fileMhs = "mhs_03.txt";
                break;
            default:
                fileMhs = pilihan;
                break;
        }

        String semesterBerikutnya = "";
        StringList daftarLulus = new StringList();

        // 2. Membaca file mhs_xx.txt
        try (BufferedReader br = new BufferedReader(new FileReader(fileMhs))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("semester_berikutnya=")) {
                    semesterBerikutnya = line.split("=")[1].trim();
                } else if (line.startsWith("lulus=")) {
                    String dataLulus = line.substring("lulus=".length()).trim();
                    if (!dataLulus.isEmpty()) {
                        String[] arrLulus = dataLulus.split(",");
                        for (String kode : arrLulus) {
                            daftarLulus.add(kode.trim());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error: Gagal membaca file '" + fileMhs + "' (" + e.getMessage() + ")");
            input.close();
            return;
        }

        // 3. Menampilkan hasil rekomendasi
        System.out.println("\nMemproses file: " + fileMhs + " (Semester Berikutnya: " + semesterBerikutnya + ")");
        tampilkanRekomendasi(graph, semesterBerikutnya, daftarLulus);
        input.close();
    }

    private static void loadMataKuliah(String filePath, KurikulumGraph graph) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";");
                String kode = parts[0].trim();
                String nama = parts[1].trim();
                int sks = Integer.parseInt(parts[2].trim());
                int semester = Integer.parseInt(parts[3].trim());
                String penawaran = parts[4].trim();

                graph.tambahMataKuliah(kode, nama, sks, semester, penawaran);
            }
        } catch (IOException e) {
            System.out.println("Error membaca " + filePath + ": " + e.getMessage());
        }
    }

    private static void loadPrasyarat(String filePath, KurikulumGraph graph) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";");
                String prasyarat = parts[0].trim();
                String matakuliah = parts[1].trim();

                graph.tambahPrasyarat(prasyarat, matakuliah);
            }
        } catch (IOException e) {
            System.out.println("Error membaca " + filePath + ": " + e.getMessage());
        }
    }

    private static void tampilkanRekomendasi(KurikulumGraph graph, String semesterBerikutnya, StringList daftarLulus) {
        System.out.println("\nDaftar MK yang bisa diambil:");
        int nomor = 1;
        boolean adaYangBisaDiambil = false;

        // Menampilkan daftar MK yang memenuhi syarat
        MataKuliah current = graph.getHead();
        while (current != null) {
            boolean sudahLulus = daftarLulus.contains(current.kode);
            boolean sesuaiSemester = current.penawaran.equalsIgnoreCase(semesterBerikutnya)
                    || current.penawaran.equalsIgnoreCase("Keduanya");

            if (!sudahLulus && sesuaiSemester) {
                if (current.kode.equalsIgnoreCase("SKR")) {
                    if (graph.semuaMKWajibLulus(daftarLulus)) {
                        System.out.printf("%d. %-6s %-42s %d SKS\n", nomor++, current.kode, current.nama, current.sks);
                        adaYangBisaDiambil = true;
                    }
                } else {
                    StringList prasyaratKurang = new StringList();
                    graph.kumpulkanPrasyaratBelumLulus(current.kode, daftarLulus, prasyaratKurang);
                    if (prasyaratKurang.size() == 0) {
                        System.out.printf("%d. %-6s %-42s %d SKS\n", nomor++, current.kode, current.nama, current.sks);
                        adaYangBisaDiambil = true;
                    }
                }
            }
            current = current.next;
        }

        if (!adaYangBisaDiambil) {
            System.out.println("- Tidak ada mata kuliah yang dapat diambil.");
        }

        System.out.println("\nDaftar MK yang belum bisa diambil semester depan:");
        boolean adaYangBelumBisa = false;

        // Menampilkan daftar MK yang belum memenuhi prasyarat beserta alasannya
        current = graph.getHead();
        while (current != null) {
            boolean sudahLulus = daftarLulus.contains(current.kode);
            boolean sesuaiSemester = current.penawaran.equalsIgnoreCase(semesterBerikutnya)
                    || current.penawaran.equalsIgnoreCase("Keduanya");

            if (!sudahLulus && sesuaiSemester) {
                if (current.kode.equalsIgnoreCase("SKR")) {
                    if (!graph.semuaMKWajibLulus(daftarLulus)) {
                        System.out.println("SKR: belum lulus semua MK wajib");
                        adaYangBelumBisa = true;
                    }
                } else {
                    StringList prasyaratKurang = new StringList();
                    graph.kumpulkanPrasyaratBelumLulus(current.kode, daftarLulus, prasyaratKurang);
                    if (prasyaratKurang.size() > 0) {
                        System.out.print(current.kode + ": belum lulus ");
                        StringList.Node node = prasyaratKurang.getHead();
                        while (node != null) {
                            System.out.print(node.data);
                            if (node.next != null) {
                                System.out.print(", ");
                            }
                            node = node.next;
                        }
                        System.out.println();
                        adaYangBelumBisa = true;
                    }
                }
            }
            current = current.next;
        }

        if (!adaYangBelumBisa) {
            System.out.println("- Semua mata kuliah yang ditawarkan semester depan sudah memenuhi prasyarat.");
        }
    }
}