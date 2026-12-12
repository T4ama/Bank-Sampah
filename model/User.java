package model;

public abstract class User {
    private int idUser;
    private String nama;
    private Wilayah wilayah;
    private String username;
    private String password;
    private boolean sedangLogin;

    protected User(int idUser, String nama, Wilayah wilayah, String username, String password) {
        this.idUser = idUser;
        this.nama = nama;
        this.wilayah = wilayah;
        this.username = username;
        this.password = password;
    }

    public int getIdUser() {
        return idUser; 
    }
    public String getNama() {
        return nama; 
    }
    public Wilayah getWilayah() {
        return wilayah; 
    }
    public String getUsername() {
        return username; 
    }
    public boolean isSedangLogin() {
        return sedangLogin; 
    }

    public boolean cekKredensial(String user, String pass) {
        return username.equalsIgnoreCase(user) && password.equals(pass);
    }

    public void login() {
        sedangLogin = true;
    }

    public void logout() {
        sedangLogin = false;
    }

    public abstract String getLokasiLengkap();
    public abstract String tampilkanDashboard();
    public abstract String getPeran();

    @Override
    public String toString() {
        return nama + " (" + username + ")";
    }
}
