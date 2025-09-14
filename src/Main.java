import java.util.*;

public class Main {
    // Lớp chứa thông tin sản phẩm
    static class Product {
        private int id;
        private String name;
        private String category;
        private double price;
        private String description;
        private int stock;

        public Product(int id, String name, String category, double price, String description, int stock) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.description = description;
            this.stock = stock;
        }

        // Getters / Setters
        public int getId() { return id; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public String getDescription() { return description; }
        public int getStock() { return stock; }

        public void setName(String name) { this.name = name; }
        public void setCategory(String category) { this.category = category; }
        public void setPrice(double price) { this.price = price; }
        public void setDescription(String description) { this.description = description; }
        public void setStock(int stock) { this.stock = stock; }

        @Override
        public String toString() {
            return String.format("ID:%d | %s | Loại:%s | Giá: %.2f | SL:%d | Mô tả:%s",
                    id, name, category, price, stock, description);
        }
    }

    // Quản lý danh sách sản phẩm và các chức năng
    static class ProductManager {
        private List<Product> products = new ArrayList<>();
        private int nextId = 1;

        public ProductManager() {
            seedSampleProducts();
        }

        // Thêm một vài sản phẩm mẫu để chạy thử
        private void seedSampleProducts() {
            addProduct("Bút bi", "Văn phòng", 3.5, "Bút bi mực đen", 100);
            addProduct("Vở 100 trang", "Văn phòng", 12.0, "Vở kẻ ngang", 50);
            addProduct("Chuột không dây", "Điện tử", 250.0, "Chuột wireless", 20);
            addProduct("Tai nghe", "Điện tử", 550.0, "Tai nghe on-ear", 10);
            addProduct("Cà phê 1kg", "Thực phẩm", 150.0, "Cà phê rang xay", 30);
        }

        public void addProduct(String name, String category, double price, String desc, int stock) {
            products.add(new Product(nextId++, name, category, price, desc, stock));
        }

        public Product findById(int id) {
            for (Product p : products) if (p.getId() == id) return p;
            return null;
        }

        public List<Product> getAll() {
            return products;
        }

        // 1) Cập nhật thông tin sản phẩm
        public boolean updateProduct(int id, String name, String category, Double price, String desc, Integer stock) {
            Product p = findById(id);
            if (p == null) return false;
            if (name != null) p.setName(name);
            if (category != null) p.setCategory(category);
            if (price != null) p.setPrice(price);
            if (desc != null) p.setDescription(desc);
            if (stock != null) p.setStock(stock);
            return true;
        }

        // 2) Hiển thị danh sách theo giá (asc/desc)
        public List<Product> listByPrice(boolean ascending) {
            List<Product> copy = new ArrayList<>(products);
            copy.sort(Comparator.comparingDouble(Product::getPrice));
            if (!ascending) Collections.reverse(copy);
            return copy;
        }

        // 2b) Hiển thị theo danh mục (nhóm)
        public Map<String, List<Product>> listByCategory() {
            Map<String, List<Product>> map = new HashMap<>();
            for (Product p : products) {
                map.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
            }
            return map;
        }

        // 3) Tính tổng giá trị hàng tồn kho cho từng danh mục
        public Map<String, Double> inventoryValueByCategory() {
            Map<String, Double> map = new HashMap<>();
            for (Product p : products) {
                double value = p.getPrice() * p.getStock();
                map.merge(p.getCategory(), value, Double::sum);
            }
            return map;
        }

        // 4) Giảm giá: theo sản phẩm hoặc theo danh mục
        public boolean applyDiscountToProduct(int id, double percent) {
            Product p = findById(id);
            if (p == null) return false;
            if (percent < 0 || percent > 100) return false;
            double newPrice = p.getPrice() * (1 - percent / 100.0);
            p.setPrice(Math.round(newPrice * 100.0) / 100.0); // làm tròn 2 chữ số
            return true;
        }

