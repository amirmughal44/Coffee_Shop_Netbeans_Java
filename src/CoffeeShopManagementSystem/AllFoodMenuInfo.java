package CoffeeShopManagementSystem;

import javax.swing.ImageIcon;

/**
 * Model class for food menu information
 * 
 * @author Dream Brew Coffee Shop
 */
public class AllFoodMenuInfo {

    private String productid;
    private String productname;
    private int productprice;
    private String producttype;
    private ImageIcon productImage;

    public AllFoodMenuInfo() {
    }

    public AllFoodMenuInfo(String productid, String productname, int productprice, String producttype, ImageIcon productImage) {
        this.productid = productid;
        this.productname = productname;
        this.productprice = productprice;
        this.producttype = producttype;
        this.productImage = productImage;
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

    public int getProductprice() {
        return productprice;
    }

    public void setProductprice(int productprice) {
        this.productprice = productprice;
    }

    public String getProducttype() {
        return producttype;
    }

    public void setProducttype(String producttype) {
        this.producttype = producttype;
    }

    public ImageIcon getProductImage() {
        return productImage;
    }

    public void setProductImage(ImageIcon productImage) {
        this.productImage = productImage;
    }
}
