module cz.vse.adventurabraa13 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.management.jfr;
    requires javafx.web;
    requires javafx.media;

    opens cz.vse.adventurabraa13.main to javafx.fxml;
    exports cz.vse.adventurabraa13.main;
}