        public boolean applyDiscountToCategory(String category, double percent) {
            boolean found = false;
            for (Product p : products) {
                if (p.getCategory().equalsIgnoreCase(category)) {
                    double newPrice = p.getPrice() * (1 - percent / 100.0);
                    p.setPrice(Math.round(newPrice * 100.0) / 100.0);
                    found = true;
                }
            }
            return found;
        }

        // 5) Đặt hàng: chọn id và số lượng, tính tổng tiền và trừ kho
        public double placeOrder(int id, int quantity) throws IllegalArgumentException {
            Product p = findById(id);
            if (p == null) throw new IllegalArgumentException("Sản phẩm không tồn tại.");
            if (quantity <= 0) throw new IllegalArgumentException("Số lượng phải > 0.");
            if (quantity > p.getStock()) throw new IllegalArgumentException("Không đủ hàng trong kho.");
            double total = p.getPrice() * quantity;
            // cập nhật tồn kho
            p.setStock(p.getStock() - quantity);
            return Math.round(total * 100.0) / 100.0;
        }
    }

    // Hàm tiện ích đọc số an toàn
    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Đầu vào không hợp lệ. Vui lòng nhập số nguyên.");
            }
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException ex) {
                System.out.println("Đầu vào không hợp lệ. Vui lòng nhập số (có thể có dấu thập phân).");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ProductManager pm = new ProductManager();

        System.out.println("=== Quản lý Sản phẩm trong Cửa hàng (Console) ===");

        boolean running = true;
        while (running) {
            System.out.println("\nChọn chức năng:");
            System.out.println("1) Hiển thị tất cả sản phẩm");
            System.out.println("2) Hiển thị sản phẩm theo giá (tăng/giảm)");
            System.out.println("3) Hiển thị sản phẩm theo danh mục");
            System.out.println("4) Cập nhật thông tin sản phẩm");
            System.out.println("5) Tính tổng giá trị hàng tồn kho theo danh mục");
            System.out.println("6) Áp dụng giảm giá");
            System.out.println("7) Đặt hàng");
            System.out.println("8) Thêm sản phẩm mới");
            System.out.println("0) Thoát");
            System.out.print("Lựa chọn: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("\n--- Danh sách sản phẩm ---");
                    for (Product p : pm.getAll()) System.out.println(p);
                    break;

                case "2":
                    System.out.print("Sắp xếp theo giá: 1) Tăng dần  2) Giảm dần  => Chọn: ");
                    String c2 = sc.nextLine().trim();
                    boolean asc = c2.equals("1");
                    List<Product> sorted = pm.listByPrice(asc);
                    System.out.println("\n--- Sản phẩm sắp xếp theo giá ---");
                    for (Product p : sorted) System.out.println(p);
                    break;

                case "3":
                    System.out.println("\n--- Sản phẩm theo danh mục ---");
                    Map<String, List<Product>> byCat = pm.listByCategory();
                    for (String cat : byCat.keySet()) {
                        System.out.println("Danh mục: " + cat);
                        for (Product p : byCat.get(cat)) System.out.println("  " + p);
                    }
                    break;

                case "4":
                    int idU = readInt(sc, "Nhập ID sản phẩm cần cập nhật: ");
                    Product pp = pm.findById(idU);
                    if (pp == null) {
                        System.out.println("Không tìm thấy sản phẩm với ID = " + idU);
                        break;
                    }
                    System.out.println("Sản phẩm hiện tại: " + pp);
                    System.out.print("Tên mới (enter để giữ nguyên): ");
                    String newName = sc.nextLine().trim();
                    if (newName.isEmpty()) newName = null;

                    System.out.print("Danh mục mới (enter để giữ nguyên): ");
                    String newCat = sc.nextLine().trim();
                    if (newCat.isEmpty()) newCat = null;

                    System.out.print("Giá mới (enter để giữ nguyên): ");
                    String priceLine = sc.nextLine().trim();
                    Double newPrice = null;
                    if (!priceLine.isEmpty()) {
                        try { newPrice = Double.parseDouble(priceLine); }
                        catch (NumberFormatException e) { System.out.println("Giá nhập sai, bỏ qua cập nhật giá."); }
                    }

                    System.out.print("Mô tả mới (enter để giữ nguyên): ");
                    String newDesc = sc.nextLine().trim();
                    if (newDesc.isEmpty()) newDesc = null;

                    System.out.print("Tồn kho mới (enter để giữ nguyên): ");
                    String stockLine = sc.nextLine().trim();
                    Integer newStock = null;
                    if (!stockLine.isEmpty()) {
                        try { newStock = Integer.parseInt(stockLine); }
                        catch (NumberFormatException e) { System.out.println("Tồn kho nhập sai, bỏ qua cập nhật tồn kho."); }
                    }

                    boolean ok = pm.updateProduct(idU, newName, newCat, newPrice, newDesc, newStock);
                    if (ok) System.out.println("Cập nhật thành công. Sản phẩm mới: " + pm.findById(idU));
                    else System.out.println("Cập nhật thất bại.");
                    break;

                case "5":
                    System.out.println("\n--- Tổng giá trị tồn kho theo danh mục ---");
                    Map<String, Double> inv = pm.inventoryValueByCategory();
                    for (Map.Entry<String, Double> e : inv.entrySet()) {
                        System.out.printf("Danh mục: %s -> Giá trị tồn kho: %.2f\n", e.getKey(), e.getValue());
                    }
                    break;

                case "6":
                    System.out.println("Áp dụng giảm giá: 1) Theo sản phẩm  2) Theo danh mục");
                    System.out.print("Chọn: ");
                    String sub = sc.nextLine().trim();
                    if (sub.equals("1")) {
                        int idD = readInt(sc, "Nhập ID sản phẩm: ");
                        double pct = readDouble(sc, "Nhập phần trăm giảm giá (ví dụ 10 cho 10%): ");
                        if (pm.applyDiscountToProduct(idD, pct)) System.out.println("Áp dụng giảm giá thành công. Sản phẩm mới: " + pm.findById(idD));
                        else System.out.println("Áp dụng giảm giá thất bại (kiểm tra ID/giá trị phần trăm).");
                    } else if (sub.equals("2")) {
                        System.out.print("Nhập tên danh mục: ");
                        String catName = sc.nextLine().trim();
                        double pct2 = readDouble(sc, "Nhập phần trăm giảm giá: ");
                        if (pm.applyDiscountToCategory(catName, pct2)) System.out.println("Áp dụng giảm giá cho danh mục thành công.");
                        else System.out.println("Không tìm thấy danh mục (hoặc lỗi phần trăm).");
                    } else {
                        System.out.println("Lựa chọn không hợp lệ.");
                    }
                    break;

                case "7":
                    int idO = readInt(sc, "Nhập ID sản phẩm muốn đặt: ");
                    int qty = readInt(sc, "Nhập số lượng: ");
                    try {
                        double total = pm.placeOrder(idO, qty);
                        System.out.printf("Đặt hàng thành công. Tổng tiền: %.2f\n", total);
                        System.out.println("Cập nhật kho: " + pm.findById(idO));
                    } catch (IllegalArgumentException ex) {
                        System.out.println("Lỗi khi đặt hàng: " + ex.getMessage());
                    }
                    break;

                case "8":
                    System.out.print("Tên sản phẩm: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Danh mục: ");
                    String cat = sc.nextLine().trim();
                    double p = readDouble(sc, "Giá: ");
                    System.out.print("Mô tả: ");
                    String d = sc.nextLine().trim();
                    int s = readInt(sc, "Tồn kho: ");
                    pm.addProduct(name, cat, p, d, s);
                    System.out.println("Thêm sản phẩm thành công. Danh sách mới:");
                    for (Product pr : pm.getAll()) System.out.println(pr);
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Lựa chọn không hợp lệ. Vui lòng chọn lại.");
            }
        }

        System.out.println("Tạm biệt! Cảm ơn đã dùng chương trình.");
        sc.close();
    }
}
