
package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import modelo.ItemCarrito;
import modelo.Producto;

public class GestorArchivos {

    private static final String RUTA_PRODUCTOS = "productos.dat";
    private static final String RUTA_TICKET = "ticket.txt";

    @SuppressWarnings("unchecked")
    public ArrayList<Producto> cargarProductos() throws IOException, ClassNotFoundException {

        File archivo = new File(RUTA_PRODUCTOS);

        if (!archivo.exists()) {
            throw new IOException("No existe el archivo de productos.");
        }

        FileInputStream fis = new FileInputStream(archivo);
        ObjectInputStream ois = new ObjectInputStream(fis);

        ArrayList<Producto> productos = (ArrayList<Producto>) ois.readObject();

        ois.close();
        fis.close();

        return productos;
    }

    public void guardarProductos(ArrayList<Producto> productos) throws IOException {

        File archivo = new File(RUTA_PRODUCTOS);

        FileOutputStream fos = new FileOutputStream(archivo);
        ObjectOutputStream oos = new ObjectOutputStream(fos);

        oos.writeObject(productos);

        oos.close();
        fos.close();
    }

    public void generarTicket(List<ItemCarrito> carrito, double total) throws IOException {

        File archivo = new File(RUTA_TICKET);

        FileWriter fw = new FileWriter(archivo);
        BufferedWriter bw = new BufferedWriter(fw);

        bw.write("Nombre producto | Cantidad | Subtotal");
        bw.newLine();

        for (ItemCarrito item : carrito) {
            bw.write(item.formatoTicket());
            bw.newLine();
        }

        bw.write("TOTAL A PAGAR: $" + total);

        bw.close();
        fw.close();
    }
}
