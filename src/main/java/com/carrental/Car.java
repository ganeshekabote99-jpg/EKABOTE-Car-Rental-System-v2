package com.carrental;

import jakarta.persistence.*;

@Entity
@Table(name = "cars", uniqueConstraints = @UniqueConstraint(columnNames = {"company", "model"}))
public class Car {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String company;
    @Column(nullable = false) private String model;
    @Column(nullable = false) private String category;
    @Column(length = 1000) private String image;
    @Column(nullable = false) private long dailyPrice;

    public Long getId() { return id; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public long getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(long dailyPrice) { this.dailyPrice = dailyPrice; }
    public String getFullName() { return company + " " + model; }
}