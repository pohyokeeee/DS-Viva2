public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;

    //constructor
    public Product(int id, String name, double price, int stock){
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // getters
    public int getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public double getPrice(){
        return price;
    }
    public int getStock(){
        return stock;
    }

    // setters
    public void setId(int id){
        this.id = id;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setPrice(double price){
        this.price = price;
    }
    public void setStock(int stock){
        this.stock = stock;
    }

    //toString method
    @Override
    public String toString(){
        return String.format("%-5d %-20s %-10.2f %-5d", id, name, price, stock);
    }
}
