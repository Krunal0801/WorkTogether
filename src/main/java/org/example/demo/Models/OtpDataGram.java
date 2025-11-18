package org.example.demo.Models;

public class OtpDataGram
{
    private static  final OtpDataGram instance = new OtpDataGram();

    private int Otp;
    public String UserEmailId;
    private OtpDataGram(){

    }
    public  static  OtpDataGram GetInstance(){
        return instance;
    }
    public int GetOtp(){
        return Otp;

    }
    public void SetOtp(int Otp)
    {
           this.Otp=Otp;
    }
    public String GetUserEmail(){
        return UserEmailId;
    }
    public void SetUserEmailId(String UserEmailId )
    {
      this.UserEmailId =UserEmailId;
    }
}
