public class KurikulumGraph {
    private MataKuliah head;
    private MataKuliah tail;
    private int totalMK;

    public KurikulumGraph() {
        head = null;
        tail = null;
        totalMK = 0;
    }

    public void tambahMataKuliah(String kode, String nama, int sks, int semester, String penawaran) {
        MataKuliah mk = new MataKuliah(kode, nama, sks, semester, penawaran);
        if (head == null) {
            head = tail = mk;
        } else {
            tail.next = mk;
            tail = mk;
        }
        totalMK++;
    }

    public int getTotalMK() {
        return totalMK;
    }

    public MataKuliah cariMK(String kode) {
        MataKuliah current = head;
        while (current != null) {
            if (current.kode.equalsIgnoreCase(kode)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public void tambahPrasyarat(String kodePrasyarat, String kodeTujuan) {
        MataKuliah mkTujuan = cariMK(kodeTujuan);
        if (mkTujuan != null) {
            mkTujuan.prasyaratLangsung.add(kodePrasyarat);
        }
    }

    public MataKuliah getHead() {
        return head;
    }

    // Cek apakah semua MK wajib (selain SKR) sudah lulus
    public boolean semuaMKWajibLulus(StringList daftarLulus) {
        MataKuliah current = head;
        while (current != null) {
            if (!current.kode.equalsIgnoreCase("SKR")) {
                if (!daftarLulus.contains(current.kode)) {
                    return false;
                }
            }
            current = current.next;
        }
        return true;
    }

    // Penelusuran DFS mundur untuk mengumpulkan semua prasyarat (langsung & berantai) yang belum lulus
    public void kumpulkanPrasyaratBelumLulus(String kodeMK, StringList daftarLulus, StringList hasilBelumLulus) {
        MataKuliah mk = cariMK(kodeMK);
        if (mk == null) return;

        StringList.Node prasyaratNode = mk.prasyaratLangsung.getHead();
        while (prasyaratNode != null) {
            String kodePrasyarat = prasyaratNode.data;
            // Telusuri ke atas terlebih dahulu agar urutan sesuai alur semester (misal SO dulu baru IMK)
            kumpulkanPrasyaratBelumLulus(kodePrasyarat, daftarLulus, hasilBelumLulus);

            if (!daftarLulus.contains(kodePrasyarat)) {
                hasilBelumLulus.add(kodePrasyarat);
            }
            prasyaratNode = prasyaratNode.next;
        }
    }
}