package data_assignment2;
//Bu classın amacı, oluşan depremlerin bilgilerini tutan Earthquake objelerini oluşturmaktır.Sadece verileri tutar herhangi bir işlem yapmaz
public class Earthquake {
    private int id;// Depremin id numarası
    private int time;// Depremin gerçekleştiği zaman
    private String place;// Depremin gerçekleştiği yer
    private double latitude;// Depremin enlem bilgisi
    private double longitude;// Depremin boylam bilgisi
    private double depth;// Depremin derinlik bilgisi
    private double magnitude;// Depremin şiddeti
    // Earthquake objesini initialize etmek için default constructor.
    public Earthquake(){}
    //Parametreli constructor verileri girilen değerlerle günceller.
    public Earthquake(int id, int time, String place, double latitude, double longitude, double depth, double magnitude) {
        this.id = id;
        this.time = time;
        this.place = place;
        this.latitude = latitude;
        this.longitude = longitude;
        this.depth = depth;
        this.magnitude = magnitude;
    }
    // Setter ve getter methodları
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getTime() {
        return time;
    }
    public void setTime(int time) {
        this.time = time;
    }
    public String getPlace() {
        return place;
    }
    public void setPlace(String place) {
        this.place = place;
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
    public double getDepth() {
        return depth;
    }
    public void setDepth(double depth) {
        this.depth = depth;
    }
    public double getMagnitude() {
        return magnitude;
    }
    public void setMagnitude(double magnitude) {
        this.magnitude = magnitude;
    }
}
