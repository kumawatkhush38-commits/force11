package com.sp.force11.Utils;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSessionManager {

    public SharedPreferences.Editor editor;
    public SharedPreferences pref;
    Context _context;
    int PRIVATE_MODE = 0;
    private static final String PREFER_NAME = "AndroidExamplePref";

    private static final String IS_LOGIN = "IsLoggedIn";
    private static final String UserAuth = "userAuth";
    private static final String UserID = "userId";
    private static final String UserName = "userName";
    private static final String UserDOB = "userDob";
    private static final String UserImage = "userImage";
    private static final String EmailAddress = "email";
    private static final String MobileNumber = "mobile";
    private static final String PinCode = "pincode";
    private static final String PANNumber = "panNumber";
    private static final String BankAccountNumber = "accountNumber";
    private static final String TeamName = "teamName";
    private static final String TeamName_edited = "teamName_edited";
    private static final String State = "stateName";
    private static final String EmailVerified = "emailVerified";
    private static final String MobileVerified = "mobileVerified";
    private static final String PANVerified = "panVerified";
    private static final String BankVerified = "bankVerified";
    private static final String AccountVerified = "accountVerified";
    private static final String NotificationToken = "notificationToken";
    private static final String ReferCode = "referCode";
    private static final String TotalBalance = "totalBalance";
    private static final String DepositBalance = "depositBalance";
    private static final String WinningBalance = "winningBalance";
    private static final String BonusBalance = "bonusBalance";
    private static final String NotificationSound = "notificationSound";

    public UserSessionManager(Context context){
        this._context = context;
        pref = _context.getSharedPreferences(PREFER_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }

    public void createUserLoginSession(String userAuth,String userID){
        editor.putBoolean(IS_LOGIN,true);
        editor.putString(UserID,userID);
        editor.putString(UserAuth,"Bearer "+userAuth);
        editor.commit();
    }

    public void LogOut(){
        editor.clear();
        editor.commit();
    }

    public void setUserID(String userId){
        editor.putString(UserID,userId);
        editor.commit();
    }

    public void setUserAuth(String userAuth){
        editor.putString(UserAuth,userAuth);
        editor.commit();
    }

    public void setUserName(String name){
        editor.putString(UserName,name);
        editor.commit();
    }

    public void setUserImage(String image){
        editor.putString(UserImage,image);
        editor.commit();
    }

    public void setUserDOB(String dob){
        editor.putString(UserDOB,dob);
        editor.commit();
    }

    public void setEmailAddress(String email){
        editor.putString(EmailAddress,email);
        editor.commit();
    }

    public void setMobileNumber(String mobileNumber){
        editor.putString(MobileNumber,mobileNumber);
        editor.commit();
    }

    public void setPANNumber(String PanNumber){
        editor.putString(PANNumber,PanNumber);
        editor.commit();
    }

    public void setBankAccountNumber(String number){
        editor.putString(BankAccountNumber,number);
        editor.commit();
    }

    public void setTeamName(String name){
        editor.putString(TeamName,name);
        editor.commit();
    }

    public void setState(String state){
        editor.putString(State,state);
        editor.commit();
    }

    public void setEmailVerified(boolean verified){
        editor.putBoolean(EmailVerified,verified);
        editor.commit();
    }

    public void setMobileVerified(boolean verified){
        editor.putBoolean(MobileVerified,verified);
        editor.commit();
    }

    public void setPinCode(String pincode){
        editor.putString(PinCode,pincode);
        editor.commit();
    }

    public void setPANVerified(int verified){
        editor.putInt(PANVerified,verified);
        editor.commit();
    }

    public void setBankVerified(int verified){
        editor.putInt(BankVerified,verified);
        editor.commit();
    }

    public void setAccountVerified(boolean verified){
        editor.putBoolean(AccountVerified,verified);
        editor.commit();
    }

    public void setNotificationToken(String token){
        editor.putString(NotificationToken,token);
        editor.commit();
    }

    public void setReferCode(String code){
        editor.putString(ReferCode,code);
        editor.commit();
    }

    public void setTeamName_edited(boolean edited){
        editor.putBoolean(TeamName_edited,edited);
        editor.commit();
    }

    public void setTotalBalance(String balance){
        editor.putString(TotalBalance,balance);
        editor.commit();
    }

    public void setDepositBalance(String balance){
        editor.putString(DepositBalance,balance);
        editor.commit();
    }

    public void setWinningBalance(String balance){
        editor.putString(WinningBalance,balance);
        editor.commit();
    }

    public void setBonusBalance(String balance){
        editor.putString(BonusBalance,balance);
        editor.commit();
    }

    public void setNotificationSound(boolean sound){
        editor.putBoolean(NotificationSound,sound);
        editor.commit();
    }

    public boolean checkUserLogin(){
        return pref.getBoolean(IS_LOGIN,false);
    }

    public String getUserAuth() {
        return pref.getString(UserAuth,"");
    }

    public String getUserID() {
        return pref.getString(UserID,"");
    }

    public String getEmailAddress() {
        return pref.getString(EmailAddress,"");
    }

    public String getMobileNumber() {
        return pref.getString(MobileNumber,"");
    }

    public String getPANNumber() {
        return pref.getString(PANNumber,"");
    }

    public String getBankAccountNumber() {
        return pref.getString(BankAccountNumber,"");
    }

    public String getTeamName() {
        return pref.getString(TeamName,"");
    }

    public String getState() {
        return pref.getString(State,"");
    }

    public boolean getEmailVerified() {
        return pref.getBoolean(EmailVerified,false);
    }

    public boolean getMobileVerified() {
        return pref.getBoolean(MobileVerified,false);
    }

    public int getPANVerified() {
        return pref.getInt(PANVerified,-1);
    }
    public int getBankVerified() {
        return pref.getInt(BankVerified,-1);
    }

    public boolean getAccountVerified() {
        return pref.getBoolean(AccountVerified,false);
    }

    public String getUserName() {
        return pref.getString(UserName,"");
    }

    public String getDOB() {
        return pref.getString(UserDOB,"");
    }

    public String getUserImage() {
        return pref.getString(UserImage,"");
    }

    public String getReferCode() {
        return pref.getString(ReferCode,"");
    }

    public String getTotalBalance() {
        return pref.getString(TotalBalance,"");
    }

    public String getDepositBalance() {
        return pref.getString(DepositBalance,"");
    }

    public String getWinningBalance() {
        return pref.getString(WinningBalance,"");
    }

    public String getBonusBalance() {
        return pref.getString(BonusBalance,"");
    }

    public String getPinCode() {
        return pref.getString(PinCode,"");
    }

    public String getNotificationToken(){
        return pref.getString(NotificationToken,"");
    }

    public boolean isNotificationSound() {
        return pref.getBoolean(NotificationSound,false);
    }

    public boolean isTeamNameEdited(){
        return pref.getBoolean(TeamName_edited,false);
    }
}
