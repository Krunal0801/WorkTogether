package org.example.demo.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;
import org.example.demo.Views.Task;

import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.ResourceBundle;
public class TimeLineController implements Initializable
{
    public TableColumn<Task, String> taskIdColumn;
    public TableColumn<Task, String> taskName;
    public TableColumn<Task, String> SatrtDate;
    public TableColumn<Task, String> EndDAte;
    public TableColumn<Task, String> SubmissionDate;
    public TableView<Task> tableView;
    public ComboBox<String> comboBox;
    public Text UserName;
    public Text ProjectSetting;
    public Button BtnProjecSetting;
    public Button BtnInvitePeople;
    public Button BtnReport;
    public Button BtnBoard;
    public Button BtnBackLog;
    public Button BtnTimeLine;
    public Text ProjectName;
    public String Text;
    public String Project_Name;
    public String Project_Id;
    public String strProjectName;
    public String strProjectId;
    public String UserMail;
    public ComboBox<String> comboBox1;
    public Button BtnSearch;
    public String SM;
    public String TM;

    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        SetAllValues();
        GetUserDate();
        taskIdColumn.setCellValueFactory(new PropertyValueFactory<>("taskId"));
        taskName.setCellValueFactory(new PropertyValueFactory<>("taskName"));
        SatrtDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        EndDAte.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        SubmissionDate.setCellValueFactory(new PropertyValueFactory<>("submissionDate"));
        System.out.println(SM);
        System.out.println(TM);
        if (SM.equals("1") && TM.equals("0"))
        {
            comboBox1.setDisable(false);
            BtnSearch.setDisable(false);

        }
        else if(SM.equals("0") && TM.equals("1"))
        {
            comboBox1.setDisable(true);
            BtnSearch.setDisable(true);
        }

        // Load sample data into the table
        try {
            tableView.setItems(getTasks());
            BtnSearch.setOnAction(actionEvent -> {
                try {
                    tableView.setItems(getTasks());
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Unexpected Error Occured!!!");
            alert.showAndWait();
        }

    }
    public  void GetUserDate()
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
              //System.out.println(Project_Name);
              Project_Id = rs.getString("project_id");
              //System.out.println(Project_Id);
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
    public ObservableList<Task> getTasks() throws ClassNotFoundException, SQLException {
        String strTask="";
        String strTaskStatus="";
        String strStartDAte="";
        String strEndDate="";
        String strActualDate="";
        String SelectedUser =comboBox1.getValue();
        System.out.println(SelectedUser);
        ObservableList<Task> tasks = FXCollections.observableArrayList();
        Class.forName("oracle.jdbc.driver.OracleDriver");
        Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
        String SqlSp="{call USP_WT_Get_Timeline_USER_Task(?,?,?,?,?)}";
        CallableStatement cs = con.prepareCall(SqlSp);
        cs.setString(1,Project_Name);
        cs.setString(2,Project_Id);
        cs.setString(3,UserMail);
        cs.setString(4,SelectedUser);
        cs.registerOutParameter(5, OracleTypes.CURSOR);
        cs.execute();
        ResultSet rs = (ResultSet) cs.getObject(5);
        while (rs.next())
        {

            strTask=rs.getString("Task");
            strTaskStatus=rs.getString("project_status");
            strStartDAte=rs.getString("created_date");
            strEndDate=rs.getString("submission_date");
            strActualDate=rs.getString("actual_submitted_date");
            tasks.add(new Task(strTask,strTaskStatus,strStartDAte , strEndDate,strActualDate));

        }
        return tasks;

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
                SM=rs.getString("SM");
                TM=rs.getString("TM");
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
            comboBox1.setItems(FXCollections.observableArrayList(Arr));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

}

