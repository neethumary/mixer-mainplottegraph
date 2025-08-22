package com.example.app;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.*;

public class MainApp extends Application {

    private static final int ROWS_PER_PAGE = 10;
    private final BatchRunDAO dao = new BatchRunDAO();
    private ObservableList<BatchRun> data;

    private TableView<BatchRun> table;
    private LineChart<String, Number> chart;

    private static final List<String> DAYS = Arrays.asList(
            "Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"
    );

    @Override
    public void start(Stage stage) {
        data = FXCollections.observableArrayList(dao.getAll());
        table = buildTable();
        updatePage(0);

        Pagination pagination = new Pagination(Math.max(1, (int)Math.ceil((double)data.size()/ROWS_PER_PAGE)), 0);
        pagination.setPageFactory(i -> { updatePage(i); return new VBox(); });

        Label title = new Label("Batch Run");
        title.setFont(new Font("Arial", 28));
        title.setStyle("-fx-font-weight:bold; -fx-text-fill:#2a2a2a;");

        Button addBtn = new Button("Add Batch");
        addBtn.setStyle("-fx-background-color:#2196F3; -fx-text-fill:white;");
        addBtn.setOnAction(e -> onAdd(pagination));

        Button delBtn = new Button("Delete Batch");
        delBtn.setStyle("-fx-background-color:#f44336; -fx-text-fill:white;");
        delBtn.setOnAction(e -> onDelete(pagination));

        HBox btns = new HBox(10, addBtn, delBtn);
        btns.setPadding(new Insets(0,0,10,0));

        VBox left = new VBox(12, title, btns, table, pagination);
        left.setPadding(new Insets(30,40,30,40));
        left.setStyle("-fx-background-color:#f8f8f8;");
        left.setPrefWidth(700);

        // Right panel (icon + title + chart + “duration in sec” under each day)
        VBox right = new VBox(15);
        right.setPadding(new Insets(30,40,30,40));
        right.setStyle("-fx-background-color:white;");

        Rectangle icon = new Rectangle(48,48);
        icon.setArcWidth(16); icon.setArcHeight(16); icon.setFill(Color.web("#4CAF50"));
        Text iconTxt = new Text("\uD83D\uDCCB");
        iconTxt.setFont(new Font(28)); iconTxt.setFill(Color.WHITE);
        StackPane iconPane = new StackPane(icon, iconTxt);

        Label rtTitle = new Label("Batch Run Duration Details");
        rtTitle.setFont(new Font("Arial", 22));
        rtTitle.setStyle("-fx-font-weight:bold; -fx-text-fill:#2a2a2a;");

        CategoryAxis x = new CategoryAxis();
        x.setCategories(FXCollections.observableArrayList(DAYS));
        x.setLabel("Day of Week");
        NumberAxis y = new NumberAxis();
        y.setLabel("Duration (seconds)");

        chart = new LineChart<>(x, y);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(440);

        GridPane sub = new GridPane();
        sub.setHgap(18); sub.setVgap(8);
        int col = 0;
        for (String d : DAYS) {
            VBox v = new VBox(new Label(d + ":"), new Label("duration in sec"));
            ((Label)v.getChildren().get(0)).setStyle("-fx-font-weight:bold;");
            sub.add(v, col++, 0);
        }

        right.getChildren().addAll(iconPane, rtTitle, chart, sub);

        // Multi-select selection -> plot/keep lines
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        table.getSelectionModel().getSelectedItems().addListener(
                (javafx.collections.ListChangeListener<BatchRun>) c -> rebuildChart()
        );

        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.62);

