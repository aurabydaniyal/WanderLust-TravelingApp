package com.example.visionlensai;

public class Booking {
    public int id;
    public String bookingNumber;
    public String userEmail;
    public String userName;
    public int placeId;
    public String placeTitle;
    public String cityArea;
    public String travelDate;
    public int seats;
    public double pricePerSeat;
    public double totalPrice;
    public String status;
    public String notes;
    public String createdAt;

    public Booking() {
    }

    public Booking(int id, String bookingNumber, String userEmail, String userName,
                   int placeId, String placeTitle, String cityArea, String travelDate,
                   int seats, double pricePerSeat, double totalPrice, String status,
                   String notes, String createdAt) {
        this.id = id;
        this.bookingNumber = bookingNumber;
        this.userEmail = userEmail;
        this.userName = userName;
        this.placeId = placeId;
        this.placeTitle = placeTitle;
        this.cityArea = cityArea;
        this.travelDate = travelDate;
        this.seats = seats;
        this.pricePerSeat = pricePerSeat;
        this.totalPrice = totalPrice;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
    }
}
