public class Product {
    private String name;
    private String description;
    private final String ID;
    private double cost;

    // Constructor
    public Product(String name, String description, String ID, double cost) {
        this.name = name.trim();
        this.description = description.trim();
        this.ID = ID.trim();
        this.cost = cost;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getID() {
        return ID;
    }

    public double getCost() {
        return cost;
    }

    // Setters (ID cannot be changed)
    public void setName(String name) {
        this.name = name.trim();
    }

    public void setDescription(String description) {
        this.description = description.trim();
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    // Utility method to pad string to fixed length
    private String pad(String s, int len) {
        if (s.length() > len) {
            return s.substring(0, len);
        }
        return String.format("%-" + len + "s", s);
    }

    // Utility method to return formatted record for random access file
    public String toRecord() {
        return pad(name, 35) + pad(description, 75) + pad(ID, 6) + pad(String.format("%.2f", cost), 10);
    }

    // Utility method to create Product from record string
    public static Product fromRecord(String record) {
        if (record.length() != 126) {
            throw new IllegalArgumentException("Invalid record length");
        }
        String name = record.substring(0, 35).trim();
        String description = record.substring(35, 110).trim();
        String ID = record.substring(110, 116).trim();
        String costStr = record.substring(116, 126).trim();
        double cost = Double.parseDouble(costStr);
        return new Product(name, description, ID, cost);
    }

    @Override
    public String toString() {
        return "Product{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", ID='" + ID + '\'' +
                ", cost=" + cost +
                '}';
    }
}
