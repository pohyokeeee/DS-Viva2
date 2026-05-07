import java.util.ArrayList;
import java.util.Scanner;
public class GroceryStoreSystem {
    static InventoryManager inventoryManager = new InventoryManager();
    static CartList cartList = new CartList();
    static Scanner sc = new Scanner (System.in);
    static UndoStack undoStack = new UndoStack();

    public static void main (String [] args){

        // load inventory first
        inventoryManager.loadFromFile("inventory.txt");

        boolean running = true;
        while (running){
            displayMenu();
            System.out.println("Select and option: ");
            int choice = sc.nextInt();
            sc.nextLine(); 

            switch (choice){
                case 1:
                    inventoryManager.displayAll();
                    break;

                case 2:
                    searchProduct();
                    break;
                case 3:
                    addProduct();
                    break;
                case 4:
                    removeProduct();
                    break;
                case 5:
                    updateStock();
                    break;
                case 6:
                    addToCart();
                    break;
                case 7:
                    cartList.displayCart();
                    break;
                case 8:
                    removeFromCart();
                    break;
                case 9:
                    updateCartQuantity();
                    break;
                case 10:
                    clearCart();
                    break;
                case 11:
                    undoLastAdd();
                    break;
                case 12:
                    checkout();
                    break;
                case 13:
                    saveAndExit();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // menu
    public static void displayMenu(){
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. View Inventory");
        System.out.println("2. Search Product");
        System.out.println("3. Add new Product");
        System.out.println("4. Remove Product");
        System.out.println("5. Update Stock");
        System.out.println("6. Add to Cart");
        System.out.println("7. View Shopping Cart");
        System.out.println("8. Remove from Cart");
        System.out.println("9. Update Cart Quantity");
        System.out.println("10. Clear Cart");
        System.out.println("11. Undo Last Cart Action");
        System.out.println("12. Checkout/Generate Bill");
        System.out.println("13. Save and Exit");
    }

    // inventory operations
    public static void searchProduct(){
        System.out.println("Search by (1) ID or (2) Name: ");
        int type = sc.nextInt();
        sc.nextLine(); 
        if (type == 1){
            System.out.println("Enter product ID: ");
            int id = sc.nextInt();
            sc.nextLine();
            Product product = inventoryManager.searchById(id);
            System.out.println(product != null? product.toString() : "Product not found");
        } else if (type == 2){
            System.out.println("Enter product name: ");
            String name = sc.nextLine();
    
            ArrayList<Product> result = inventoryManager.searchByName(name);
            if (result.isEmpty()){
                System.out.println("No products found with that name.");
            } else {
                for (Product p : result){
                    System.out.println(p.toString());
                }
            }
        }
    }

    public static void addProduct(){
        System.out.println("Enter product ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.println("Enter product name: ");
        String name = sc.nextLine();
        System.out.println("Enter product price (RM): ");
        double price = sc.nextDouble();
        System.out.println("Enter product stock: ");
        int stock = sc.nextInt();
        sc.nextLine(); 

        Product newProduct = new Product(id, name, price, stock);
        inventoryManager.addProduct(newProduct);
        System.out.println("Product added successfully.");
    }

    public static void removeProduct(){
        System.out.println("Enter product ID to remove: ");
        int id = sc.nextInt();
        sc.nextLine();
        inventoryManager.removeProduct(id);
    }

    public static void updateStock(){
        System.out.println("Enter product ID to update: ");
        int id = sc.nextInt();
        System.out.println("Enter new stock quantity: ");
        int stock = sc.nextInt();
        sc.nextLine();
        inventoryManager.updateStock(id, stock);
    }

    // cart operations

    // add to cart
    public static void addToCart(){
        System.out.println("Enter product ID to buy:");
        int id = sc.nextInt();
        System.out.println("Enter quantity: ");
        int qty = sc.nextInt();
        sc.nextLine(); 

        if (qty <= 0){
            System.out.println("Quantity must be greater than zero.");
            return;
        }
        
        Product p = inventoryManager.searchById(id);
        if (p == null){
            System.out.println("Product not found.");
            return;
        }
        if (p.getStock() < qty){
            System.out.println("Insufficient stock. Available: " + p.getStock());
            return;
        }
        p.setStock(p.getStock() - qty);
        cartList.addItem(p, qty);
        undoStack.push(id, qty);
        System.out.println("Added to cart: " + p.getName() + " x " + qty);
    }

    // remove from cart
    public static void removeFromCart(){
        System.out.println("Enter product ID to remove from cart: ");
        int id = sc.nextInt();
        sc.nextLine();
        CartNode removed = cartList.removeItem(id);
        if (removed == null){
            System.out.println("Product not found in cart.");
        } else {
            removed.product.setStock(removed.product.getStock() + removed.quantity);
            undoStack.push(id, -removed.quantity);
            System.out.println("Removed from cart: " + removed.product.getName() + " x " + removed.quantity);
        }
    }
    
    // update cart quantity
    public static void updateCartQuantity(){
        System.out.println("Enter product ID to update in cart: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.println("Enter new quantity: ");
        int qty = sc.nextInt();
        sc.nextLine();

        if (qty <= 0){
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        CartNode node = cartList.findItem(id);
        if (node == null){
            System.out.println("Product not found in cart.");
            return;
        }

        int diff = qty - node.quantity;
        if (diff > 0 && node.product.getStock() < diff){
            System.out.println("Insufficient stock to increase quantity. Available: " + node.product.getStock());
            return;
        }
        node.product.setStock(node.product.getStock() - diff);
        cartList.updateQuantity(id, qty);
        System.out.println("Cart quantity updated.");
    }

    // clear cart
    public static void clearCart(){
        CartNode current = cartList.getHead();
        while (current != null){
            Product p = current.product;
            if (p != null){
                p.setStock(p.getStock() + current.quantity);
            }
            current = current.next;
        }
        cartList.clear();
        undoStack.clear();
        System.out.println("Cart cleared.");
    }

    // undo last add
    public static void undoLastAdd(){
        if (undoStack.isEmpty()){
            System.out.println("No actions to undo.");
            return;
        }
        int [] action = undoStack.pop();
        int productId = action[0];
        int quantity = action[1];

        CartNode node = cartList.findItem(productId);
        if (node == null){
            System.out.println("Product not found in cart.");
            return;
        }
        Product p = node.product;
        if (node.quantity <= quantity){
            cartList.removeItem(productId);
        } else {
            node.quantity -= quantity;
        }
        p.setStock(p.getStock() + quantity);
        System.out.println("Undo successful: " + p.getName() + " x " + quantity + " removed from cart.");
    }

    // billing
    public static void checkout(){
        if (cartList.isEmpty()){
            System.out.println("Your cart is empty!");
            return;
        } 
        System.out.println("\n--- FINAL BILL ---");
        cartList.displayCart();
        System.out.println("Total Amount: RM " + cartList.calculateTotal());

        // clear cart after checkout
        cartList.clear();
        undoStack.clear();
        System.out.println("Thank you for shopping with us!");
    }

    // save and exit
    public static void saveAndExit(){
        inventoryManager.saveToFile("inventory.txt");
        System.out.println("Goodbye!");
        System.exit(0);
    }
}
