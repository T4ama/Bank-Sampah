package model;

public class Wilayah {
    private int idWilayah;
    private String provinsi;
    private String kota;
    private String kecamatan;
    private String kelurahan;

    public Wilayah(int idWilayah, String provinsi, String kota, String kecamatan, String kelurahan) {
        this.idWilayah = idWilayah;
        this.provinsi = provinsi;
        this.kota = kota;
        this.kecamatan = kecamatan;
        this.kelurahan = kelurahan;
    }

    public int getIdWilayah() {
        return idWilayah;
    }
    public String getProvinsi() {
        return provinsi;
    }
    public String getKota() {
        return kota;
    }
    public String getKecamatan() {
        return kecamatan;
    }
    public String getKelurahan() {
        return kelurahan;
    }

    public boolean sama(String prov, String kt, String kec, String kel) {
        return provinsi.equalsIgnoreCase(prov) && kota.equalsIgnoreCase(kt)
                && kecamatan.equalsIgnoreCase(kec) && kelurahan.equalsIgnoreCase(kel);
    }

    public boolean samaDengan(Wilayah lain) {
        if (lain == null) return false;
        return sama(lain.provinsi, lain.kota, lain.kecamatan, lain.kelurahan);
    }

    @Override
    public String toString() {
        return kelurahan + ", Kec. " + kecamatan + ", " + kota + ", Prov. " + provinsi;
    }
}
