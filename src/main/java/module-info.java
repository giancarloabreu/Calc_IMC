module org.calc_imc {
    requires javafx.controls;
    requires javafx.fxml;

    exports com.crudcsv;
    exports com.crudcsv.dao;
    exports com.crudcsv.model;

    opens com.crudcsv to javafx.graphics, javafx.fxml;
    opens com.crudcsv.dao to javafx.base;
    opens com.crudcsv.model to javafx.base;
}