        stage.setTitle("Batch Run Viewer");
        stage.setScene(new Scene(new BorderPane(split), 1150, 680));
        stage.show();
    }

    private TableView<BatchRun> buildTable() {
        TableView<BatchRun> t = new TableView<>();
        t.getColumns().addAll(
                col("ID","id",60),
                col("Name","name",110),
                col("Monday (sec)","monday",120),
                col("Tuesday (sec)","tuesday",120),
                col("Wednesday (sec)","wednesday",140),
                col("Thursday (sec)","thursday",130),
                col("Friday (sec)","friday",120),
                col("Saturday (sec)","saturday",130),
                col("Sunday (sec)","sunday",120),
                col("Comment","comment",180)
        );
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(440);
        return t;
    }

    private <T> TableColumn<BatchRun, T> col(String title, String prop, double minWidth){
        TableColumn<BatchRun, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setMinWidth(minWidth);
        return c;
    }

    private void updatePage(int index) {
        int from = index * ROWS_PER_PAGE;
        int to   = Math.min(from + ROWS_PER_PAGE, data.size());
        table.setItems(FXCollections.observableArrayList(data.subList(Math.max(0, from), Math.max(from, to))));
    }

    private void onAdd(Pagination pagination) {
        Dialog<BatchRun> d = new Dialog<>();
        d.setTitle("Add Batch Run");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(20,20,10,10));

        TextField name = new TextField(suggestName());
        TextField mon = new TextField(), tue = new TextField(), wed = new TextField(),
                thu = new TextField(), fri = new TextField(), sat = new TextField(), sun = new TextField();
        TextField comment = new TextField();

        Button random = new Button("Fill Random");
        random.setOnAction(ev -> {
            BatchRun r = dao.random(name.getText().isBlank()? suggestName(): name.getText().trim());
            mon.setText(String.valueOf(r.getMonday())); tue.setText(String.valueOf(r.getTuesday()));
            wed.setText(String.valueOf(r.getWednesday())); thu.setText(String.valueOf(r.getThursday()));
            fri.setText(String.valueOf(r.getFriday())); sat.setText(String.valueOf(r.getSaturday()));
            sun.setText(String.valueOf(r.getSunday())); if (comment.getText().isBlank()) comment.setText("Random sample");
        });

        int row=0;
        g.add(new Label("Name:"),0,row); g.add(name,1,row++);
        g.add(new Label("Monday (sec):"),0,row); g.add(mon,1,row++);
        g.add(new Label("Tuesday (sec):"),0,row); g.add(tue,1,row++);
        g.add(new Label("Wednesday (sec):"),0,row); g.add(wed,1,row++);
        g.add(new Label("Thursday (sec):"),0,row); g.add(thu,1,row++);
        g.add(new Label("Friday (sec):"),0,row); g.add(fri,1,row++);
        g.add(new Label("Saturday (sec):"),0,row); g.add(sat,1,row++);
        g.add(new Label("Sunday (sec):"),0,row); g.add(sun,1,row++);
        g.add(new Label("Comment:"),0,row); g.add(comment,1,row++);
        g.add(random,1,row);

        d.getDialogPane().setContent(g);

        d.setResultConverter(b -> {
            if (b != ButtonType.OK) return null;
            try {
                return new BatchRun(0, name.getText().trim(),
                        Integer.parseInt(mon.getText().trim()),
                        Integer.parseInt(tue.getText().trim()),
                        Integer.parseInt(wed.getText().trim()),
                        Integer.parseInt(thu.getText().trim()),
                        Integer.parseInt(fri.getText().trim()),
                        Integer.parseInt(sat.getText().trim()),
                        Integer.parseInt(sun.getText().trim()),
                        comment.getText().trim());
            } catch (Exception ex) {
                alert("Please enter valid integers for all days.");
                return null;
            }
        });

        d.showAndWait().ifPresent(br -> {
            int id = dao.add(br);
            if (id > 0) {
                data.setAll(dao.getAll());
                updatePage(0);
                pagination.setPageCount(Math.max(1, (int)Math.ceil((double)data.size()/ROWS_PER_PAGE)));
                alert("Batch added (ID: "+id+").");
            } else alert("Failed to add batch.");
        });
    }

    private void onDelete(Pagination pagination) {
        BatchRun sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { alert("Select a batch to delete."); return; }
        Alert ask = new Alert(Alert.AlertType.CONFIRMATION, "Delete batch ID "+sel.getId()+"?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> r = ask.showAndWait();
        if (r.isPresent() && r.get()==ButtonType.YES) {
            if (dao.delete(sel.getId())) {
                data.setAll(dao.getAll());
                updatePage(0);
                pagination.setPageCount(Math.max(1, (int)Math.ceil((double)data.size()/ROWS_PER_PAGE)));
                rebuildChart();
                alert("Deleted successfully.");
            } else alert("Delete failed.");
        }
    }

    private void rebuildChart() {
        chart.getData().clear();
        for (BatchRun br : table.getSelectionModel().getSelectedItems()) {
            XYChart.Series<String, Number> s = new XYChart.Series<>();
            s.setName(br.getName());
            s.getData().add(new XYChart.Data<>("Monday", br.getMonday()));
            s.getData().add(new XYChart.Data<>("Tuesday", br.getTuesday()));
            s.getData().add(new XYChart.Data<>("Wednesday", br.getWednesday()));
            s.getData().add(new XYChart.Data<>("Thursday", br.getThursday()));
            s.getData().add(new XYChart.Data<>("Friday", br.getFriday()));
            s.getData().add(new XYChart.Data<>("Saturday", br.getSaturday()));
            s.getData().add(new XYChart.Data<>("Sunday", br.getSunday()));
            chart.getData().add(s);
        }
    }

    private void alert(String m){
        Alert a = new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private String suggestName() {
        // Batch A/B/C… based on existing names
        Set<String> names = new HashSet<>();
        for (BatchRun b : data) names.add(b.getName());
        char next='A';
        while (names.contains("Batch "+next)) next++;
        return "Batch " + next;
    }

    public static void main(String[] args) { launch(args); }
}
