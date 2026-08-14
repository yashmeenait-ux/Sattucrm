package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    // Sample-pack 30g unit price
    private Double price30g;

    // Normal product prices
    private Double price250g;
    private Double price500g;
    private Double price1000g;

    private String imageUrl;

    private String description;

    public Product() {
    }

    public Product(
            String name,
            Double price30g,
            Double price250g,
            Double price500g,
            Double price1000g,
            String imageUrl,
            String description) {

        this.name = name;
        this.price30g = price30g;
        this.price250g = price250g;
        this.price500g = price500g;
        this.price1000g = price1000g;
        this.imageUrl = imageUrl;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice30g() {
        return price30g;
    }

    public void setPrice30g(Double price30g) {
        this.price30g = price30g;
    }

    public Double getPrice250g() {
        return price250g;
    }

    public void setPrice250g(Double price250g) {
        this.price250g = price250g;
    }

    public Double getPrice500g() {
        return price500g;
    }

    public void setPrice500g(Double price500g) {
        this.price500g = price500g;
    }

    public Double getPrice1000g() {
        return price1000g;
    }

    public void setPrice1000g(Double price1000g) {
        this.price1000g = price1000g;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}