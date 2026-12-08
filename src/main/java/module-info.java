module cl.duoc.trekrent {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.trekrent to javafx.fxml;
    opens cl.duoc.trekrent.controlador to javafx.fxml;
    opens cl.duoc.trekrent.modelo to javafx.base, javafx.fxml;

    exports cl.duoc.trekrent;
    exports cl.duoc.trekrent.controlador;
    exports cl.duoc.trekrent.modelo;
    exports cl.duoc.trekrent.dao;
    exports cl.duoc.trekrent.repository;
    exports cl.duoc.trekrent.conexion;
    exports cl.duoc.trekrent.excepcion;
}