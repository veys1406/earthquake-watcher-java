package data_assignment2;
//Bu classın amacı, oluşturulan watcherların bilgilerini tutan Watcher objelerini oluşturmaktır.Sadece verileri tutar herhangi bir işlem yapmaz
public class Watcher {
    private String name;//Watcherin isim bilgisi
    private double latitude;// Watcherin enlem bilgisi
    private double longitude;// Watcherin boylam bilgisi
    // Watcher objesini initialize etmek için default constructor.
    public Watcher(){}
    //Parametreli constructor verileri girilen değerlerle günceller.
    public Watcher(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    // Setter ve getter methodları
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public double getLatitude() {
        return latitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
