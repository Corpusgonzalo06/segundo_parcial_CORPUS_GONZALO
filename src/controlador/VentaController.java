package controlador;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.ItemCarrito;
import modelo.Producto;
import util.GestorArchivos;

public class VentaController implements Initializable {

    @FXML
    private TableView<Producto> tblProductos;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, Double> colPrecio;

    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private TextField txtCantidad;

    @FXML
    private Button btnAgregar;

    @FXML
    private ListView<String> listCarrito;

    @FXML
    private Button btnConfirmarCompra;

    @FXML
    private Label lblMensaje;

    private GestorArchivos gestorArchivos = new GestorArchivos();
    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private ObservableList<Producto> observableProductos = FXCollections.observableArrayList();
    private List<ItemCarrito> itemsCarrito = new ArrayList<>();
    private ObservableList<String> observableCarrito = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tblProductos.setItems(observableProductos);
        listCarrito.setItems(observableCarrito);

        cargarProductosDesdeArchivo();
    }

    private void cargarProductosDesdeArchivo() {
        try {
            listaProductos = gestorArchivos.cargarProductos();
            observableProductos.setAll(listaProductos);
        } catch (IOException | ClassNotFoundException e) {
            mostrarMensaje("Error al cargar los productos.", true);
        }
    }

    @FXML
    private void agregarAlCarrito() {
        Producto producto = tblProductos.getSelectionModel().getSelectedItem();

        if (producto == null) {
            mostrarMensaje("Seleccione un producto.", true);
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("Ingrese una cantidad válida.", true);
            return;
        }

        if (cantidad <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a cero.", true);
            return;
        }

        int cantidadActual = obtenerCantidadEnCarrito(producto);
        int cantidadTotal = cantidadActual + cantidad;

        if (cantidadTotal > producto.getStock()) {
            mostrarMensaje("No hay suficiente stock disponible.", true);
            return;
        }

        agregarOActualizarItem(producto, cantidad);

        refrescarVistaCarrito();
        txtCantidad.clear();

        mostrarMensaje("Producto agregado al carrito.", false);
    }

    private int obtenerCantidadEnCarrito(Producto producto) {
        for (ItemCarrito item : itemsCarrito) {
            if (item.getProducto().equals(producto)) {
                return item.getCantidad();
            }
        }

        return 0;
    }

    private void agregarOActualizarItem(Producto producto, int cantidad) {
        for (ItemCarrito item : itemsCarrito) {
            if (item.getProducto().equals(producto)) {
                item.setCantidad(item.getCantidad() + cantidad);
                return;
            }
        }

        itemsCarrito.add(new ItemCarrito(producto, cantidad));
    }

    private void refrescarVistaCarrito() {
        observableCarrito.clear();

        for (ItemCarrito item : itemsCarrito) {
            observableCarrito.add(item.formatoCarrito());
        }
    }

    @FXML
    private void confirmarCompra() {
        if (itemsCarrito.isEmpty()) {
            mostrarMensaje("El carrito está vacío.", true);
            return;
        }

        double total = 0;

        for (ItemCarrito item : itemsCarrito) {
            Producto producto = item.getProducto();
            producto.setStock(producto.getStock() - item.getCantidad());
            total = total + item.calcularSubtotal();
        }

        try {
            gestorArchivos.guardarProductos(listaProductos);
            gestorArchivos.generarTicket(itemsCarrito, total);

            itemsCarrito.clear();
            observableCarrito.clear();

            tblProductos.refresh();

            mostrarMensaje("Compra confirmada. Total: $" + total, false);

            mostrarAlertaInformacion(
                    "Compra realizada",
                    "La compra se realizó correctamente.\nTotal a pagar: $" + total
                    + "\nSe generó el archivo ticket.txt."
            );

        } catch (IOException e) {
            mostrarMensaje("Error al guardar los datos.", true);
        }
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setText(mensaje);

        if (esError) {
            lblMensaje.setStyle("-fx-text-fill: red;");
        } else {
            lblMensaje.setStyle("-fx-text-fill: green;");
        }
    }

    private void mostrarAlertaInformacion(String titulo, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);

        alerta.showAndWait();
    }
}