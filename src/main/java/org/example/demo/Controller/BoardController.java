package org.example.demo.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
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
import java.util.ArrayList;
import java.util.Objects;
import java.util.ResourceBundle;

public class BoardController implements Initializable
{
    @FXML
    public ComboBox<String> comboBox;
    public Text UserName;
    public Button BtnAddTask;
    public Text ProjectName;
    public Button BtnTimeLine;
    public Button BtnBackLog;
    public Button BtnBoard;
    public Button BtnReport;
    public Button BtnInvitePeople;
    public Button BtnProjecSetting;
    //public TextArea txtToDo;
    //public TextArea txtDone;
    //public TextArea txtInProgress;
    public Text ProjectSetting;
    public TitledPane ToDoTitlepane;
    public Button BtnDone;
    public Button BtnInProgrss;
    public String Text;
    public String strProjectName;
    public String strProjectId;
    public String UserMail;
    public TitledPane DoneTitlepane;
    public TitledPane InProgressTitlepane;
    public Button BtnLogOut;
    ListView Area = new ListView<>();
    ListView AreaInProgress = new ListView<>();
    ListView AreaDone = new ListView<>();
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        SetAllValues();
        BtnAddTask.setOnAction(actionEvent -> Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Task.fxml"));
        BtnInProgrss.setOnAction(actionEvent -> UpdateProjectStatus());
        BtnDone.setOnAction(actionEvent -> UpdateProjectTODoneStatus());
        BtnTimeLine.setOnAction(actionEvent ->Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/TimeLine.fxml"));
        BtnBackLog.setOnAction(actionEvent ->Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/BackLog.fxml" ));
        BtnReport.setOnAction(actionEvent ->Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Reports.fxml" ));
        BtnLogOut.setOnAction(actionEvent ->LogOut());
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
            SetToDoTask(UserMail,strProjectName,strProjectId);
            SetInProgressTask(UserMail,strProjectName,strProjectId);
            SetDoneTask(UserMail,strProjectName,strProjectId);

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
    public void SetToDoTask(String EmailId,String ProjectName,String TaskProjectId)
    {
       try
       {
           Area = new ListView<>();
           int Counter=0;
           Class.forName("oracle.jdbc.driver.OracleDriver");
           Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
           String SqlSp="{call USP_WT_GET_USER_TASK(?,?,?,?,?)}";
           CallableStatement cs = con.prepareCall(SqlSp);
           cs.setString(1,ProjectName);
           cs.setString(2,TaskProjectId);
           cs.setString(3,EmailId);
           cs.setString(4,"TO DO");
           cs.registerOutParameter(5, OracleTypes.CURSOR);
           cs.execute();
           ResultSet rs = (ResultSet) cs.getObject(5);
           //ArrayList<TextArea> list = new ArrayList<>();

           while (rs.next())
           {
               Text = (rs.getString("Task"));
               Area.getItems().add(Text);
               Area.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
               ToDoTitlepane.setContent(Area);
           }
       }
       catch (Exception e)
       {
           e.printStackTrace();
       }
    }
    public void SetInProgressTask(String EmailId,String ProjectName,String TaskProjectId)
    {
        try
        {
            AreaInProgress = new ListView<>();
            int Counter=0;
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call USP_WT_GET_USER_TASK(?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,ProjectName);
            cs.setString(2,TaskProjectId);
            cs.setString(3,EmailId);
            cs.setString(4,"In Progress");
            cs.registerOutParameter(5, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(5);
            //ArrayList<TextArea> list = new ArrayList<>();

            while (rs.next())
            {
                Text = (rs.getString("Task"));
                AreaInProgress.getItems().add(Text);
                AreaInProgress.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
                InProgressTitlepane.setContent(AreaInProgress);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
    public void SetDoneTask(String EmailId,String ProjectName,String TaskProjectId)
    {
        try
        {
            AreaDone = new ListView<>();
            int Counter=0;
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call USP_WT_GET_USER_TASK(?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,ProjectName);
            cs.setString(2,TaskProjectId);
            cs.setString(3,EmailId);
            cs.setString(4,"DONE");
            cs.registerOutParameter(5, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(5);
            //ArrayList<TextArea> list = new ArrayList<>();

            while (rs.next())
            {
                Text = (rs.getString("Task"));
                AreaDone.getItems().add(Text);
                AreaDone.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
                DoneTitlepane.setContent(AreaDone);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
    public void UpdateProjectStatus()
    {
         try
         {
             String strTask ="";
              ObservableList<TextArea> list =  Area.getSelectionModel().getSelectedItems();
              for (Object Item :list)
              {
                  //strTask+=String.format("%s%n",(String) Item);
                  strTask = (String) Item;
              }
              System.out.println(strTask);
             Class.forName("oracle.jdbc.driver.OracleDriver");
             Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
             String SqlSp="{call USP_WT_UPDATE_USER_TASK(?,?,?,?,?,?)}";
             CallableStatement cs = con.prepareCall(SqlSp);
             cs.setString(1,strProjectName);
             cs.setString(2,strProjectId);
             cs.setString(3,UserMail);
             cs.setString(4,strTask);
             cs.setString(5,"In Progress");
             cs.registerOutParameter(6, OracleTypes.CURSOR);
             cs.execute();
             ResultSet rs = (ResultSet) cs.getObject(6);
             while (rs.next())
             {
                 String Msg = (rs.getString("MSG"));
                 System.out.println(Msg);
             }
             SetToDoTask(UserMail,strProjectName,strProjectId);
             SetInProgressTask(UserMail,strProjectName,strProjectId);
             SetDoneTask(UserMail,strProjectName,strProjectId);


         } catch (Exception e) {
             e.printStackTrace();
         }
    }

    public void UpdateProjectTODoneStatus()
    {
        try
        {
            String strTask ="";
            ObservableList<TextArea> list =  AreaInProgress.getSelectionModel().getSelectedItems();
            for (Object Item :list)
            {
                //strTask+=String.format("%s%n",(String) Item);
                strTask = (String) Item;
            }
            System.out.println(strTask);
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call USP_WT_UPDATE_USER_TASK(?,?,?,?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,strProjectName);
            cs.setString(2,strProjectId);
            cs.setString(3,UserMail);
            cs.setString(4,strTask);
            cs.setString(5,"DONE");
            cs.registerOutParameter(6, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(6);
            while (rs.next())
            {
                String Msg = (rs.getString("MSG"));
                System.out.println(Msg);
            }
            SetToDoTask(UserMail,strProjectName,strProjectId);
            SetInProgressTask(UserMail,strProjectName,strProjectId);
            SetDoneTask(UserMail,strProjectName,strProjectId);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void LogOut()
    {
        Stage stage = (Stage) ProjectSetting.getScene().getWindow();
        Model.getInstance().getViewFactory().CloseStage(stage);
        Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Login.fxml" );
    }
}
