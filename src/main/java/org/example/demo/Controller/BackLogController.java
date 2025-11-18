package org.example.demo.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;
import org.example.demo.Models.Model;
import org.example.demo.Views.BackLogTask;
import org.example.demo.Views.Task;

import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class BackLogController implements Initializable
{
    public TableColumn<BackLogTask, String> taskIdColumn;
    public TableColumn<BackLogTask, String> taskName;
    public TableColumn<BackLogTask, String> SatrtDate;
    public TableColumn<BackLogTask, String> EndDAte;
    public TableColumn<BackLogTask, String> SubmissionDate;
    public TableView<BackLogTask> tableView;
    public ComboBox comboBox;
    public Text UserName;
    public Text ProjectName;
    public Text ProjectSetting;
    public Button BtnProjecSetting;
    public Button BtnInvitePeople;
    public Button BtnReport;
    public Button BtnBoard;
    public Button BtnBackLog;
    public Button BtnTimeLine;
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
        taskIdColumn.setCellValueFactory(new PropertyValueFactory<>("taskId"));
        taskName.setCellValueFactory(new PropertyValueFactory<>("taskName"));
        SatrtDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        EndDAte.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        SubmissionDate.setCellValueFactory(new PropertyValueFactory<>("submissionDate"));
        BtnTimeLine.setOnAction(actionEvent -> Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/TimeLine.fxml"));
        BtnBoard.setOnAction(actionEvent ->Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Board.fxml" ));
        BtnReport.setOnAction(actionEvent ->Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Reports.fxml" ));


        // Load sample data into the table
        try {
            tableView.setItems(getTasks());
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(e);
        }

    }
    public ObservableList<BackLogTask> getTasks() throws ClassNotFoundException, SQLException {
        String strTask="";
        String strTaskStatus="";
        String strStartDAte="";
        String strEndDate="";
        String strActualDate="";
        ObservableList<BackLogTask> tasks = FXCollections.observableArrayList();
        Class.forName("oracle.jdbc.driver.OracleDriver");
        Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
        String SqlSp="{call USP_WT_GET_BACKLOG_USER_TASK(?,?,?,?)}";
        CallableStatement cs = con.prepareCall(SqlSp);
        cs.setString(1,Project_Name);
        cs.setString(2,Project_Id);
        cs.setString(3,UserMail);
        cs.registerOutParameter(4, OracleTypes.CURSOR);
        cs.execute();
        ResultSet rs = (ResultSet) cs.getObject(4);
        while (rs.next())
        {
            strTask=rs.getString("Task");
            strTaskStatus=rs.getString("project_status");
            strStartDAte=rs.getString("created_date");
            strEndDate=rs.getString("submission_date");
            strActualDate=rs.getString("actual_submitted_date");
            tasks.add(new BackLogTask(strTask,strTaskStatus,strStartDAte , strEndDate,strActualDate));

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
