package org.example.practica2_javafx;

import com.dlsc.formsfx.view.controls.SimpleIntegerControl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.time.LocalDate;

public class HelloController {

    static Connection conexion;

    public Button insertarButton;
    public TextField nombreTextField;
    public DatePicker fechaDatePicker;
    public TextField niaTextField;
    public Button guardarButton;
    public Label textoLabel;
    public TableView<Estudiante> estudiantesTableView;
    public TableColumn<Estudiante, Integer> niaTableColumn;
    public TableColumn<Estudiante, String> nombreTableColumn;
    public TableColumn<Estudiante, LocalDate> fechaTableColumn;

    @FXML
    public void initialize() {

        conexion = EstudianteBD.conexion();

        niaTableColumn.setCellValueFactory(datos -> new SimpleIntegerProperty(datos.getValue().getNia()).asObject());
        nombreTableColumn.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        fechaTableColumn.setCellValueFactory(datos ->
                new ReadOnlyObjectWrapper<>(datos.getValue().getFecha_nacimiento())
        );

        estudiantesTableView.setItems(EstudianteBD.consulta(conexion));
    }

    public void eliminarClickButton() {
        Estudiante seleccionado = estudiantesTableView.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            textoLabel.setText("No hay nada seleccionado.");
        } else {
            EstudianteBD.eliminar(conexion,seleccionado);
            textoLabel.setText("Estudiante borrado");
        }

        estudiantesTableView.setItems(EstudianteBD.consulta(conexion));
    }

    public void editarClickButton() {
        Estudiante seleccionado = estudiantesTableView.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            textoLabel.setText("No hay nada seleccionado.");
        } else {
            insertarButton.setDisable(true);
            niaTextField.setDisable(true);
            guardarButton.setDisable(false);
            niaTextField.setText(seleccionado.getNia().toString());
            nombreTextField.setText(seleccionado.getNombre());
            fechaDatePicker.setValue(seleccionado.getFecha_nacimiento());
            //EstudianteBD.editar(conexion);
            textoLabel.setText("Estudiante editado");
        }
    }

    public void insertarClickButton() {
        Integer nia = Integer.parseInt(niaTextField.getText());
        String nombre = nombreTextField.getText();
        LocalDate fecha_nacimiento = fechaDatePicker.getValue();
        EstudianteBD.insertar(conexion, new Estudiante(nia,nombre,fecha_nacimiento));
        niaTextField.clear();
        nombreTextField.clear();
        fechaDatePicker.setValue(null);

    }

    public void guardarClickButton() {
        Integer nia = Integer.parseInt(niaTextField.getText());
        String nombre = nombreTextField.getText();
        LocalDate fecha_nacimiento = fechaDatePicker.getValue();
        EstudianteBD.modificar(conexion, new Estudiante(nia,nombre,fecha_nacimiento));

        insertarButton.setDisable(false);
        guardarButton.setDisable(true);
        niaTextField.clear();
        nombreTextField.clear();
        niaTextField.setDisable(false);
        fechaDatePicker.setValue(null);

        estudiantesTableView.setItems(EstudianteBD.consulta(conexion));
    }
}
