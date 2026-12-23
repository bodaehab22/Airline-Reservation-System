import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main extends Application {
    private MainController controller;
    private AirlineSystem systemRef;
    private Stage primaryStage;

    private TableView<Flight> flightTable = new TableView<>();
    private TableView<Booking> bookingTable = new TableView<>();
    private TextField fromField = new TextField();
    private TextField toField = new TextField();
    private TextField bookingSearchField = new TextField();
    private DatePicker datePicker = new DatePicker();
    private ComboBox<String> sortBox = new ComboBox<>();
    private String styleUrl;

    private static final LocalDate MIN_TRAVEL_DATE = LocalDate.of(2027, 1, 1);

private static final String PLANE_IMAGE_PATH = "/images/plane.png";
private static final String PAYMENT_IMAGE_PATH = "/images/Elsisy.png";
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        AirlineSystem system = new AirlineSystem();
        this.systemRef = system;

        Flight f1  = new DomesticFlight("EG100", "Cairo", "Aswan", "09:00", 90, 2600);
        Flight f2  = new DomesticFlight("EG101", "Cairo", "Luxor", "07:30", 75, 2200);
        Flight f3  = new DomesticFlight("EG102", "Cairo", "Hurghada", "18:15", 70, 2400);
        Flight f4  = new InternationalFlight("EG200", "Cairo", "Dubai", "14:30", 240, 12500);
        Flight f5  = new InternationalFlight("EG201", "Cairo", "London", "11:00", 300, 24000);
        Flight f6  = new InternationalFlight("EG202", "Cairo", "Paris", "22:45", 280, 21000);
        Flight f7  = new DomesticFlight("EG103", "Aswan", "Cairo", "12:00", 90, 2600);
        Flight f8  = new DomesticFlight("EG104", "Luxor", "Cairo", "10:00", 75, 2200);
        Flight f9  = new DomesticFlight("EG105", "Hurghada", "Cairo", "21:00", 70, 2400);
        Flight f10 = new InternationalFlight("EG203", "Dubai", "Cairo", "19:00", 240, 12500);
        Flight f11 = new InternationalFlight("EG204", "London", "Cairo", "15:30", 300, 24000);
        Flight f12 = new InternationalFlight("EG205", "Paris", "Cairo", "08:15", 280, 21000);

        Flight[] allFlights = { f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12 };
        for (Flight f : allFlights) {
            seedExtraSeats(f);
            system.addFlight(f);
        }

        controller = new MainController(system);

        setupDatePicker(datePicker);
        setupTables();

        TabPane tabs = new TabPane();
        Tab flightsTab = new Tab("Flights", buildFlightsPane());
        Tab bookingsTab = new Tab("Bookings", buildBookingsPane());
        flightsTab.setClosable(false);
        bookingsTab.setClosable(false);
        tabs.getTabs().addAll(flightsTab, bookingsTab);
        tabs.getSelectionModel().selectFirst();

        refreshFlights();
        refreshBookings();

        stage.setTitle("EgyptAir Reservation System");
        StackPane root = new StackPane(buildBackground(), tabs);
        Scene scene = new Scene(root, 1020, 580);
        styleUrl = loadStyle();
        if (styleUrl != null) scene.getStylesheets().add(styleUrl);
        stage.setScene(scene);
        stage.setMinWidth(720);
        stage.setMinHeight(440);
        stage.show();
    }

    private void setupDatePicker(DatePicker dp) {
        dp.setValue(MIN_TRAVEL_DATE);
        dp.setEditable(false);
        dp.setPrefWidth(130);
        dp.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date.isBefore(MIN_TRAVEL_DATE)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #E0E0E0; -fx-text-fill: #888888;");
                }
            }
        });
    }

    private void seedExtraSeats(Flight flight) {
        for (int i = 7; i <= 10; i++) {
            flight.addSeat(new BusinessSeat("B" + i));
        }
        for (int i = 19; i <= 28; i++) {
            flight.addSeat(new EconomySeat("E" + i));
        }
    }

    private <T> TableColumn<T, String> col(String title, Function<T, String> getter) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        c.setPrefWidth(110);
        return c;
    }

    private void setupTables() {
        flightTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        flightTable.getColumns().add(col("Flight", Flight::getFlightNumber));
        flightTable.getColumns().add(col("Type", Flight::getFlightType));
        flightTable.getColumns().add(col("From", Flight::getOrigin));
        flightTable.getColumns().add(col("To", Flight::getDestination));
        flightTable.getColumns().add(col("Departure", Flight::getDepartureTime));
        flightTable.getColumns().add(col("Minutes", f -> String.valueOf(f.getDurationMinutes())));

        TableColumn<Flight, String> baseCol = col("Base Price (EGP)",
                f -> String.format("%,.0f EGP", f.getBasePrice()));
        baseCol.setMinWidth(135);
        Label baseHeader = new Label("Base Price (EGP)");
        baseHeader.setTooltip(new Tooltip("Egyptian Pounds (EGP) - Economy before tax & seat class"));
        baseCol.setGraphic(baseHeader);
        baseCol.setText(null);
        flightTable.getColumns().add(baseCol);

        bookingTable.getColumns().add(col("ID", b -> String.valueOf(b.getId())));
        bookingTable.getColumns().add(col("Passenger", b -> b.getPassenger().getName()));
        bookingTable.getColumns().add(col("Flight", b -> b.getFlight().toString()));
        bookingTable.getColumns().add(col("Date", b -> b.getTravelDate().toString()));
        bookingTable.getColumns().add(col("Seat", b -> b.getSeat().getSeatNumber()));
        bookingTable.getColumns().add(col("Paid (EGP)", b -> String.format("%,.2f EGP", b.getPaidAmount())));
        bookingTable.getColumns().add(col("Payment", Booking::getPaymentName));
        bookingTable.getColumns().add(col("Status", b -> b.isCancelled() ? "Cancelled" : "Confirmed"));
    }

    private BorderPane buildFlightsPane() {
        fromField.setPrefColumnCount(7);
        toField.setPrefColumnCount(7);
        fromField.setOnAction(e -> search());
        toField.setOnAction(e -> search());
        sortBox.getItems().addAll("Price", "Departure time", "Duration");
        sortBox.getSelectionModel().selectFirst();

        Button searchBtn = new Button("Search");
        Button sortBtn = new Button("Sort");
        Button bookBtn = new Button("Book selected flight");
        searchBtn.setOnAction(e -> search());
        sortBtn.setOnAction(e -> sort());
        bookBtn.setOnAction(e -> book());

        paint(searchBtn, "#CE1126");
        paint(sortBtn, "#111111");
        paint(bookBtn, "#8C0B19");

        FlowPane top = new FlowPane(8, 8,
                new Label("From:"), fromField,
                new Label("To:"), toField,
                new Label("Date:"), datePicker,
                searchBtn,
                new Label("Sort by:"), sortBox, sortBtn);
        top.setPadding(new Insets(8));
        top.setRowValignment(javafx.geometry.VPos.CENTER);
        top.getStyleClass().add("top-bar");

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setCenter(flightTable);
        pane.setBottom(bookBtn);
        BorderPane.setMargin(bookBtn, new Insets(8));
        return pane;
    }

    private BorderPane buildBookingsPane() {
        bookingSearchField.setPromptText("Search ID, passenger, flight, or seat...");
        bookingSearchField.setPrefColumnCount(20);
        bookingSearchField.textProperty().addListener((obs, oldV, newV) -> applyBookingFilter());

        Button resetBtn = new Button("Clear");
        resetBtn.setOnAction(e -> {
            bookingSearchField.clear();
            applyBookingFilter();
        });
        paint(resetBtn, "#111111");

        FlowPane top = new FlowPane(8, 8,
                new Label("Manage Bookings:"),
                bookingSearchField,
                resetBtn);
        top.setPadding(new Insets(8));
        top.setRowValignment(javafx.geometry.VPos.CENTER);
        top.getStyleClass().add("top-bar");

        Button viewTicketBtn = new Button("View Ticket");
        Button exportPngBtn = new Button("Download PNG");
        Button exportPdfBtn = new Button("Download PDF");
        Button cancelBtn = new Button("Cancel selected booking");

        viewTicketBtn.setOnAction(e -> viewSelectedTicket());
        exportPngBtn.setOnAction(e -> exportTicketPng(getSelectedBookingOrAlert()));
        exportPdfBtn.setOnAction(e -> exportTicketPdf(getSelectedBookingOrAlert()));
        cancelBtn.setOnAction(e -> cancel());

        paint(viewTicketBtn, "#111111");
        paint(exportPngBtn, "#CE1126");
        paint(exportPdfBtn, "#8C0B19");
        paint(cancelBtn, "#333333");

        HBox bottomBar = new HBox(10, viewTicketBtn, exportPngBtn, exportPdfBtn, cancelBtn);
        bottomBar.setPadding(new Insets(8));
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setCenter(bookingTable);
        pane.setBottom(bottomBar);
        return pane;
    }

    private void applyBookingFilter() {
        String q = bookingSearchField.getText() == null ? "" : bookingSearchField.getText().trim().toLowerCase();
        List<Booking> all = controller.getBookings();
        if (q.isEmpty()) {
            bookingTable.setItems(FXCollections.observableArrayList(all));
        } else {
            List<Booking> filtered = all.stream().filter(b ->
                    String.valueOf(b.getId()).contains(q)
                            || b.getPassenger().getName().toLowerCase().contains(q)
                            || b.getFlight().toString().toLowerCase().contains(q)
                            || b.getSeat().getSeatNumber().toLowerCase().contains(q)
            ).collect(Collectors.toList());
            bookingTable.setItems(FXCollections.observableArrayList(filtered));
        }
        bookingTable.refresh();
    }

    private Booking getSelectedBookingOrAlert() {
        Booking b = bookingTable.getSelectionModel().getSelectedItem();
        if (b == null) {
            showError("Please select a booking first");
        }
        return b;
    }

    private void search() {
        try {
            controller.search(fromField.getText(), toField.getText());
            refreshFlights();
        } catch (AirlineException ex) {
            showError(ex.getMessage());
        }
    }

    private void sort() {
        controller.sort(sortBox.getSelectionModel().getSelectedIndex());
        refreshFlights();
    }

    private void showPaymentDone(String message) {
        StackPane card = new StackPane();
        card.setMinSize(0, 0);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        card.setStyle("-fx-background-color: #111111;");

        Image img = loadLocalImage(PAYMENT_IMAGE_PATH);
        if (img != null && !img.isError()) {
            ImageView view = new ImageView(img);
            view.setPreserveRatio(false);
            view.setSmooth(true);
            view.setOpacity(0.85);
            view.fitWidthProperty().bind(card.widthProperty());
            view.fitHeightProperty().bind(card.heightProperty());
            card.getChildren().add(view);
        } else {
            Label check = new Label("\u2713");
            check.setStyle("-fx-font-size: 80px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane circle = new StackPane(check);
            circle.setStyle("-fx-background-color: #2E9E4F; -fx-background-radius: 100;");
            circle.setPrefSize(130, 130);
            circle.setMaxSize(130, 130);
            card.getChildren().add(circle);
        }

        Label text = new Label(message + "\nTo download your boarding pass (PNG / PDF), open the Bookings tab.");
        text.setStyle("-fx-background-color: rgba(255,255,255,0.94);"
                + " -fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-text-fill: #111111;"
                + " -fx-padding: 10 18;"
                + " -fx-background-radius: 8;"
                + " -fx-border-color: #CE1126;"
                + " -fx-border-radius: 8;");
        text.setWrapText(true);
        StackPane.setAlignment(text, Pos.BOTTOM_CENTER);
        StackPane.setMargin(text, new Insets(18));
        card.getChildren().add(text);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Payment");
        d.setHeaderText(null);
        d.setResizable(true);
        d.getDialogPane().setContent(card);
        d.getDialogPane().getButtonTypes().add(ButtonType.OK);
        d.getDialogPane().setPrefSize(640, 420);
        d.getDialogPane().setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(card, Priority.ALWAYS);
        if (styleUrl != null) d.getDialogPane().getStylesheets().add(styleUrl);
        d.showAndWait();
    }

    private String openSeatMapDialog(Flight flight, LocalDate travelDate) {
        Set<String> takenSeats = new HashSet<>();
        if (systemRef != null) {
            for (Booking existing : systemRef.getBookings()) {
                if (!existing.isCancelled()
                        && existing.getFlight().getFlightNumber().equals(flight.getFlightNumber())
                        && existing.getTravelDate().equals(travelDate)) {
                    takenSeats.add(existing.getSeat().getSeatNumber());
                }
            }
        }
        for (Seat s : flight.getSeats()) {
            if (s.isBooked()) {
                takenSeats.add(s.getSeatNumber());
            }
        }

        Map<String, Seat> seatByCode = new HashMap<>();
        for (Seat s : flight.getSeats()) {
            seatByCode.put(s.getSeatNumber(), s);
        }

        final String[] selected = { null };
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cabin Seat Map - " + flight.getFlightNumber() + " (" + travelDate + ")");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setDisable(true);

        Label selectedInfo = new Label("Green = Available  |  Red = Taken  |  Gold = Selected");
        selectedInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #111111;");

        Label nose = new Label("▲  COCKPIT / FRONT  ▲");
        nose.setMaxWidth(Double.MAX_VALUE);
        nose.setAlignment(Pos.CENTER);
        nose.setPadding(new Insets(6));
        nose.setStyle("-fx-background-color: #111111; -fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-background-radius: 16 16 4 4;");

        List<Button> allButtons = new ArrayList<>();
        VBox cabin = new VBox(7);
        cabin.setPadding(new Insets(10));
        cabin.setAlignment(Pos.CENTER);
        cabin.setStyle("-fx-background-color: #F4F5F7; -fx-background-radius: 14; -fx-border-color: #C09300; -fx-border-width: 2; -fx-border-radius: 14;");
        cabin.getChildren().add(nose);

        List<Seat> businessSeats = flight.getSeats().stream()
                .filter(s -> s instanceof BusinessSeat)
                .collect(Collectors.toList());
        List<Seat> economySeats = flight.getSeats().stream()
                .filter(s -> !(s instanceof BusinessSeat))
                .collect(Collectors.toList());

        if (!businessSeats.isEmpty()) {
            Label bizTitle = new Label("BUSINESS CLASS");
            bizTitle.setStyle("-fx-text-fill: #8C0B19; -fx-font-weight: bold; -fx-font-size: 11px;");
            cabin.getChildren().add(bizTitle);

            int idx = 0;
            int rowNum = 1;
            while (idx < businessSeats.size()) {
                List<Seat> left = new ArrayList<>();
                List<Seat> right = new ArrayList<>();
                for (int i = 0; i < 2 && idx < businessSeats.size(); i++) left.add(businessSeats.get(idx++));
                for (int i = 0; i < 2 && idx < businessSeats.size(); i++) right.add(businessSeats.get(idx++));
                cabin.getChildren().add(buildCabinRow("B" + rowNum++, left, right, takenSeats, selected, okBtn, selectedInfo, allButtons, true));
            }
        }

        if (!economySeats.isEmpty()) {
            Label ecoTitle = new Label("ECONOMY CLASS");
            ecoTitle.setStyle("-fx-text-fill: #111111; -fx-font-weight: bold; -fx-font-size: 11px;");
            cabin.getChildren().add(ecoTitle);

            int idx = 0;
            int rowNum = 1;
            while (idx < economySeats.size()) {
                List<Seat> left = new ArrayList<>();
                List<Seat> right = new ArrayList<>();
                for (int i = 0; i < 3 && idx < economySeats.size(); i++) left.add(economySeats.get(idx++));
                for (int i = 0; i < 3 && idx < economySeats.size(); i++) right.add(economySeats.get(idx++));
                cabin.getChildren().add(buildCabinRow("E" + rowNum++, left, right, takenSeats, selected, okBtn, selectedInfo, allButtons, false));
            }
        }

        Set<String> shownCodes = new HashSet<>();
        businessSeats.forEach(s -> shownCodes.add(s.getSeatNumber()));
        economySeats.forEach(s -> shownCodes.add(s.getSeatNumber()));
        List<Seat> leftover = seatByCode.values().stream()
                .filter(s -> !shownCodes.contains(s.getSeatNumber()))
                .collect(Collectors.toList());
        if (!leftover.isEmpty()) {
            cabin.getChildren().add(buildCabinRow("+", leftover, Collections.emptyList(), takenSeats, selected, okBtn, selectedInfo, allButtons, false));
        }

        Label tail = new Label("▼  REAR / GALLEY  ▼");
        tail.setMaxWidth(Double.MAX_VALUE);
        tail.setAlignment(Pos.CENTER);
        tail.setPadding(new Insets(5));
        tail.setStyle("-fx-background-color: #CE1126; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 4 4 12 12;");
        cabin.getChildren().add(tail);

        ScrollPane scroll = new ScrollPane(cabin);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(390);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox content = new VBox(10, selectedInfo, scroll);
        content.setPadding(new Insets(8));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setMinWidth(520);
        if (styleUrl != null) dialog.getDialogPane().getStylesheets().add(styleUrl);

        Optional<ButtonType> res = dialog.showAndWait();
        return (res.isPresent() && res.get() == ButtonType.OK) ? selected[0] : null;
    }

    private HBox buildCabinRow(String rowTag,
                              List<Seat> leftSeats,
                              List<Seat> rightSeats,
                              Set<String> takenSeats,
                              String[] selected,
                              Button okBtn,
                              Label selectedInfo,
                              List<Button> allButtons,
                              boolean business) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER);

        Label rowLbl = new Label(rowTag);
        rowLbl.setMinWidth(34);
        rowLbl.setStyle("-fx-text-fill: #555555; -fx-font-weight: bold; -fx-font-size: 11px;");
        row.getChildren().add(rowLbl);

        for (Seat s : leftSeats) {
            row.getChildren().add(createCabinSeatButton(s, takenSeats, selected, okBtn, selectedInfo, allButtons, business));
        }

        Label aisle = new Label("AISLE");
        aisle.setMinWidth(46);
        aisle.setAlignment(Pos.CENTER);
        aisle.setStyle("-fx-text-fill: #888888; -fx-font-size: 9px; -fx-font-weight: bold;");
        row.getChildren().add(aisle);

        for (Seat s : rightSeats) {
            row.getChildren().add(createCabinSeatButton(s, takenSeats, selected, okBtn, selectedInfo, allButtons, business));
        }

        return row;
    }

    private Button createCabinSeatButton(Seat seat,
                                         Set<String> takenSeats,
                                         String[] selected,
                                         Button okBtn,
                                         Label selectedInfo,
                                         List<Button> allButtons,
                                         boolean business) {
        String code = seat.getSeatNumber();
        Button btn = new Button(code);
        btn.setPrefSize(business ? 64 : 52, business ? 44 : 38);

        boolean isTaken = takenSeats.contains(code);
        String availableStyle = "-fx-background-color: #1E7E34; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 9 9 3 3; -fx-cursor: hand;";
        String selectedStyle = "-fx-background-color: #111111; -fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-background-radius: 9 9 3 3; -fx-border-color: #C09300; -fx-border-width: 2; -fx-border-radius: 9 9 3 3;";

        if (isTaken) {
            btn.setDisable(true);
            btn.setStyle("-fx-background-color: #CE1126; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 9 9 3 3; -fx-opacity: 0.72;");
        } else {
            btn.setStyle(availableStyle);
            btn.setOnAction(e -> {
                selected[0] = code;
                okBtn.setDisable(false);
                selectedInfo.setText("Selected Seat: " + code + (business ? " (Business)" : " (Economy)"));
                for (Button other : allButtons) {
                    if (!other.isDisabled()) {
                        other.setStyle(availableStyle);
                    }
                }
                btn.setStyle(selectedStyle);
            });
        }

        allButtons.add(btn);
        return btn;
    }

