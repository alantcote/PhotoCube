module io.github.alantcote.photocube {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
	requires fxutilities;
	requires javafx.graphics;
	requires javafx.base;
    opens io.github.alantcote.photocube to javafx.fxml;
    exports io.github.alantcote.photocube;
}