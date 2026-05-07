import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
public class InventoryManager {
    private ArrayList<Product> products;

    public InventoryManager(){
        products = new ArrayList<>();
    }

    // load inventory from file
    public void loadFromFile(String filename){
        products.clear(); // clear existing inventory before loading new one
        try {
            Scanner scanner = new Scanner (new File(filename));
            while (scanner.hasNextLine()){
                String line = scanner.nextLine();
                String [] parts = line.split(",");
                if (parts.length == 4){
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    int stock = Integer.parseInt(parts[3].trim());
                    Product product = new Product(id, name, price, stock);
                    products.add(product);
                }
            }
            scanner.close();
            System.out.println("Inventory loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("Inventory file not found.");
        } catch (Exception e){
            System.out.println("Error loading inventory: " + e.getMessage());   
        }
    }

    // save inventory to file
    public void saveToFile(String filename){
        try {
            PrintWriter writer = new PrintWriter (new File (filename));
            for (Product product : products){
                writer.println(product.getId() + "," + product.getName() + "," + product.getPrice() + "," + product.getStock());
            }
            writer.close();
            System.out.println("Inventory saved successfully.");
        } catch (IOException e) {
            System.out.println("Error occurred while saving to file.");
        } 
    }

    // inventory operations

    // add product to inventory
    public boolean addProduct (Product product){
        if (searchById(product.getId()) == null){
            products.add(product);
            System.out.println("Product added successfully.");
            return true;
        } else{
            System.out.println("Product already exists.");
            return false;
        }
    }

    // remove product from inventory
    public boolean removeProduct(int id){
        Product product = searchById(id);
        if (product != null){
            products.remove(product);
            System.out.println("Product removed successfully.");
            return true;
        } else{
            System.out.println("Product not found.");
            return false;
        }
    }

    // search by ID
    public Product searchById(int id){
        for (Product product : products){
            if (product.getId() == id){
                return product;
            }
        }
        return null;
    }

    // search by name 
    public ArrayList<Product> searchByName (String name){
        ArrayList<Product> foundProducts = new ArrayList<>();
        String lower = name.toLowerCase();
        for (Product product : products){
            if (product.getName().toLowerCase().contains(lower)){
                foundProducts.add(product);
            }
        }
        return foundProducts;
    }

    // update stock quantity
    public boolean updateStock(int id, int newStock){
        if (newStock < 0){
            System.out.println("Stock cannot be negative.");
            return false;
        }
        Product product = searchById(id);
        if (product != null){
            product.setStock(newStock);
            System.out.println("Stock updated successfully.");
            return true;
        } else{
            System.out.println("Product not found.");
            return false;
        }
    }

    // display inventory
    public void displayAll(){
        if (products.isEmpty()){
            System.out.println("No products in inventory.");
        } else{
            System.out.println("------------------------------------------------------------");
            System.out.printf("%-5s %-20s %-10s %-5s\n", "ID", "Name", "Price", "Stock");
            System.out.println("------------------------------------------------------------");
            for (Product p : products) {
                System.out.println(p.toString());
            }
            System.out.println("------------------------------------------------------------");
        }
    }

    // used in cart operations
    public Product getProductById (int id){
        return searchById(id);
    }

    // check if product is available in stock
    public boolean isAvailable (int id, int requestedQty){
        Product product = getProductById(id);
        if (product != null){
            return product.getStock() >= requestedQty;
        } else{
            return false;
        }
    }
}
