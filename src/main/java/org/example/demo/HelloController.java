package org.example.demo;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import oracle.sql.DATE;

import java.sql.*;

import java.util.jar.Attributes;

public class HelloController {

    @FXML
    private TextArea welcomeText;
    @FXML
    private TextField Name;

    @FXML
    private TextField Age;
    @FXML
    private Button Bt;
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
    @FXML
    protected  void onHelloWelcomeClick()
    {
        String name = Name.getText();
        String age =  Age.getText();

        try
        {
            Class.forName("oracle.jdbc.driver.OracleDriver");
           Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
          // Statement st = con.createStatement();
           //ResultSet rs = st.executeQuery("select task_id from tbl_nmims_assignment_sem1");
           //while (rs.next()){
             //  welcomeText.setText("The Subject"+rs.getInt(1));
           //}
//           st.executeQuery("insert into tbl_nmims_assignment_sem1 values (8,'OS',3,null,null,null,null)");

            String SqlSp="USP_INSERT_DATA(?,?,?,?)";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString("Sub_Name","Texxt");
            cs.setString("Prac_num","12");
            cs.setString("Start_date","19-09-2024");
            cs.setString("End_date","19-09-2024");
            cs.execute();


        }
        catch (Exception e)
        {
            welcomeText.setText(e.toString());

        }

    }
}