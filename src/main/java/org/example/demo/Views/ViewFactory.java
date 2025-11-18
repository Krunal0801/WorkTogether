package org.example.demo.Views;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.example.demo.Controller.LoginController;
import org.example.demo.Controller.OtpController;
import org.example.demo.Controller.RegistrationController;
import org.example.demo.HelloApplication;
import org.example.demo.HelloController;

public class ViewFactory {

    private AnchorPane DashBoardView;
    public ViewFactory(){}
    public AnchorPane GetDashBoardView()
    {
        if (DashBoardView == null)
        {
             try
             {
                 DashBoardView = new FXMLLoader(getClass().getResource("/fxml/Landing.fxml")).load();
             }
             catch (Exception e)
             {

             }
        }
        return DashBoardView;
    }

    public void ShowLandingPage(){
        FXMLLoader loader= new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        //LoginController loginController = new LoginController();
        HelloController helloController = new HelloController();
        loader.setController(helloController);
        Scene scene = null;
        try
        {
            scene = new Scene(loader.load());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Welcome");
        stage.show();

    }
    public void CloseStage(Stage stage)
    {
        stage.close();
    }
    public void MoveToNextPage(String Path)
    {
        FXMLLoader loader= new FXMLLoader(getClass().getResource(Path));
        Scene scene = null;
        try
        {
            scene = new Scene(loader.load());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Reg");
        stage.show();
    }
    public void MoveToNextPage(String Path,int Otp)
    {
        FXMLLoader loader= new FXMLLoader(getClass().getResource(Path));

        Scene scene = null;
        try
        {
            scene = new Scene(loader.load());
            OtpController otpController = loader.getController();
            //otpController.getOtp(Otp);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Reg");
        stage.show();
    }
}
