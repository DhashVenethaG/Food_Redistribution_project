package model;

import java.util.Date;

public class Request {
    private int id;
    private int requesterId;
    private String foodItem;
    private int quantity;
    private Date date;
    private String status;

    public Request(int id, int requesterId, String foodItem, int quantity, Date date, String status) {
        this.id = id;
        this.requesterId = requesterId;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }
    public String getFoodItem() { return foodItem; }
    public void setFoodItem(String foodItem) { this.foodItem = foodItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
