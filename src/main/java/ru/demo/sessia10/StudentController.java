package ru.demo.sessia10;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.demo.sessia10.model.Student;
import ru.demo.sessia10.repository.StudentDao;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StudentController implements Initializable {

    @FXML public TableColumn<Student, String> numberpp;
    @FXML public TableColumn<Student, String> groupCode;
    @FXML public TableColumn<Student, String> fullName;
    @FXML public TableColumn<Student, Integer> scholarshipAmount;
    @FXML public TableView<Student> tableView;
    @FXML private TextField searchFullNameField;
    @FXML private TextField scholarshipFromField;
    @FXML private TextField scholarshipToField;
    @FXML private ComboBox<String> sortComboBox;

    private StudentDao studentDao = new StudentDao();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCellTable();
        initSortComboBox();
        setupListeners();
        filterData();
    }

    private void setCellTable() {
        numberpp.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        groupCode.setCellValueFactory(new PropertyValueFactory<>("groupCode"));
        scholarshipAmount.setCellValueFactory(new PropertyValueFactory<>("scholarshipAmount"));
    }

    private void initSortComboBox() {
        sortComboBox.getItems().addAll("Без сортировки", "По возрастанию", "По убыванию");
        sortComboBox.setValue("Без сортировки");
    }

    private void setupListeners() {
        searchFullNameField.textProperty().addListener((obs, old, val) -> filterData());
        scholarshipFromField.textProperty().addListener((obs, old, val) -> filterData());
        scholarshipToField.textProperty().addListener((obs, old, val) -> filterData());
        sortComboBox.valueProperty().addListener((obs, old, val) -> filterData());
    }

    private void filterData() {
        List<Student> students = studentDao.findAll();

        // Поиск по ФИО
        String searchText = searchFullNameField.getText();
        if (searchText != null && !searchText.isEmpty()) {
            students = students.stream()
                    .filter(s -> s.getFullName() != null && s.getFullName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Фильтрация по стипендии (от)
        String fromText = scholarshipFromField.getText();
        if (fromText != null && !fromText.isEmpty()) {
            try {
                int from = Integer.parseInt(fromText);
                students = students.stream()
                        .filter(s -> s.getScholarshipAmount() >= from)
                        .collect(Collectors.toList());
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: размер стипендии должен быть числом");
            }
        }

        // Фильтрация по стипендии (до)
        String toText = scholarshipToField.getText();
        if (toText != null && !toText.isEmpty()) {
            try {
                int to = Integer.parseInt(toText);
                students = students.stream()
                        .filter(s -> s.getScholarshipAmount() <= to)
                        .collect(Collectors.toList());
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: размер стипендии должен быть числом");
            }
        }

        // Сортировка по шифру группы
        String sortValue = sortComboBox.getValue();
        if (sortValue != null) {
            if (sortValue.equals("По возрастанию")) {
                students.sort((s1, s2) -> s1.getGroupCode().compareToIgnoreCase(s2.getGroupCode()));
            } else if (sortValue.equals("По убыванию")) {
                students.sort((s1, s2) -> s2.getGroupCode().compareToIgnoreCase(s1.getGroupCode()));
            }
        }

        tableView.getItems().clear();
        tableView.getItems().addAll(students);
    }

    @FXML
    public void onAddClick(ActionEvent event) {
        showAddDialog();
        filterData();
    }

    @FXML
    public void onRemoveClick(ActionEvent event) {
        Student selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для удаления", Alert.AlertType.ERROR);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удаление записи");
        alert.setContentText("Вы действительно хотите удалить студента \"" + selected.getFullName() + "\"?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            studentDao.delete(selected);
            filterData();
            showAlert("Успех", "Запись успешно удалена", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    public void onUpdateClick(ActionEvent event) {
        Student selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для изменения", Alert.AlertType.ERROR);
            return;
        }
        showEditDialog(selected);
        filterData();
    }

    private void showAddDialog() {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Добавление студента");
        dialog.setHeaderText("Введите данные студента");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Фамилия Имя Отчество");
        TextField groupCodeField = new TextField();
        groupCodeField.setPromptText("Шифр группы (6 символов)");
        TextField scholarshipField = new TextField();
        scholarshipField.setPromptText("Размер стипендии");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Шифр группы:"), 0, 1);
        grid.add(groupCodeField, 1, 1);
        grid.add(new Label("Размер стипендии:"), 0, 2);
        grid.add(scholarshipField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int scholarship = Integer.parseInt(scholarshipField.getText());
                    String groupCode = groupCodeField.getText();
                    if (groupCode.length() > 6) {
                        showAlert("Ошибка", "Шифр группы должен быть не более 6 символов", Alert.AlertType.ERROR);
                        return null;
                    }
                    return new Student(fullNameField.getText(), groupCode, scholarship);
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Размер стипендии должен быть числом", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(student -> {
            studentDao.save(student);
            showAlert("Успех", "Студент успешно добавлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showEditDialog(Student student) {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Редактирование студента");
        dialog.setHeaderText("Измените данные студента");

        TextField fullNameField = new TextField(student.getFullName());
        TextField groupCodeField = new TextField(student.getGroupCode());
        TextField scholarshipField = new TextField(String.valueOf(student.getScholarshipAmount()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Шифр группы:"), 0, 1);
        grid.add(groupCodeField, 1, 1);
        grid.add(new Label("Размер стипендии:"), 0, 2);
        grid.add(scholarshipField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int scholarship = Integer.parseInt(scholarshipField.getText());
                    String groupCode = groupCodeField.getText();
                    if (groupCode.length() > 6) {
                        showAlert("Ошибка", "Шифр группы должен быть не более 6 символов", Alert.AlertType.ERROR);
                        return null;
                    }
                    student.setFullName(fullNameField.getText());
                    student.setGroupCode(groupCode);
                    student.setScholarshipAmount(scholarship);
                    return student;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Размер стипендии должен быть числом", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updated -> {
            studentDao.update(updated);
            showAlert("Успех", "Студент успешно обновлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}