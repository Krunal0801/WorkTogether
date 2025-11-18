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
import java.util.Date;
import java.util.ResourceBundle;

public class SMController implements Initializable {
    public TextField txtTeamId;
    public Text txtEmailId;
    public  String ProjName;
    public Button BtnContinue;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
        String UserEmail=dataGram.GetUserEmail();
        String UserPass=dataGram.GetUserPass();
        txtEmailId.setText(UserEmail);
        ProjName=dataGram.GetProjectName();
        String Projectid = generateProjectId(ProjName);
        txtTeamId.setText(Projectid);
        BtnContinue.setOnAction(actionEvent -> UpdateProjectIdInDb(UserEmail,UserPass,ProjName,Projectid));
    }
    public String generateProjectId(String ProjName)
    {
        String ProjId="";
        try
        {

            if (ProjName!=null && ProjName !="")
            {
                for (int i =0;i<ProjName.length();i++)
                {
                    if (i==0 || i==1 || i== ProjName.length()-1 || i== ProjName.length()-2 )
                    {
                        ProjId+= ProjName.charAt(i);
                    }

                }
               ;int key = generateOtp();
                ProjId=ProjId+key;
            }
            else
            {

            }
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
        }
        return  ProjId;

    }
    public int generateOtp()
    {
        int Otp =0;
        int Min = 100;
        int Max = 999;
        try
        {

            Otp = (int)(Math.random()*(Max - Min+1)+Min);
            return Otp;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return Otp;
    };

    public void UpdateProjectIdInDb(String userEmail,String Password,String ProjectName,String ProjectId)
    {
        try
        {
            String Msg="";
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call usp_wt_update_ProjectId(?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,userEmail);
            cs.setString(2,Password);
            cs.setString(3,ProjectName);
            cs.setString(4,ProjectId);
            cs.registerOutParameter(5, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(5);
            while (rs.next())
            {
                Msg=rs.getString("Msg");
                System.out.println(Msg);
            }
            if (Msg.equals("UPDATE"))
            {
                System.out.println("Inside Change");
                Stage stage = (Stage) txtTeamId.getScene().getWindow();
                Model.getInstance().getViewFactory().CloseStage(stage);
                Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/SMBoard.fxml");
            }
        }
        catch (Exception e)
        {   e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Unexpected Error Occured!!!");
            alert.showAndWait();
        }
    }

}
