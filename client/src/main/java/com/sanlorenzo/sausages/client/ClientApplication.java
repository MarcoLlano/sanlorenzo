package com.sanlorenzo.sausages.client;

import com.sanlorenzo.sausages.client.dto.InventoryValuationLine;
import com.sanlorenzo.sausages.client.dto.ProductDto;
import com.sanlorenzo.sausages.client.dto.SaleDto;
import com.sanlorenzo.sausages.client.dto.SaleLineDto;
import com.sanlorenzo.sausages.client.dto.SalesSummaryReport;
import com.sanlorenzo.sausages.client.dto.UserRole;
import com.sanlorenzo.sausages.client.dto.UserSummaryDto;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ClientApplication extends Application {

    private static final Path CONFIG_PATH =
            Path.of(System.getProperty("user.home"), ".sanlorenzo-erp", "client.properties");

    private final BackendApi api = new BackendApi();

    private UserRole currentRole;
    private Tab tabPos;
    private Tab tabCatalog;
    private Tab tabReports;
    private Tab tabAdmin;
    private Label sessionLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        loadServerBaseUrl();

        TextField serverField = new TextField(api.getBaseUrl());
        serverField.setPromptText("http://192.168.0.10:8080");
        Button saveServer = new Button("Save server URL");
        saveServer.setOnAction(e -> {
            api.setBaseUrl(serverField.getText());
            saveServerBaseUrl(serverField.getText());
            info("Saved", "Server URL stored in " + CONFIG_PATH);
        });

        sessionLabel = new Label("Not signed in");
        HBox top = new HBox(10, new Label("API server"), serverField, saveServer, sessionLabel);
        top.setPadding(new Insets(8));
        HBox.setHgrow(serverField, Priority.ALWAYS);

        TabPane tabs = new TabPane();
        Tab tabLogin = new Tab("Sign in", buildLoginPane(tabs));
        tabLogin.setClosable(false);

        tabCatalog = new Tab("Catalog & stock", buildCatalogPane());
        tabCatalog.setClosable(false);

        tabPos = new Tab("Point of sale", buildPosPane());
        tabPos.setClosable(false);

        Tab tabHistory = new Tab("Sales history", buildHistoryPane());
        tabHistory.setClosable(false);

        tabReports = new Tab("Reports", buildReportsPane());
        tabReports.setClosable(false);

        tabAdmin = new Tab("Users (admin)", buildAdminPane());
        tabAdmin.setClosable(false);

        tabs.getTabs().addAll(tabLogin, tabCatalog, tabPos, tabHistory, tabReports, tabAdmin);
        applyGuestTabs(tabs);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(tabs);

        Scene scene = new Scene(root, 1100, 720);
        stage.setTitle("San Lorenzo — Sausage inventory & sales");
        stage.setScene(scene);
        stage.show();
    }

    private void applyGuestTabs(TabPane tabs) {
        tabCatalog.setDisable(true);
        tabPos.setDisable(true);
        tabs.getTabs().stream()
                .filter(t -> t.getText().equals("Sales history"))
                .findFirst()
                .ifPresent(t -> t.setDisable(true));
        tabReports.setDisable(true);
        tabAdmin.setDisable(true);
    }

    private void applyRoleTabs(TabPane tabs, UserRole role) {
        currentRole = role;
        tabCatalog.setDisable(false);
        tabPos.setDisable(!RolePolicies.canRegisterSales(role));
        tabs.getTabs().stream()
                .filter(t -> t.getText().equals("Sales history"))
                .findFirst()
                .ifPresent(t -> t.setDisable(false));
        tabReports.setDisable(false);
        tabAdmin.setDisable(!RolePolicies.isAdmin(role));
        tabCatalog.setText(RolePolicies.canManageProducts(role) ? "Catalog & stock" : "Catalog (read-only)");
    }

    private VBox buildLoginPane(TabPane tabs) {
        TextField user = new TextField();
        user.setPromptText("Username");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");
        Button login = new Button("Sign in");
        Label status = new Label("Use demo accounts from README (e.g. admin / admin123).");
        status.setWrapText(true);

        login.setOnAction(ev -> runTask(
                () -> api.login(user.getText(), pass.getText()),
                res -> {
                    api.setBearerToken(res.token());
                    sessionLabel.setText(res.fullName() + " (" + res.role() + ")");
                    applyRoleTabs(tabs, res.role());
                    tabs.getSelectionModel().selectNext();
                    status.setText("Welcome, " + res.username());
                },
                ex -> status.setText(ex.getMessage())));

        VBox box = new VBox(10, new Label("Credentials"), user, pass, login, status);
        box.setPadding(new Insets(16));
        return box;
    }

    private BorderPane buildCatalogPane() {
        TableView<ProductDto> table = new TableView<>();
        TableColumn<ProductDto, String> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().name()));
        TableColumn<ProductDto, String> sku = new TableColumn<>("SKU");
        sku.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().sku()));
        TableColumn<ProductDto, String> price = new TableColumn<>("Unit price");
        price.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().unitPrice().toPlainString()));
        TableColumn<ProductDto, String> qty = new TableColumn<>("Qty");
        qty.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().quantityOnHand())));
        TableColumn<ProductDto, String> reorder = new TableColumn<>("Reorder");
        reorder.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().reorderLevel())));
        table.getColumns().addAll(name, sku, price, qty, reorder);

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> runTask(
                api::listProducts,
                items -> table.setItems(FXCollections.observableArrayList(items)),
                this::error));

        TextField newName = new TextField();
        newName.setPromptText("Name");
        TextField newSku = new TextField();
        newSku.setPromptText("SKU");
        TextField newPrice = new TextField();
        newPrice.setPromptText("Unit price");
        TextField newQty = new TextField();
        newQty.setPromptText("Initial qty");
        TextField newReorder = new TextField();
        newReorder.setPromptText("Reorder level");
        TextField newDesc = new TextField();
        newDesc.setPromptText("Description");
        Button add = new Button("Add product");
        add.setOnAction(e -> runTask(
                () -> api.createProduct(
                        newName.getText(),
                        newSku.getText(),
                        new BigDecimal(newPrice.getText().isBlank() ? "0" : newPrice.getText()),
                        Integer.parseInt(newQty.getText().isBlank() ? "0" : newQty.getText()),
                        Integer.parseInt(newReorder.getText().isBlank() ? "0" : newReorder.getText()),
                        newDesc.getText()),
                p -> {
                    info("Created", "Saved product " + p.name());
                    refresh.fire();
                },
                this::error));

        Spinner<Integer> delta = new Spinner<>(-10000, 10000, 0);
        delta.setEditable(true);
        TextField reason = new TextField();
        reason.setPromptText("Reason (optional)");
        Button adjust = new Button("Adjust stock for selected row");
        adjust.setOnAction(e -> {
            ProductDto sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                warn("Select a product", "Choose a row in the table first.");
                return;
            }
            int d = delta.getValue();
            runTask(
                    () -> api.adjustStock(sel.id(), d, reason.getText()),
                    p -> {
                        info("Stock updated", p.name() + " now has " + p.quantityOnHand());
                        refresh.fire();
                    },
                    this::error);
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(8));
        int r = 0;
        form.addRow(r++, new Label("New product"), newName);
        form.addRow(r++, new Label("SKU"), newSku);
        form.addRow(r++, new Label("Price"), newPrice);
        form.addRow(r++, new Label("Qty / reorder"), new HBox(8, newQty, newReorder));
        form.addRow(r++, new Label("Description"), newDesc);
        form.add(add, 1, r);
        r++;
        form.addRow(r++, new Label("Stock delta"), new HBox(8, delta, reason, adjust));

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(8));
        pane.setTop(new HBox(8, refresh));
        pane.setCenter(table);
        pane.setBottom(form);
        BorderPane.setMargin(form, new Insets(12, 0, 0, 0));
        Platform.runLater(refresh::fire);
        return pane;
    }

    private BorderPane buildPosPane() {
        ComboBox<ProductDto> products = new ComboBox<>();
        products.setPromptText("Product");
        Spinner<Integer> qty = new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10_000, 1));
        qty.setEditable(true);
        TableView<PosLine> lines = new TableView<>();
        TableColumn<PosLine, String> pn = new TableColumn<>("Product");
        pn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().label()));
        TableColumn<PosLine, String> pq = new TableColumn<>("Qty");
        pq.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().qty())));
        TableColumn<PosLine, String> pp = new TableColumn<>("Unit");
        pp.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().unitPrice().toPlainString()));
        lines.getColumns().addAll(pn, pq, pp);

        Button addLine = new Button("Add line");
        addLine.setOnAction(e -> {
            ProductDto p = products.getSelectionModel().getSelectedItem();
            if (p == null) {
                warn("Product required", "Pick a product from the list.");
                return;
            }
            int q = qty.getValue();
            lines.getItems().add(new PosLine(p.id(), p.name() + " (" + p.sku() + ")", q, p.unitPrice()));
        });
        Button clear = new Button("Clear cart");
        clear.setOnAction(e -> lines.getItems().clear());

        TextArea notes = new TextArea();
        notes.setPromptText("Optional sale notes");
        notes.setPrefRowCount(2);

        Button submit = new Button("Complete sale");
        submit.setOnAction(e -> {
            if (lines.getItems().isEmpty()) {
                warn("Empty cart", "Add at least one line.");
                return;
            }
            List<Map<String, Object>> payload = new ArrayList<>();
            for (PosLine l : lines.getItems()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("productId", l.productId());
                m.put("quantity", l.qty());
                payload.add(m);
            }
            runTask(
                    () -> api.createSale(payload, notes.getText()),
                    sale -> {
                        info("Sale recorded", "Sale #" + sale.id() + " total " + sale.totalAmount());
                        lines.getItems().clear();
                        notes.clear();
                    },
                    this::error);
        });

        Button loadProducts = new Button("Load products");
        loadProducts.setOnAction(e -> runTask(
                api::listProducts,
                list -> products.setItems(FXCollections.observableArrayList(list)),
                this::error));

        HBox top = new HBox(8, loadProducts, products, qty, addLine, clear);
        top.setPadding(new Insets(0, 0, 8, 0));

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(8));
        VBox vb = new VBox(8, top, lines, new Label("Notes"), notes, submit);
        pane.setCenter(vb);
        VBox.setVgrow(lines, Priority.ALWAYS);
        return pane;
    }

    private BorderPane buildHistoryPane() {
        TableView<SaleDto> table = new TableView<>();
        TableColumn<SaleDto, String> id = new TableColumn<>("Id");
        id.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().id())));
        TableColumn<SaleDto, String> when = new TableColumn<>("When (UTC)");
        when.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().createdAt().toString()));
        TableColumn<SaleDto, String> cashier = new TableColumn<>("Cashier");
        cashier.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().cashierUsername()));
        TableColumn<SaleDto, String> total = new TableColumn<>("Total");
        total.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().totalAmount().toPlainString()));
        table.getColumns().addAll(id, when, cashier, total);

        TextArea detail = new TextArea();
        detail.setEditable(false);
        detail.setPromptText("Select a sale to view line items");

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, o, n) -> {
                    if (n == null) {
                        detail.clear();
                        return;
                    }
                    StringBuilder sb = new StringBuilder();
                    for (SaleLineDto l : n.lines()) {
                        sb.append(l.productName())
                                .append(" x")
                                .append(l.quantity())
                                .append(" @ ")
                                .append(l.unitPrice())
                                .append(" = ")
                                .append(l.lineTotal())
                                .append(System.lineSeparator());
                    }
                    if (n.notes() != null && !n.notes().isBlank()) {
                        sb.append(System.lineSeparator()).append("Notes: ").append(n.notes());
                    }
                    detail.setText(sb.toString());
                });

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> runTask(
                api::listSales,
                items -> table.setItems(FXCollections.observableArrayList(items)),
                this::error));

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(8));
        pane.setTop(refresh);
        pane.setCenter(table);
        pane.setBottom(detail);
        BorderPane.setMargin(detail, new Insets(8, 0, 0, 0));
        detail.setPrefRowCount(6);
        Platform.runLater(refresh::fire);
        return pane;
    }

    private VBox buildReportsPane() {
        DatePicker from = new DatePicker();
        DatePicker to = new DatePicker();
        TextArea salesOut = new TextArea();
        salesOut.setEditable(false);
        salesOut.setPrefRowCount(4);
        Button salesBtn = new Button("Sales summary");
        salesBtn.setOnAction(e -> {
            if (from.getValue() == null || to.getValue() == null) {
                warn("Dates required", "Pick both from and to dates.");
                return;
            }
            Instant start = from.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant();
            Instant end = to.getValue().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
            runTask(
                    () -> api.salesSummary(start, end),
                    rep -> salesOut.setText(
                            "From: " + rep.from() + "\nTo: " + rep.to() + "\nSales: " + rep.saleCount() + "\nRevenue: " + rep.totalRevenue()),
                    this::error);
        });

        TableView<InventoryValuationLine> invTable = new TableView<>();
        TableColumn<InventoryValuationLine, String> n = new TableColumn<>("Product");
        n.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().name()));
        TableColumn<InventoryValuationLine, String> s = new TableColumn<>("SKU");
        s.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().sku()));
        TableColumn<InventoryValuationLine, String> q = new TableColumn<>("Qty");
        q.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().quantityOnHand())));
        TableColumn<InventoryValuationLine, String> v = new TableColumn<>("Line value");
        v.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().lineValue().toPlainString()));
        invTable.getColumns().addAll(n, s, q, v);
        Label invTotal = new Label();
        Button invBtn = new Button("Inventory valuation");
        invBtn.setOnAction(e -> runTask(
                api::inventoryValuation,
                rep -> {
                    invTable.setItems(FXCollections.observableArrayList(rep.lines()));
                    invTotal.setText("Total inventory value: " + rep.totalValue());
                },
                this::error));

        TableView<ProductDto> lowTable = new TableView<>();
        TableColumn<ProductDto, String> ln = new TableColumn<>("Product");
        ln.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().name()));
        TableColumn<ProductDto, String> lq = new TableColumn<>("Qty");
        lq.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().quantityOnHand())));
        TableColumn<ProductDto, String> lr = new TableColumn<>("Reorder");
        lr.setCellValueFactory(c -> new ReadOnlyStringWrapper(Integer.toString(c.getValue().reorderLevel())));
        lowTable.getColumns().addAll(ln, lq, lr);
        Button lowBtn = new Button("Low stock");
        lowBtn.setOnAction(e -> runTask(
                api::lowStock,
                items -> lowTable.setItems(FXCollections.observableArrayList(items)),
                this::error));

        VBox box = new VBox(
                12,
                new Label("Sales (all roles)"),
                new HBox(8, new Label("From"), from, new Label("To"), to, salesBtn),
                salesOut,
                new Label("Inventory valuation (admin / inventory / report viewer)"),
                new HBox(8, invBtn, invTotal),
                invTable,
                new Label("Low stock"),
                lowBtn,
                lowTable);
        box.setPadding(new Insets(12));
        VBox.setVgrow(invTable, Priority.ALWAYS);
        VBox.setVgrow(lowTable, Priority.ALWAYS);
        invTable.setPrefHeight(200);
        lowTable.setPrefHeight(200);
        return box;
    }

    private BorderPane buildAdminPane() {
        TableView<UserSummaryDto> table = new TableView<>();
        TableColumn<UserSummaryDto, String> u = new TableColumn<>("Username");
        u.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().username()));
        TableColumn<UserSummaryDto, String> r = new TableColumn<>("Role");
        r.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().role().name()));
        TableColumn<UserSummaryDto, String> f = new TableColumn<>("Full name");
        f.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().fullName()));
        table.getColumns().addAll(u, r, f);

        TextField nu = new TextField();
        nu.setPromptText("Username");
        PasswordField np = new PasswordField();
        np.setPromptText("Password");
        ComboBox<UserRole> role = new ComboBox<>(FXCollections.observableArrayList(UserRole.values()));
        role.getSelectionModel().selectFirst();
        TextField nf = new TextField();
        nf.setPromptText("Full name");
        Button create = new Button("Create user");
        create.setOnAction(e -> runTask(
                () -> api.createUser(nu.getText(), np.getText(), role.getValue(), nf.getText()),
                row -> {
                    info("User created", row.username());
                    refreshUsers(table);
                    nu.clear();
                    np.clear();
                    nf.clear();
                },
                this::error));

        Button refresh = new Button("Refresh list");
        refresh.setOnAction(e -> refreshUsers(table));

        GridPane gp = new GridPane();
        gp.setHgap(8);
        gp.setVgap(8);
        gp.addRow(0, new Label("Username"), nu);
        gp.addRow(1, new Label("Password"), np);
        gp.addRow(2, new Label("Role"), role);
        gp.addRow(3, new Label("Full name"), nf);
        gp.add(create, 1, 4);

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(8));
        pane.setTop(refresh);
        pane.setCenter(table);
        pane.setBottom(gp);
        BorderPane.setMargin(gp, new Insets(12, 0, 0, 0));
        Platform.runLater(() -> refreshUsers(table));
        return pane;
    }

    private void refreshUsers(TableView<UserSummaryDto> table) {
        runTask(
                api::listUsers,
                rows -> table.setItems(FXCollections.observableArrayList(rows)),
                this::error);
    }

    private void loadServerBaseUrl() {
        Properties p = new Properties();
        try {
            if (Files.isRegularFile(CONFIG_PATH)) {
                try (Reader r = Files.newBufferedReader(CONFIG_PATH)) {
                    p.load(r);
                }
            } else {
                try (InputStream in = getClass().getResourceAsStream("/client-default.properties")) {
                    if (in != null) {
                        p.load(in);
                    }
                }
            }
        } catch (Exception e) {
            // ignore, fall back
        }
        String url = p.getProperty("server.baseUrl", "http://127.0.0.1:8080");
        api.setBaseUrl(url);
    }

    private void saveServerBaseUrl(String url) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Properties p = new Properties();
            if (Files.isRegularFile(CONFIG_PATH)) {
                try (Reader r = Files.newBufferedReader(CONFIG_PATH)) {
                    p.load(r);
                }
            }
            p.setProperty("server.baseUrl", url);
            try (var w = Files.newBufferedWriter(CONFIG_PATH)) {
                p.store(w, "San Lorenzo desktop client");
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private <T> void runTask(TaskSupplier<T> supplier, Consumer<T> onOk, Consumer<Exception> onErr) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return supplier.get();
            }
        };
        task.setOnSucceeded(ev -> onOk.accept(task.getValue()));
        task.setOnFailed(ev -> {
            Throwable t = task.getException();
            onErr.accept(t instanceof Exception ex ? ex : new Exception(t));
        });
        new Thread(task, "api-call").start();
    }

    @FunctionalInterface
    private interface TaskSupplier<T> {
        T get() throws Exception;
    }

    private void error(Throwable t) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Request failed");
            a.setContentText(t.getMessage());
            a.showAndWait();
        });
    }

    private void warn(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private record PosLine(long productId, String label, int qty, BigDecimal unitPrice) {}
}
