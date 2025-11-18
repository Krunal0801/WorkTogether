package org.example.demo.Controller;

import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;
import org.example.demo.Models.Model;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class TMController implements Initializable {
    public Button BtnContinue;
    public TextField txtTeamCode;
    public Text txtEmailid;
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
        String UserEmail=dataGram.GetUserEmail();
        String UserPass=dataGram.GetUserPass();
        String UserProjectName = dataGram.GetProjectName();
        txtEmailid.setText(UserEmail);
        BtnContinue.setOnAction(actionEvent -> CheckProjectId(UserEmail,UserPass,UserProjectName));

    }
    public void CheckProjectId(String userEmail,String Password , String ProjectName)
    {
        try
        {
            String GetProjectId = txtTeamCode.getText();
            System.out.println(GetProjectId);
            String Msg="";
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call usp_wt_check_ProjectId(?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,ProjectName);
            cs.setString(2,GetProjectId);
            cs.setString(3,userEmail);
            cs.setString(4,Password);
            cs.registerOutParameter(5, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(5);
            while (rs.next())
            {
                Msg=rs.getString("MSG");
                System.out.println(Msg);
            }
            if (Msg.equals("SUCCESS"))
            {
                System.out.println("Inside Change");
                Stage stage = (Stage) txtEmailid.getScene().getWindow();
                Model.getInstance().getViewFactory().CloseStage(stage);
                Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Board.fxml");
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setContentText(Msg);
                alert.showAndWait();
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
}
