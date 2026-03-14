package inventario.model;

public class Product {
    private int id;
    private String serialNumber;
    private int productTypeId;
    private int categoryId;
    private int vendorId;
    private int purchaseId;
    private String statusType;

    public Product() {
    }

    public Product(int id, String serialNumber, int productTypeId, int categoryId, int vendorId, int purchaseId, String statusType) {
        this.id = id;
        this.serialNumber = serialNumber;
        this.productTypeId = productTypeId;
        this.categoryId = categoryId;
        this.vendorId = vendorId;
        this.purchaseId = purchaseId;
        this.statusType = statusType;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public int getProductTypeId() { return productTypeId; }
    public void setProductTypeId(int productTypeId) { this.productTypeId = productTypeId; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }
    public int getPurchaseId() { return purchaseId; }
    public void setPurchaseId(int purchaseId) { this.purchaseId = purchaseId; }
    public String getStatusType() { return statusType; }
    public void setStatusType(String statusType) { this.statusType = statusType; }
}
