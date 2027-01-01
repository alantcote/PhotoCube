module io.github.alantcote.photocube {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
	requires fxutilities;
	requires javafx.graphics;
	requires javafx.base;
	requires java.desktop;
    opens io.github.alantcote.photocube to javafx.fxml;
    opens io.github.alantcote.incubator to javafx.fxml;
    exports io.github.alantcote.photocube;
    exports io.github.alantcote.incubator;
}