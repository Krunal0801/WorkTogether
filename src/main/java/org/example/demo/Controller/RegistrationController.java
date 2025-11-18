package org.example.demo.Controller;

import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import oracle.jdbc.OracleTypes;
import org.example.demo.Models.Model;
import org.example.demo.Models.OtpDataGram;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.Random;
import java.util.ResourceBundle;

public class RegistrationController implements Initializable {
    public Button BtnSignUp;
    public TextField TxtEmail;
    public int Otp ;
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        BtnSignUp.setOnAction(actionEvent ->onSignUpClick());
    }
    public void onSignUpClick()
    {
        try
        {

            String UsrEmailId = TxtEmail.getText().toLowerCase();
            String Msg="";

            if (UsrEmailId == null || UsrEmailId == "")
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Error");
                alert.setContentText("Kindly Enter EmailId.");
                alert.showAndWait();
            }
            else
            {
                Class.forName("oracle.jdbc.driver.OracleDriver");
                Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1522/xe","system","system");
                String SqlSp="{call USP_WT_CHECK_EMAILID(?,?)}";
                CallableStatement cs = con.prepareCall(SqlSp);
                cs.setString(1,UsrEmailId);
                cs.registerOutParameter(2, OracleTypes.CURSOR);
                cs.execute();
                ResultSet rs = (ResultSet) cs.getObject(2);
                while (rs.next())
                {
                    Msg = rs.getString("MSG");
                }

                if (Msg.contains("ALREADY EXIST"))
                {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Warning");
                    alert.setContentText("The given "+UsrEmailId +" is already exist in the system \n Please try with another emailid");
                    alert.showAndWait();
                 return;
                }

               Otp=generateOtp();
               if (Otp > 0)
               {
                   SendMail(UsrEmailId,Otp);
                   OtpDataGram dataGram = OtpDataGram.GetInstance();
                   dataGram.SetOtp(Otp);
                   dataGram.SetUserEmailId(UsrEmailId);
                   Stage stage = (Stage) TxtEmail.getScene().getWindow();
                   Model.getInstance().getViewFactory().CloseStage(stage);
                   Model.getInstance().getViewFactory().MoveToNextPage("/fxml/OTP.fxml");
               }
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
    public  void SendMail(String ToMailId, int Otp)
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
            Message message = PrepareMessage(session,strFromAddress,ToMailId,Otp);
            Transport.send(message);
        }
        catch (Exception e)
        {
           // TxtOutPut.setText(e.toString());
            e.printStackTrace();
        }
    }
    public  Message PrepareMessage(Session session,String strFromAddress,String ToMailId,int Otp)
    {
        try
        {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(strFromAddress));
            message.setRecipient(Message.RecipientType.TO,new InternetAddress(ToMailId));
            message.setSubject("Account Verification From WorkTogether");
            message.setText("Hey User Your Verification code \n"+Otp);
            return message;
        }
        catch (Exception e)
        {
            //TxtOutPut.setText(e.toString());
            e.printStackTrace();
        }
        return null;
    }
    public int generateOtp()
    {
        int Otp =0;
        int Min = 100000;
        int Max = 999999;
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


}
