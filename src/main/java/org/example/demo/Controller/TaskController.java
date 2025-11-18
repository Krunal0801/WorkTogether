package org.example.demo.Controller;

import javafx.collections.FXCollections;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class TaskController implements Initializable {
    public Button BtnAdd;
    public ComboBox<String> comboBox1;
    public Text UserName;
    public ComboBox<String> comboBox;
    public TextArea txtTask;
    public DatePicker StartDate;
    public DatePicker EndDate;
    public String Project_Name;
    public String Project_Id;
    public Text ProjectSetting;
    public Button BtnProjecSetting;
    public Button BtnInvitePeople;
    public Button BtnReport;
    public Button BtnBoard;
    public Button BtnBackLog;
    public Button BtnTimeLine;
    public Text ProjectName;
    private String UserMail;
    public String Text;
    public String strProjectName;
    public String strProjectId;

    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        SetAllValues();
        BtnAdd.setOnAction(actionEvent -> AddTask());
    }
    public void SetAllValues()
    {
        try
        {
            ArrayList<String> Arr = new ArrayList<>();
            Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
            UserMail = dataGram.GetUserEmail();
            String UserPassword=dataGram.GetUserPass();


            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call usp_wt_Get_UserData(?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,UserMail);
            cs.setString(2,UserPassword);
            cs.registerOutParameter(3, OracleTypes.CURSOR);
            cs.registerOutParameter(4, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(3);
            while (rs.next())
            {
                UserName.setText("Welcome Back "+rs.getString("username"));
                Project_Name=rs.getString("project_name");
                System.out.println(Project_Name);
                Project_Id = rs.getString("project_id");
                System.out.println(Project_Id);
            }
            ResultSet rs1 = (ResultSet) cs.getObject(4);
            while (rs1.next())
            {
                System.out.println(rs1.getString("username"));
                Arr.add(rs1.getString("username"));
            }
            comboBox.setItems(FXCollections.observableArrayList(Arr));
            comboBox1.setItems(FXCollections.observableArrayList(Arr));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
    public void AddTask()
    {
        try
        {
            String Msg="";
            String Task = txtTask.getText();
            String SelectedUser = comboBox1.getValue();
            System.out.println(SelectedUser);
            String strStartDate = StartDate.getValue().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            System.out.println(strStartDate);
            String strEndDate = StartDate.getValue().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            System.out.println(strEndDate);

            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call USP_WT_INSERT_USER_Task(?,?,?,?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,Task);
            cs.setString(2,Project_Name);
            cs.setString(3,Project_Id);
            cs.setString(4,SelectedUser);
            cs.setString(5,UserMail);
            cs.setString(6,strStartDate);
            cs.setString(7,strEndDate);
            cs.registerOutParameter(8, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(8);
            while (rs.next())
            {
                Msg = rs.getString("MSG");
                System.out.println(Msg);
            }
            if(Msg.equals("SUCCESS"))
            {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Added");
                alert.setContentText("Task Added to "+SelectedUser + " Successfully");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Added");
                alert.setContentText("Something Went Wrong");
                alert.showAndWait();
            }

        }
        catch (Exception e)
        {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Unexpected Error Occured!!!");
            alert.showAndWait();
        }

    }
}
