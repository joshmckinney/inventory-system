package me.joshmckinney.inventory.View_Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import me.joshmckinney.inventory.Model.InHouse;
import me.joshmckinney.inventory.Model.Inventory;
import me.joshmckinney.inventory.Model.Outsourced;
import me.joshmckinney.inventory.Model.Part;

import java.io.IOException;
import java.util.Optional;

public class ModifyPartController {
    private boolean inhouse;
    private boolean outsourced;

    private Part part;

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfName;

    @FXML
    private TextField tfStock;

    @FXML
    private TextField tfPrice;

    @FXML
    private TextField tfMax;

    @FXML
    private TextField tfMin;

    @FXML
    private TextField tfIdentifier;

    @FXML
    private Text selectedPart;

    @FXML
    private RadioButton rbInhouse;

    @FXML
    private RadioButton rbOutsourced;

    @FXML
    private void outsourcedSelected(ActionEvent event) {
        outsourced = true;
        inhouse = false;
        selectedPart.setText("Company Name");
        tfIdentifier.setPromptText("Company Name");
    }

    @FXML
    private void inhouseSelected(ActionEvent event) {
        inhouse = true;
        outsourced = false;
        selectedPart.setText("Machine ID");
        tfIdentifier.setPromptText("Machine ID");
    }

    private int index;
    public int setPartIndex(int partIndex) {
        return index = partIndex;
    }

    @FXML
    private void saveButtonClick(ActionEvent event) throws IOException {
        Stage modifyStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        try {
            int id = Integer.parseInt(tfId.getText());
            String name = tfName.getText();
            int stock = Integer.parseInt(tfStock.getText());
            double price = Double.parseDouble(tfPrice.getText());
            int max = Integer.parseInt(tfMax.getText());
            int min = Integer.parseInt(tfMin.getText());

            if (max < min) { // Check if max is less than min value
                System.out.println("Invalid part entered, not saved.");
                showInvalidPartAlert(modifyStage, "Max value must be above min.",
                        "Please check all min/max fields and try again.");
                return;
            }
            if ((stock < min) || (stock > max)) { // Check if stock is less than max and more than min
                System.out.println("Invalid part entered, not saved.");
                showInvalidPartAlert(modifyStage, "Stock value must be between min and max.",
                        "Please check all fields and try again.");
                return;
            }

            if (rbOutsourced.isSelected()) {
                String companyName = tfIdentifier.getText();
                if (part instanceof Outsourced) {
                    updateCommonFields(part, id, name, stock, price, min, max);
                    ((Outsourced) part).setCompanyName(companyName);
                    System.out.println("Part updated");
                } else {
                    Outsourced updated = new Outsourced(id, name, price, stock, min, max, companyName);
                    replacePartInInventory(updated);
                    System.out.println("InHouse part changed to Outsourced");
                }
            } else {
                int machineId = Integer.parseInt(tfIdentifier.getText());
                if (part instanceof InHouse) {
                    updateCommonFields(part, id, name, stock, price, min, max);
                    ((InHouse) part).setMachineId(machineId);
                    System.out.println("Part updated");
                } else {
                    InHouse updated = new InHouse(id, name, price, stock, min, max, machineId);
                    replacePartInInventory(updated);
                    System.out.println("Outsourced part changed to InHouse");
                }
            }
            modifyStage.close();
        } catch (NumberFormatException ex) {
            System.out.println("Invalid part entered, not saved.");
            showInvalidPartAlert(modifyStage, "Part has missing or invalid data",
                    "Please check all part fields and try again.");
        }
    }

    private void updateCommonFields(Part target, int id, String name, int stock, double price, int min, int max) {
        target.setId(id);
        target.setName(name);
        target.setStock(stock);
        target.setPrice(price);
        target.setMin(min);
        target.setMax(max);
    }

    private void replacePartInInventory(Part replacement) {
        int actualIndex = Inventory.getAllParts().indexOf(part);
        if (actualIndex >= 0) {
            Inventory.updatePart(actualIndex, replacement);
        } else if (index >= 0 && index < Inventory.getAllParts().size()) {
            Inventory.updatePart(index, replacement);
        }
    }

    private void showInvalidPartAlert(Stage owner, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle("Invalid Part");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void cancelButtonClick(ActionEvent event) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        Stage exit = (Stage) ((Node) event.getSource()).getScene().getWindow();
        alert.initOwner(exit);
        alert.setTitle("Cancel Modify Part");
        alert.setHeaderText("Are you sure you wish to cancel?");
        alert.setContentText("All unsaved data will be lost.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK){
            exit.close();
        }
    }

    public void setInPart(InHouse part) {
        this.part = part;
        inhouse = true;
        outsourced = false;
        tfId.setDisable(true);
        tfId.setText(Integer.toString(part.getId()));
        tfName.setText(part.getName());
        tfStock.setText(Integer.toString(part.getStock()));
        tfPrice.setText(Double.toString(part.getPrice()));
        tfMax.setText(Integer.toString(part.getMax()));
        tfMin.setText(Integer.toString(part.getMin()));
        tfIdentifier.setText(Integer.toString(part.getMachineId()));
        selectedPart.setText("Machine ID");
        rbInhouse.setSelected(true);
    }

    public void setOutPart(Outsourced part) {
        this.part = part;
        outsourced = true;
        inhouse = false;
        tfId.setDisable(true);
        tfId.setText(Integer.toString(part.getId()));
        tfName.setText(part.getName());
        tfStock.setText(Integer.toString(part.getStock()));
        tfPrice.setText(Double.toString(part.getPrice()));
        tfMax.setText(Integer.toString(part.getMax()));
        tfMin.setText(Integer.toString(part.getMin()));
        tfIdentifier.setText(part.getCompanyName());
        selectedPart.setText("Company Name");
        rbOutsourced.setSelected(true);
    }
}
