module isi.diti3.book_management_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires static lombok;
    requires org.hibernate.orm.core;
    requires org.postgresql.jdbc;


    opens isi.diti3.book_management_javafx to javafx.fxml;
    opens isi.diti3.book_management_javafx.entities to org.hibernate.orm.core;
    exports isi.diti3.book_management_javafx;
    exports isi.diti3.book_management_javafx.entities;
    exports isi.diti3.book_management_javafx.controllers;
    opens isi.diti3.book_management_javafx.controllers to javafx.fxml;
}