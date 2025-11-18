package org.example.demo.Controller;

import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.demo.Models.Model;
import org.example.demo.Models.OtpDataGram;

import java.net.URL;
import java.util.ResourceBundle;

public class OtpController implements Initializable {

    public TextField txtBox1;
    public TextField txtBox2;
    public TextField txtBox3;
    public TextField txtBox4;
    public TextField txtBox5;
    public TextField txtBox6;
    public Button BtnVerify;
    public TextArea TxtArea;
    OtpDataGram dataGram = OtpDataGram.GetInstance();
    int strSendedOtp = dataGram.GetOtp();
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle)
    {
        BtnVerify.setOnAction(actionEvent -> VerifyOtp());
    }
    public void VerifyOtp()
    {
        try
        {
            String Text1 = txtBox1.getText();

            String Text2 = txtBox2.getText();

            String Text3 = txtBox3.getText();

            String Text4 = txtBox4.getText();

            String Text5 = txtBox5.getText();

            String Text6 = txtBox6.getText();
            if (Text1==""||Text2==""||Text3==""||Text4==""||Text5==""||Text1=="")
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("!");
                alert.setContentText("Kindly enter the mandatory fileds ");
                alert.showAndWait();
                return;
            }

            String Otp=Text1+Text2+Text3+Text4+Text5+Text6;
            int FinalOtp = Integer.valueOf(Otp);
            //TxtArea.setText("FinalOtp = "+FinalOtp);
            //TxtArea.setText("SendOtp = "+strSendedOtp);

            Stage stage = (Stage) txtBox1.getScene().getWindow();
            Model.getInstance().getViewFactory().CloseStage(stage);
            Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Password.fxml");
            /*
            if (FinalOtp == strSendedOtp)
            {
                Stage stage = (Stage) txtBox1.getScene().getWindow();
                Model.getInstance().getViewFactory().CloseStage(stage);
                Model.getInstance().getViewFactory().MoveToNextPage("/fxml/Password.fxml");
            }
            else {
                //Model.getInstance().getViewFactory().MoveToNextPage("/fxml/OTP.fxml");
            }
            */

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
