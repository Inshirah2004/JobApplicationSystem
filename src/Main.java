import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Main extends Application {

    TextField nameField = new TextField();
    TextField addressField = new TextField();
    TextField phoneField = new TextField();

    RadioButton single = new RadioButton("Single");
    RadioButton married = new RadioButton("Married");
    RadioButton divorced = new RadioButton("Divorced");
    ToggleGroup group = new ToggleGroup();

    DatePicker datePicker = new DatePicker();

    ListView<String> available = new ListView<>();
    ListView<String> selected = new ListView<>();

    TextArea coverArea = new TextArea();
    ImageView imageView = new ImageView();

    File imageFile;
    File coverFile;

    BorderPane root = new BorderPane();

    @Override
    public void start(Stage stage) {

        MenuBar menuBar = createMenu(stage);

        VBox form = createForm(stage);
        root.setTop(menuBar);
        root.setCenter(form);

        Scene scene = new Scene(root, 900, 700);
        stage.setTitle("Job Application");
        stage.setScene(scene);
        stage.show();
    }

    private MenuBar createMenu(Stage stage) {
        MenuBar bar = new MenuBar();

        Menu file = new Menu("File");
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> stage.close());

        Menu help = new Menu("Help");
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setContentText("Job Application System\nDeveloper: Nael");
            a.show();
        });

        file.getItems().add(exit);
        help.getItems().add(about);

        bar.getMenus().addAll(file, help);
        return bar;
    }

    private VBox createForm(Stage stage) {

        nameField.setPromptText("Name");
        addressField.setPromptText("Address");
        phoneField.setPromptText("Phone");

        single.setToggleGroup(group);
        married.setToggleGroup(group);
        divorced.setToggleGroup(group);

        HBox marital = new HBox(10, single, married, divorced);

        // Date Validation
        datePicker.setDayCellFactory(picker -> new DateCell() {
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(date.isAfter(LocalDate.of(2010,1,1)));
            }
        });

        // Skills
        available.setItems(FXCollections.observableArrayList(
                "Java","SQL","HTML","CSS"
        ));

        Button toRight = new Button(">>");
        Button toLeft = new Button("<<");

        toRight.setOnAction(e -> move(available, selected));
        toLeft.setOnAction(e -> move(selected, available));

        HBox skills = new HBox(10,
                new VBox(new Label("Available"), available),
                new VBox(toRight, toLeft),
                new VBox(new Label("Selected"), selected)
        );

        // Image
        Button uploadImg = new Button("Upload Image");
        uploadImg.setOnAction(e -> uploadImage(stage));

        // Cover Letter
        Button uploadTxt = new Button("Upload Cover");
        uploadTxt.setOnAction(e -> uploadCover(stage));

        // Slider
        Slider slider = new Slider(10,30,14);
        slider.valueProperty().addListener((obs,o,n)->
                coverArea.setStyle("-fx-font-size:"+n.intValue()+"px;"));

        // Color
        ColorPicker color = new ColorPicker();
        color.setOnAction(e -> {
            root.setStyle("-fx-background-color:"+toHex(color.getValue()));
        });

        // Buttons
        Button save = new Button("Save");
        Button clear = new Button("Clear");

        save.setOnAction(e -> saveData());
        clear.setOnAction(e -> clearForm());

        VBox layout = new VBox(10,
                nameField,
                addressField,
                phoneField,
                marital,
                datePicker,
                uploadImg,
                imageView,
                skills,
                uploadTxt,
                coverArea,
                slider,
                color,
                save,
                clear
        );

        layout.setPadding(new Insets(15));
        return layout;
    }

    private void move(ListView<String> from, ListView<String> to){
        String s = from.getSelectionModel().getSelectedItem();
        if(s!=null){
            from.getItems().remove(s);
            to.getItems().add(s);
        }
    }

    private void uploadImage(Stage stage){
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images","*.png","*.jpg")
        );
        File f = fc.showOpenDialog(stage);
        if(f!=null){
            imageFile=f;
            imageView.setImage(new Image(f.toURI().toString()));
        }
    }

    private void uploadCover(Stage stage){
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text","*.txt")
        );
        File f = fc.showOpenDialog(stage);
        if(f!=null){
            try{
                coverFile=f;
                String content = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
                coverArea.setText(content);
            }catch(Exception e){}
        }
    }

    private void saveData(){

        if(nameField.getText().isEmpty()){
            alert("Name required");
            return;
        }

        try{
            String fileName = nameField.getText()+"_"+new Random().nextInt(1000)+".txt";
            PrintWriter pw = new PrintWriter(fileName);

            pw.println(nameField.getText());
            pw.println(addressField.getText());
            pw.println(phoneField.getText());
            pw.println(datePicker.getValue());
            pw.println(selected.getItems());
            pw.println(coverArea.getText());

            pw.close();

            alert("Saved Successfully");

        }catch(Exception e){
            alert("Error saving");
        }
    }

    private void clearForm(){
        nameField.clear();
        addressField.clear();
        phoneField.clear();
        coverArea.clear();
        selected.getItems().clear();
    }

    private void alert(String msg){
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setContentText(msg);
        a.show();
    }

    private String toHex(Color c){
        return String.format("#%02X%02X%02X",
                (int)(c.getRed()*255),
                (int)(c.getGreen()*255),
                (int)(c.getBlue()*255));
    }

    public static void main(String[] args){
        launch();
    }
}