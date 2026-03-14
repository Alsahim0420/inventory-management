package inventario.model;

import java.util.Date;

public class Purchase {
    private int id;
    private int vendorId;
    private Date purchaseDate;
    private String description;

    public Purchase() {
    }

    public Purchase(int id, int vendorId, Date purchaseDate, String description) {
        this.id = id;
        this.vendorId = vendorId;
        this.purchaseDate = purchaseDate;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }
    public Date getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
