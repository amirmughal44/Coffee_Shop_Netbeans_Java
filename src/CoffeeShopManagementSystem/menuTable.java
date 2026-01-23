package CoffeeShopManagementSystem;

import javax.swing.ImageIcon;

/**
 * Model class for menu items
 * 
 * @author Dream Brew Coffee Shop
 */
public class menuTable {
    
    private String productid;
    private String productname;
    private ImageIcon productImage;
    private int productPrice;

    public menuTable() {
    }

    public menuTable(String productid, String productname, ImageIcon productImage, int productPrice) {
        this.productid = productid;
        this.productname = productname;
        this.productImage = productImage;
        this.productPrice = productPrice;
    }

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    public String getProductname() {
        return productname;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }

    public ImageIcon getProductImage() {
        return productImage;
    }

    public void setProductImage(ImageIcon productImage) {
        this.productImage = productImage;
    }

    public int getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(int productPrice) {
        this.productPrice = productPrice;
    }
}
