public class MataKuliah {
    public String kode;
    public String nama;
    public int sks;
    public int semester;
    public String penawaran; // Ganjil, Genap, Keduanya
    public StringList prasyaratLangsung;
    public MataKuliah next; // Pointer untuk Linked List di dalam Graph

    public MataKuliah(String kode, String nama, int sks, int semester, String penawaran) {
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.semester = semester;
        this.penawaran = penawaran;
        this.prasyaratLangsung = new StringList();
        this.next = null;
    }
}