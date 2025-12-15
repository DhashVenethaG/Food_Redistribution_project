package model;

import java.util.Date;

public class Donation {
    private int id;
    private int donorId;
    private String foodItem;
    private int quantity;
    private Date date;

    public Donation(int id, int donorId, String foodItem, int quantity, Date date) {
        this.id = id;
        this.donorId = donorId;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.date = date;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }
    public String getFoodItem() { return foodItem; }
    public void setFoodItem(String foodItem) { this.foodItem = foodItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}
