module ru.demo.sessia10 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.desktop;
    requires java.naming;

    opens ru.demo.sessia10 to javafx.fxml;
    exports ru.demo.sessia10;
    opens ru.demo.sessia10.model to org.hibernate.orm.core, javafx.base;
}