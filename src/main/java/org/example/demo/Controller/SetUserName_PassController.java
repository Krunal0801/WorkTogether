package org.example.demo.Controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;
import org.example.demo.Models.Model;
import org.example.demo.Models.OtpDataGram;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ResourceBundle;

public class SetUserName_PassController implements Initializable {
    public Text txtEmail;
    public Text TxtPId;
    public  TextField txtUserName;
    public TextField TxtProjectName;
    @FXML
    public RadioButton RSM,RTM;
    public Button BtnContinue;
    public PasswordField Pass;
    OtpDataGram dataGram = OtpDataGram.GetInstance();
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        BtnContinue.setOnAction(actionEvent ->InsertUserData());
        txtEmail.setText(dataGram.GetUserEmail());
        //HideContent();
    }
    public  void InsertUserData()
    {
       try
       {
           String strregx="(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!@#$%^&])[A-Za-z0-9!@#$%^&].{8,}";
           if(!Pass.getText().matches(strregx))
           {
               Alert alert = new Alert(Alert.AlertType.ERROR);
               alert.setTitle("Error");
               alert.setContentText("Password must have atleast one digit,one uppercase,one lowercase and one special character");
               alert.showAndWait();
               return;
           }
           String RsmValue="0" ;
           String RtmValue="0";
           if (RSM.isSelected() )
           {
               RsmValue ="1";
           }
           else if(RTM.isSelected()){
               RtmValue="1";
           }
           if (txtUserName.getText()!="" || Pass.getText() !="" || txtEmail.getText()!=""||
           RsmValue != ""|| RtmValue != "" || TxtProjectName.getText()!="")
           {
               Class.forName("oracle.jdbc.driver.OracleDriver");
               Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe", "system", "system");
               String SqlSp = "{call USP_WT_INSERT_USER_DETAILS(?,?,?,?,?,?,?,?,?)}";
               CallableStatement cs = con.prepareCall(SqlSp);
               cs.setString(1, txtUserName.getText());
               cs.setString(2, Pass.getText());
               cs.setString(3, txtEmail.getText());
               cs.setString(4, RsmValue);
               cs.setString(5, RtmValue);
               cs.setString(6, TxtProjectName.getText());
               cs.setString(7, "");
               cs.setString(8, "SoftWareDeveloper");
               cs.registerOutParameter(9, OracleTypes.CURSOR);
               cs.execute();
               Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
               dataGram.SetUserEmail(txtEmail.getText());
               dataGram.SetUserPass(Pass.getText());
               dataGram.SetProjectName(TxtProjectName.getText());
               if (RSM.isSelected()) {

                   OnContinueCilick("/fxml/Test.fxml");
               } else if (RTM.isSelected()) {
                   OnContinueCilick("/fxml/TMTeamCode.fxml");
               }
           }
           else
           {
               Alert alert = new Alert(Alert.AlertType.WARNING);
               alert.setTitle("!");
               alert.setContentText("Kindly enter the mandatory fileds ");
               alert.showAndWait();
               return;
           }

       }
       catch (Exception ex)
       {
           ex.printStackTrace();
           Alert alert = new Alert(Alert.AlertType.ERROR);
           alert.setTitle("Error");
           alert.setContentText("Unexpected Error Occured!!!");
           alert.showAndWait();
       }
    }
    public void OnContinueCilick(String strPath)
    {
        Stage stage = (Stage) TxtProjectName.getScene().getWindow();
        Model.getInstance().getViewFactory().CloseStage(stage);
        Model.getInstance().getViewFactory().MoveToNextPage(strPath);
    }


}
