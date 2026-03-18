module com.example.pokefight {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;

    opens com.example.pokefight to javafx.fxml;

    exports com.example.pokefight;
    exports com.example.pokefight.models;
    exports com.example.pokefight.models.effects;

    opens com.example.pokefight.models to javafx.fxml, com.fasterxml.jackson.databind;
    opens com.example.pokefight.models.effects to javafx.fxml, com.fasterxml.jackson.databind;
    exports com.example.pokefight.models.items;
    opens com.example.pokefight.models.items to com.fasterxml.jackson.databind, javafx.fxml;
}