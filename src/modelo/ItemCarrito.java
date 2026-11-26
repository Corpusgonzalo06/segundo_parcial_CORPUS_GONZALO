
package modelo;

public class ItemCarrito {

    private Producto producto;
    private int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double calcularSubtotal() {
        double subtotal = producto.getPrecio() * cantidad;
        return subtotal;
    }

    public String formatoCarrito() {
        return producto.getNombre() + " - Cantidad: " + cantidad;
    }

    public String formatoTicket() {
        return producto.getNombre() + " - Cantidad: " + cantidad
                + " - Subtotal: $" + calcularSubtotal();
    }
}
