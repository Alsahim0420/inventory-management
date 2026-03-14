package inventario.model;

/**
 * Represents a product row for display in the table (with joined names).
 */
public class ProductRow {
    private int id;
    private String serialNumber;
    private String productTypeName;
    private String categoryName;
    private String vendorName;
    private String statusType;

    public ProductRow(int id, String serialNumber, String productTypeName, String categoryName, String vendorName, String statusType) {
        this.id = id;
        this.serialNumber = serialNumber;
        this.productTypeName = productTypeName;
        this.categoryName = categoryName;
        this.vendorName = vendorName;
        this.statusType = statusType;
    }

    public int getId() { return id; }
    public String getSerialNumber() { return serialNumber; }
    public String getProductTypeName() { return productTypeName; }
    public String getCategoryName() { return categoryName; }
    public String getVendorName() { return vendorName; }
    public String getStatusType() { return statusType; }
}
