module org.example.cloudclustercpuscheduling {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens org.example.cloudclustercpuscheduling to javafx.fxml;
}