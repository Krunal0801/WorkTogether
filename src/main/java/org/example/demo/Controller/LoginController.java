package org.example.demo.Controller;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.stage.Stage;
import oracle.jdbc.OracleType;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Login_RegDataGram;
import org.example.demo.Models.Model;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    public Label LblLable1;
    public TextField TxtEmailAddress;
    public Label LblLable2;
    public PasswordField TxtPassword;
    public Button Btn_Login;
    public TextField TxtOutPut;
    public Hyperlink RegisterHere;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
            Btn_Login.setOnAction(actionEvent ->OnLoginClick());
            RegisterHere.setOnAction(actionEvent -> MoveToRegistration());
    }
    public void OnLoginClick()
    {
        try
        {
           // SendMail("rugvedkharde2211@gmail.com");

            String EmailAdd = TxtEmailAddress.getText();
            String PassWord = TxtPassword.getText();
            if(EmailAdd == "" || PassWord =="")
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("!");
                alert.setContentText("Kindly enter the mandatory fileds ");
                alert.showAndWait();
                return;
            }
            String Msg="";
            String Sm="";
            String Tm="";
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
            String SqlSp="{call USP_WT_USER_LOGIN(?,?,?)}";
            CallableStatement cs = con.prepareCall(SqlSp);
            cs.setString(1,EmailAdd);
            cs.setString(2,PassWord);
            cs.registerOutParameter(3, OracleTypes.CURSOR);
            cs.execute();
            ResultSet rs = (ResultSet) cs.getObject(3);
            while (rs.next())
            {
                 Msg=rs.getString("message");
                 Sm=rs.getString("sm");
                 System.out.println(Sm);
                 Tm=rs.getString("tm");
                System.out.println(Tm);
            }
            if (Msg.contains("Invalid username or password") || Msg.contains("An error occurred during login"))
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setContentText(Msg);
                alert.showAndWait();
            }
            else
            {
                Login_RegDataGram dataGram = Login_RegDataGram.GetInstance();
                dataGram.SetUserEmail(EmailAdd);
                dataGram.SetUserPass(PassWord);
                Stage stage = (Stage) TxtEmailAddress.getScene().getWindow();
                Model.getInstance().getViewFactory().CloseStage(stage);
                if(Sm.equals("1" )&& Tm.equals("0"))
                {
                    Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/SMBoard.fxml");
                }
                else if(Sm.equals("0" )&& Tm.equals("1"))
                {
                    Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Main/Board.fxml");
                }

            }


            //Stage stage = (Stage) LblLable1.getScene().getWindow();
            //Model.getInstance().getViewFactory().CloseStage(stage);
            //Model.getInstance().getViewFactory().ShowLandingPage();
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

    public  void SendMail(String ToMailId)
    {
        try
          {
              String strFromAddress ="worktogether93@gmail.com";
              String strPassword="ckbb jyun wsar omap";
              Properties properties = new Properties();
              properties.put("mail.smtp.auth","true");
              properties.put("mail.smtp.starttls.enable","true");
              properties.put("mail.smtp.host","smtp.gmail.com");
              properties.put("mail.smtp.port","587");
              //properties.put("mail.smtp.user",strFromAddress);
              //properties.put("mail.smtp.password","ckbb jyun wsar omap");
              //properties.put("mail.smtp.ssl.trust", "*");


              Session session= Session.getInstance(properties, new Authenticator() {
                  @Override
                  protected PasswordAuthentication getPasswordAuthentication() {
                      return new PasswordAuthentication(strFromAddress,strPassword);
                  }
              });
              Message message = PrepareMessage(session,strFromAddress,ToMailId);
              Transport.send(message);
          }
        catch (Exception e)
          {
              TxtOutPut.setText(e.toString());
              e.printStackTrace();
          }
    }
    public  Message PrepareMessage(Session session,String strFromAddress,String ToMailId)
    {
        try
        {
           Message message = new MimeMessage(session);
           message.setFrom(new InternetAddress(strFromAddress));
           message.setRecipient(Message.RecipientType.TO,new InternetAddress(ToMailId));
           message.setSubject("Account Verification From WorkTogether");
           message.setText("Hey User Your Verification code \n 123453");
           return message;
        }
        catch (Exception e)
        {
            TxtOutPut.setText(e.toString());
            e.printStackTrace();
        }
        return null;
    }


    public void MoveToRegistration() {
        try
        {
            Stage stage = (Stage) LblLable1.getScene().getWindow();
            Model.getInstance().getViewFactory().CloseStage(stage);
            Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Registration.fxml");
        }
        catch (Exception e)
        {
        }
    }
}
