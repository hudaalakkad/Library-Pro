
package LibaryFX;


public class Book {

    private final String no;
    private final String title;
    private final String author;
    private final double price;
    private final int qty;
    private final String url;
    private final String date;
    private final double total;

    public Book(String no, String title, String author, double price, int qty, String url, String date, double total) {
        this.no = no;
        this.title = title;
        this.author = author;
        this.price = price;
        this.qty = qty;
        this.url = url;
        this.date = date;
        this.total = total;
    }

    public String getNo() 
    { return no; 
    }
    public String getTitle() {
        return title; }
    public String getAuthor() { 
        return author; }
    public double getPrice() {
        return price; }
    public int getQty() {
        return qty; }
    public String getUrl() { 
        return url; }
    public String getDate() {
        return date; }
    public double getTotal() {
        return total; 
    
    }  
}
