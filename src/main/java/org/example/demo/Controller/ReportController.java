package org.example.demo.Controller;

import javafx.collections.FXCollections;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.text.Text;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class ReportController implements Initializable
{
    public javafx.scene.chart.BarChart BarChart;
    public ComboBox comboBox;
    public Text ProjectSetting;
    public Button BtnProjecSetting;
    public Button BtnInvitePeople;
    public Button BtnReport;
    public Button BtnBoard;
    public Button BtnBackLog;
    public Button BtnTimeLine;
    public Text ProjectName;
    public Text UserName;
    public String Text;
    public String strProjectName;
    public String strProjectId;
    public String UserMail;
    public String Project_Name;
    public String Project_Id;

    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        SetAllValues();
        GetUserData();
        SetTaskBar();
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
                strProjectName=rs.getString("project_name");
                strProjectId=rs.getString("project_id");
                System.out.println(strProjectName);
                System.out.println(strProjectId);
                ProjectName.setText(strProjectName);
                ProjectSetting.setText("Project / " + strProjectName);
            }
            ResultSet rs1 = (ResultSet) cs.getObject(4);
            while (rs1.next())
            {
                System.out.println(rs1.getString("username"));
                Arr.add(rs1.getString("username"));
            }
            comboBox.setItems(FXCollections.observableArrayList(Arr));
        }
        catch (Exception e)
        {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Unexpected Error Occured!!!");
            alert.showAndWait();
        }
    }

    public void SetTaskBar()
    {
         try
         {
             Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
             UserMail = dataGram.GetUserEmail();
             String UserPassword=dataGram.GetUserPass();
             String DoneCount="";
             String TodoCount="";
             String InProgressCount="";


             Class.forName("oracle.jdbc.driver.OracleDriver");
             Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
             String SqlSp="{call USP_WT_Get_Report_USER_Task(?,?,?,?,?,?)}";
             CallableStatement cs = con.prepareCall(SqlSp);
             cs.setString(1,Project_Name);
             cs.setString(2,Project_Id);
             cs.setString(3,UserMail);
             cs.registerOutParameter(4, OracleTypes.CURSOR);
             cs.registerOutParameter(5, OracleTypes.CURSOR);
             cs.registerOutParameter(6, OracleTypes.CURSOR);
             cs.execute();
             ResultSet rs = (ResultSet) cs.getObject(4);
             while (rs.next())
             {
                  DoneCount = rs.getString("Done");
                 System.out.println(DoneCount);
             }
             ResultSet rs1 = (ResultSet) cs.getObject(5);
             while (rs1.next())
             {
                   InProgressCount = rs1.getString("In_Progress");
                 System.out.println(InProgressCount);
             }
             ResultSet rs2 = (ResultSet) cs.getObject(6);
             while (rs2.next())
             {
                     TodoCount= rs2.getString("TO_DO");
                     System.out.println(TodoCount);
             }

             XYChart.Series series = new XYChart.Series();
             XYChart.Series series1 = new XYChart.Series();
             XYChart.Series series2 = new XYChart.Series();
             series.setName("Task ToDo");
             series1.setName("Task Pending");
             series2.setName("Task Done");
             series.getData().add(new XYChart.Data("ToDO",Double.valueOf(TodoCount)));
             series1.getData().add(new XYChart.Data("In Progress",Double.valueOf(InProgressCount)));
             series2.getData().add(new XYChart.Data("Done",Double.valueOf(DoneCount)));
             BarChart.getData().addAll(series,series1,series2);
             SetAllValues();
         }
         catch (Exception e)
         {
             e.printStackTrace();
         }
    }

    public  void GetUserData()
    {
        try
        {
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

                Project_Name=rs.getString("project_name");
                Project_Id = rs.getString("project_id");
            }

        }
        catch (Exception e)
        {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Unexpected Error Occured!!!");
            alert.showAndWait();
        }
    }
}