private void book() {
        Flight flight = flightTable.getSelectionModel().getSelectedItem();
        if (flight == null) { showError("Please select a flight first"); return; }

        TextField nameField = new TextField();
        TextField emailField = new TextField();

        DatePicker travelDatePicker = new DatePicker();
        setupDatePicker(travelDatePicker);
        travelDatePicker.setValue(datePicker.getValue() != null ? datePicker.getValue() : MIN_TRAVEL_DATE);

        Label chosenSeatLabel = new Label("None selected");
        chosenSeatLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #111111;");

        Label estimatedPriceLabel = new Label("Estimated Price: -- EGP");
        estimatedPriceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E7E34; -fx-font-size: 13px;");

        Button seatMapBtn = new Button("Open Seat Map");
        paint(seatMapBtn, "#111111");
        seatMapBtn.setOnAction(e -> {
            LocalDate d = travelDatePicker.getValue() != null ? travelDatePicker.getValue() : MIN_TRAVEL_DATE;
            String picked = openSeatMapDialog(flight, d);
            if (picked != null) {
                chosenSeatLabel.setText(picked);
                Seat pickedSeat = flight.getSeats().stream()
                        .filter(s -> s.getSeatNumber().equals(picked))
                        .findFirst()
                        .orElse(null);
                if (pickedSeat != null) {
                    double est = estimateSeatPrice(flight, pickedSeat);
                    estimatedPriceLabel.setText(String.format("Estimated Price: %,.2f EGP", est));
                }
            }
        });

        ComboBox<String> payBox = new ComboBox<>();
        payBox.getItems().addAll("Cash (EGP)", "Credit Card (EGP)");
        payBox.getSelectionModel().selectFirst();

        TextField cardField = new TextField();
        cardField.setDisable(true);
        payBox.setOnAction(e ->
                cardField.setDisable(payBox.getSelectionModel().getSelectedIndex() == 0));

        Label note = new Label("All prices are in Egyptian Pounds (EGP). Final total is calculated on confirmation.");
        note.setStyle("-fx-text-fill: #CE1126; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Name:"), nameField);
        form.addRow(1, new Label("Email:"), emailField);
        form.addRow(2, new Label("Travel Date:"), travelDatePicker);
        form.addRow(3, new Label("Seat Map:"), new HBox(8, seatMapBtn, chosenSeatLabel));
        form.addRow(4, new Label("Price:"), estimatedPriceLabel);
        form.addRow(5, new Label("Payment:"), payBox);
        form.addRow(6, new Label("Card number (16 digits):"), cardField);
        form.add(note, 0, 7, 2, 1);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Book " + flight);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setMinWidth(490);
        if (styleUrl != null) dialog.getDialogPane().getStylesheets().add(styleUrl);

        Optional<ButtonType> result = dialog.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) return;

        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String seatLabel = chosenSeatLabel.getText();
        LocalDate selectedDate = travelDatePicker.getValue() != null ? travelDatePicker.getValue() : MIN_TRAVEL_DATE;

        if ("None selected".equals(seatLabel)) {
            showError("Please choose an available seat from the Seat Map.");
            return;
        }

        try {
            boolean cash = payBox.getSelectionModel().getSelectedIndex() == 0;
            Booking b = controller.book(flight, name, email, selectedDate, seatLabel, cash, cardField.getText());
            showPaymentDone(String.format("Payment received (%,.2f EGP). Confirmed! ID: %d | Date: %s",
                    b.getPaidAmount(), b.getId(), b.getTravelDate()));
            refreshBookings();
        } catch (AirlineException ex) {
            showError(ex.getMessage());
        }
    }

    private VBox buildTicketCard(Booking b) {
        Label header = new Label("EGYPTAIR - ELECTRONIC BOARDING PASS");
        header.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");
        HBox top = new HBox(header);
        top.setPadding(new Insets(12));
        top.setStyle("-fx-background-color: #CE1126; -fx-background-radius: 8 8 0 0;");

        GridPane body = new GridPane();
        body.setHgap(14);
        body.setVgap(8);
        body.setPadding(new Insets(16));
        body.setStyle("-fx-background-color: #FFFFFF;");

        addTicketRow(body, 0, "Booking ID:", "#" + b.getId());
        addTicketRow(body, 1, "Passenger:", b.getPassenger().getName());
        addTicketRow(body, 2, "Email:", b.getPassenger().getEmail());
        addTicketRow(body, 3, "Flight:", b.getFlight().toString());
        addTicketRow(body, 4, "Travel Date:", b.getTravelDate() + " @ " + b.getFlight().getDepartureTime());
        addTicketRow(body, 5, "Seat:", b.getSeat().getSeatNumber() + " (" + b.getSeat().getClass().getSimpleName() + ")");
        addTicketRow(body, 6, "Paid Amount:", String.format("%,.2f EGP", b.getPaidAmount()));
        addTicketRow(body, 7, "Payment:", b.getPaymentName());
        addTicketRow(body, 8, "Status:", b.isCancelled() ? "CANCELLED" : "CONFIRMED");

        Label footer = new Label("Gold Standard Service • EGP Currency");
        footer.setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold;");
        HBox bottom = new HBox(footer);
        bottom.setPadding(new Insets(8, 12, 8, 12));
        bottom.setStyle("-fx-background-color: #111111; -fx-background-radius: 0 0 8 8;");

        VBox card = new VBox(top, body, bottom);
        card.setStyle("-fx-border-color: #C09300; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
        card.setPrefWidth(480);
        return card;
    }

    private void addTicketRow(GridPane grid, int row, String k, String v) {
        Label lk = new Label(k);
        lk.setStyle("-fx-font-weight: bold; -fx-text-fill: #444444;");
        Label lv = new Label(v);
        lv.setStyle("-fx-font-weight: bold; -fx-text-fill: #111111;");
        grid.addRow(row, lk, lv);
    }

    private void viewSelectedTicket() {
        Booking b = getSelectedBookingOrAlert();
        if (b == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Boarding Pass #" + b.getId());
        dialog.getDialogPane().setContent(buildTicketCard(b));
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    private BufferedImage toBufferedImage(WritableImage fxImage) {
        int w = (int) fxImage.getWidth();
        int h = (int) fxImage.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        if (reader == null) return out;
        int[] pixels = new int[w * h];
        reader.getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        out.setRGB(0, 0, w, h, pixels, 0, w);
        return out;
    }

    private BufferedImage renderTicketImage(Booking b) {
        VBox card = buildTicketCard(b);
        new Scene(card);
        card.applyCss();
        card.layout();
        WritableImage fxImage = card.snapshot(new SnapshotParameters(), null);
        return toBufferedImage(fxImage);
    }

    private void exportTicketPng(Booking b) {
        if (b == null) return;
        try {
            BufferedImage buffered = renderTicketImage(b);

            FileChooser fc = new FileChooser();
            fc.setTitle("Save Boarding Pass (PNG)");
            fc.setInitialFileName("BoardingPass_" + b.getId() + ".png");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
            File out = fc.showSaveDialog(primaryStage);
            if (out == null) return;

            ImageIO.write(buffered, "png", out);
            showSuccess("Exported", "Saved PNG boarding pass to:\n" + out.getAbsolutePath());
        } catch (Exception ex) {
            showError("Failed to export PNG: " + ex.getMessage());
        }
    }

    private void exportTicketPdf(Booking b) {
        if (b == null) return;
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Save Boarding Pass (PDF)");
            fc.setInitialFileName("BoardingPass_" + b.getId() + ".pdf");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document", "*.pdf"));
            File out = fc.showSaveDialog(primaryStage);
            if (out == null) return;

            BufferedImage img = renderTicketImage(b);
            byte[] jpegBytes = toJpegBytes(img);

            writeSingleImagePdf(out.toPath(), jpegBytes, img.getWidth(), img.getHeight());
            showSuccess("Exported", "Saved PDF boarding pass to:\n" + out.getAbsolutePath());
        } catch (Exception ex) {
            showError("Failed to export PDF: " + ex.getMessage());
        }
    }

    private byte[] toJpegBytes(BufferedImage src) throws Exception {
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        ImageIO.write(rgb, "jpg", baos);
        return baos.toByteArray();
    }

    private void writeSingleImagePdf(Path target, byte[] jpegBytes, int imgW, int imgH) throws Exception {
        float pageW = 595f;
        float pageH = 842f;
        float margin = 36f;
        float maxW = pageW - 2 * margin;
        float maxH = pageH - 2 * margin;
        float scale = Math.min(maxW / imgW, maxH / imgH);
        float drawW = imgW * scale;
        float drawH = imgH * scale;
        float x = (pageW - drawW) / 2f;
        float y = pageH - margin - drawH;

        String contentStream = String.format(Locale.US,
                "q %.2f 0 0 %.2f %.2f %.2f cm /Im0 Do Q\n", drawW, drawH, x, y);

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        out.write("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));

        offsets.add(out.size());
        out.write("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n".getBytes(StandardCharsets.US_ASCII));

        offsets.add(out.size());
        out.write("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n".getBytes(StandardCharsets.US_ASCII));

        offsets.add(out.size());
        out.write(String.format(Locale.US,
                "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 %.0f %.0f] /Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >> endobj\n",
                pageW, pageH).getBytes(StandardCharsets.US_ASCII));

        offsets.add(out.size());
        out.write(String.format(Locale.US,
                "4 0 obj << /Type /XObject /Subtype /Image /Width %d /Height %d /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length %d >> stream\n",
                imgW, imgH, jpegBytes.length).getBytes(StandardCharsets.US_ASCII));
        out.write(jpegBytes);
        out.write("\nendstream endobj\n".getBytes(StandardCharsets.US_ASCII));

        byte[] contentBytes = contentStream.getBytes(StandardCharsets.US_ASCII);
        offsets.add(out.size());
        out.write(String.format(Locale.US, "5 0 obj << /Length %d >> stream\n", contentBytes.length)
                .getBytes(StandardCharsets.US_ASCII));
        out.write(contentBytes);
        out.write("endstream endobj\n".getBytes(StandardCharsets.US_ASCII));

        int xrefStart = out.size();
        out.write(String.format(Locale.US, "xref\n0 %d\n0000000000 65535 f \n", offsets.size() + 1)
                .getBytes(StandardCharsets.US_ASCII));
        for (int off : offsets) {
            out.write(String.format(Locale.US, "%010d 00000 n \n", off).getBytes(StandardCharsets.US_ASCII));
        }
        out.write(String.format(Locale.US,
                "trailer << /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n",
                offsets.size() + 1, xrefStart).getBytes(StandardCharsets.US_ASCII));

        Files.write(target, out.toByteArray());
    }

    private void cancel() {
        Booking b = getSelectedBookingOrAlert();
        if (b == null) return;
        Optional<ButtonType> sure = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking " + b.getId() + "?").showAndWait();
        if (!sure.isPresent() || sure.get() != ButtonType.OK) return;
        try {
            controller.cancel(b.getId());
            refreshBookings();
            showSuccess("Booking Cancelled", "Booking " + b.getId() + " has been cancelled.");
        } catch (AirlineException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshFlights() {
        flightTable.setItems(FXCollections.observableArrayList(controller.getShownFlights()));
        flightTable.refresh();
    }

    private void refreshBookings() {
        applyBookingFilter();
    }

    private void showError(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message);
        a.setTitle("Error");
        a.setHeaderText("Operation Failed");
        styleDialog(a, "error-dialog");
        a.showAndWait();
    }

    private void showSuccess(String header, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setTitle("Booking Update");
        a.setHeaderText(header);
        styleDialog(a, "success-dialog");
        a.showAndWait();
    }

    private void styleDialog(Alert a, String styleClass) {
        if (styleUrl != null) a.getDialogPane().getStylesheets().add(styleUrl);
        a.getDialogPane().getStyleClass().add(styleClass);
    }

    private void paint(Button b, String color) {
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-background-radius: 8; -fx-cursor: hand; -fx-border-color: #C09300; -fx-border-radius: 8;");
    }

    private StackPane buildBackground() {
        StackPane bg = new StackPane();
        bg.setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "#CE1126 0%, #CE1126 33.3%, "
                + "#FFFFFF 33.3%, #FFFFFF 66.6%, "
                + "#111111 66.6%, #111111 100%);");

        Image planeImg = loadLocalImage(PLANE_IMAGE_PATH);
        if (planeImg != null && !planeImg.isError()) {
            ImageView planeView = new ImageView(planeImg);
            planeView.setPreserveRatio(true);
            planeView.setSmooth(true);
            planeView.fitWidthProperty().bind(bg.widthProperty());
            planeView.fitHeightProperty().bind(bg.heightProperty());
            planeView.setOpacity(0.35);
            bg.setMinSize(0, 0);
            bg.getChildren().add(planeView);
        } else {
            SVGPath plane = new SVGPath();
            plane.setContent("M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z");
            plane.setFill(Color.web("#C09300", 0.35));
            plane.setScaleX(14);
            plane.setScaleY(14);
            plane.setRotate(40);
            StackPane.setAlignment(plane, Pos.CENTER_RIGHT);
            StackPane.setMargin(plane, new Insets(0, 120, 0, 0));
            bg.getChildren().add(plane);
        }
        return bg;
    }

    private Image loadLocalImage(String imagePath) {
    try {
        java.net.URL url = getClass().getResource(imagePath);

        if (url == null) {
            System.out.println("Image not found: " + imagePath);
            return null;
        }

        Image image = new Image(url.toExternalForm(), false);

        if (image.isError()) {
            System.out.println("Error loading image: " + imagePath);
            return null;
        }

        return image;

    } catch (Exception e) {
        System.out.println("Error loading image: " + e.getMessage());
        return null;
    }
}


    private String loadStyle() {
        String css = String.join("\n",
            ".tab-pane > .tab-header-area > .tab-header-background { -fx-background-color: #111111; }",
            ".tab-pane .tab { -fx-background-color: #FFFFFF; -fx-background-radius: 8 8 0 0; }",
            ".tab-pane .tab:selected { -fx-background-color: #CE1126; }",
            ".tab-pane .tab .tab-label { -fx-text-fill: #111111; -fx-font-weight: bold; -fx-font-size: 14px; }",
            ".tab-pane .tab:selected .tab-label { -fx-text-fill: #FFFFFF; }",
            ".top-bar { -fx-background-color: rgba(17,17,17,0.92); -fx-background-radius: 10; -fx-border-color: #C09300; -fx-border-radius: 10; }",
            ".top-bar .label { -fx-text-fill: #FFFFFF; -fx-font-weight: bold; }",
            ".table-view { -fx-background-color: transparent; }",
            ".table-row-cell { -fx-background-color: rgba(255,255,255,0.88); -fx-text-fill: #111111; }",
            ".table-row-cell:odd { -fx-background-color: rgba(242,242,242,0.88); }",
            ".table-view .column-header-background { -fx-background-color: #111111; }",
            ".table-view .column-header, .table-view .filler { -fx-background-color: #111111; }",
            ".table-view .column-header .label { -fx-text-fill: #FFFFFF; -fx-font-weight: bold; }",
            ".table-row-cell:selected { -fx-background-color: #CE1126; }",
            ".table-row-cell:selected .table-cell { -fx-text-fill: #FFFFFF; }",
            ".error-dialog { -fx-background-color: #FDE6E0; }",
            ".error-dialog .header-panel { -fx-background-color: #111111; }",
            ".error-dialog .header-panel .label { -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 16px; }",
            ".success-dialog { -fx-background-color: #FFFFFF; }",
            ".success-dialog .header-panel { -fx-background-color: #CE1126; }",
            ".success-dialog .header-panel .label { -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 18px; }");
        try {
            Path f = Files.createTempFile("egypt-airline-style", ".css");
            Files.write(f, css.getBytes(StandardCharsets.UTF_8));
            f.toFile().deleteOnExit();
            return f.toUri().toString();
        } catch (java.io.IOException e) {
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
    private double estimateSeatPrice(Flight flight, Seat seat) {
        double base = flight.getBasePrice();
        if (flight instanceof InternationalFlight) {
            base *= 1.15;
        } else if (flight instanceof DomesticFlight) {
            base *= 1.05;
        }
        if (seat instanceof BusinessSeat) {
            base *= 1.8;
        }
        return base;
    }
}