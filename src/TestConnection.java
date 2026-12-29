public class TestConnection {
    public static void main(String[] args) {

        DatabaseManager.createTable();
        ProductDAO dao = new ProductDAO();

        if (dao.getAllProducts().size() <= 1) {   // only your test bread so far
            dao.addProduct(new Product(0, "Milk", 60, 3));
            dao.addProduct(new Product(0, "Sugar", 120, 15));
            dao.addProduct(new Product(0, "Soap", 45, 4));
            dao.addProduct(new Product(0, "Rice", 150, 30));
        }

        for (Product p : dao.getAllProducts()) {
            System.out.println(p.getId() + "  " + p.getName() + "  "
                    + p.getPrice() + "  " + p.getStockQuantity());
        }
        System.out.println(dao.getProductById(3).getName());
    }
}