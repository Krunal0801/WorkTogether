package org.example.demo.Models;

public class Login_RegDataGram
{
    private static  final Login_RegDataGram instance = new Login_RegDataGram();
    public String UserEmail;
    public String UserPassword;
    public String ProjectName;
    public  Login_RegDataGram()
    {

    }
    public  static  Login_RegDataGram GetInstance(){
        return instance;
    }
    public String GetUserEmail()
    {
      return  UserEmail;
    }
    public String GetUserPass()
    {
        return  UserPassword;
    }
    public String GetProjectName()
    {
        return  ProjectName;
    }
    public void SetUserEmail(String UserEmail)
    {
        this.UserEmail = UserEmail;
    }
    public void SetUserPass(String UserPassword)
    {
        this.UserPassword = UserPassword;
    }
    public void SetProjectName(String ProjectName)
    {
        this.ProjectName = ProjectName;
    }
}
