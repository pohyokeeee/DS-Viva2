public class CartList {
    private CartNode head;
    private int size;

    public CartList(){
        this.head = null;
        this.size = 0;
    }

    // add item to cart (add at end, if exist then update quantity)
    public void addItem (Product p, int qty){
        CartNode current = findItem(p.getId());
        if (current != null){
            current.quantity += qty;
        } else{
            CartNode newNode = new CartNode(p, qty);
            if (head == null){  // no head, so add as first item
                head = newNode;
            } else{
                // add at end
                CartNode temp = head;
                while (temp.next != null){
                    temp = temp.next;
                }
                temp.next = newNode;
            }
            size++;
        }
    }

    // remove item from cart
    public CartNode removeItem (int productId){
        if (head == null){
            return null;
        }
        if (head.product.getId() == productId){
            CartNode removed = head;
            head = head.next;
            size--;
            return removed;
        }

        CartNode current = head;
        while (current.next != null){
            if (current.next.product.getId() == productId){
                CartNode removed = current.next;
                current.next = current.next.next;
                size--;
                return removed;
            }
            current = current.next;
        }
        return null;
    }

    // update quantity of an item in cart
    public boolean updateQuantity (int productId, int newQty){
        CartNode current = findItem(productId);
        if (current == null){
            return false;
        }
        current.quantity = newQty;
        return true;
    }

    // find item in cart 
    public CartNode findItem (int productId){
        CartNode current = head;
        while (current != null){
            if (current.product.getId() == productId){
                return current;
            }
            current = current.next;
        }
        return null;
    }

    // display cart contents
    public void displayCart(){
        if (isEmpty()){
            System.out.println("Your cart is empty!");
            return;
        }
        System.out.println("------------------------------------------------------------");
        System.out.printf("%-5s %-20s %-10s %-10s %-10s\n", "ID", "Name", "Price", "Quantity", "Subtotal");
        System.out.println("------------------------------------------------------------");
        CartNode current = head;
        while (current != null){
            double subtotal = current.product.getPrice() * current.quantity;
            System.out.printf("%-5d %-20s %-10.2f %-10d %-10.2f\n", current.product.getId(), current.product.getName(), current.product.getPrice(), current.quantity, subtotal);
            current = current.next;
        }
        System.out.println("------------------------------------------------------------");
    }
    
    // calculate total
    public double calculateTotal(){
        double total = 0.0;
        CartNode current = head;
        while (current != null){
            total += current.product.getPrice() * current.quantity;
            current = current.next;
        }
        return total;
    }

    // clear cart
    public void clear(){
        head = null;
        size = 0;
    }

    // undo last action (remove last added item)
    public CartNode undo(){
        if (head == null){
            return null;
        }
        // only got head
        if (head.next == null){
            CartNode removed = head;
            head = null;
            size--;
            return removed;
        }

        CartNode current = head;
        while (current.next.next != null){
            current = current.next;
        }
        CartNode removed = current.next;
        current.next = null;
        size--;
        return removed;
    }

    // get size of cart
    public int getSize(){
        return size;
    }

    // check if cart is empty
    public boolean isEmpty(){
        return head == null;
    }

    // get head 
    public CartNode getHead(){
        return head;
    }
}
