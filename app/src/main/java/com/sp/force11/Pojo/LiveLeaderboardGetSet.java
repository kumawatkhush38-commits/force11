package com.sp.force11.Pojo;

import java.util.ArrayList;

public class LiveLeaderboardGetSet {

    LiveLeaderboardGetSet data;
    ArrayList<LiveLeaderboardGetSet> jointeams;
    boolean success,status;
    int total_joined_teams = 10;

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getTotal_joined_teams() {
        return total_joined_teams;
    }

    public void setTotal_joined_teams(int total_joined_teams) {
        this.total_joined_teams = total_joined_teams;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public LiveLeaderboardGetSet getData() {
        return data;
    }

    public void setData(LiveLeaderboardGetSet data) {
        this.data = data;
    }

    public ArrayList<LiveLeaderboardGetSet> getJointeams() {
        return jointeams;
    }

    public void setJointeams(ArrayList<LiveLeaderboardGetSet> jointeams) {
        this.jointeams = jointeams;
    }

    int usernumber,joinTeamNumber,teamnumber;
    String joinleaugeid,jointeamid,userid,teamname,image,points,getcurrentrank;

    public int getTeamnumber() {
        return teamnumber;
    }

    public void setTeamnumber(int teamnumber) {
        this.teamnumber = teamnumber;
    }
    public int getUsernumber() {
        return usernumber;
    }

    public void setUsernumber(int usernumber) {
        this.usernumber = usernumber;
    }

    public int getJoinTeamNumber() {
        return joinTeamNumber;
    }

    public void setJoinTeamNumber(int joinTeamNumber) {
        this.joinTeamNumber = joinTeamNumber;
    }


    public String getJoinleaugeid() {
        return joinleaugeid;
    }

    public void setJoinleaugeid(String joinleaugeid) {
        this.joinleaugeid = joinleaugeid;
    }

    public String getJointeamid() {
        return jointeamid;
    }

    public void setJointeamid(String jointeamid) {
        this.jointeamid = jointeamid;
    }



    String teamid,player_type,arrowname,userjoinid;
    boolean is_show;
    String userno,winingamount;

    public String getTeamname() {
        return teamname;
    }

    public void setTeamname(String teamname) {
        this.teamname = teamname;
    }

    public String getTeamid() {
        return teamid;
    }

    public void setTeamid(String teamid) {
        this.teamid = teamid;
    }


    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPoints() {
        return points;
    }

    public void setPoints(String points) {
        this.points = points;
    }

    public String getPlayer_type() {
        return player_type;
    }

    public void setPlayer_type(String player_type) {
        this.player_type = player_type;
    }

    public String getGetcurrentrank() {
        return getcurrentrank;
    }

    public void setGetcurrentrank(String getcurrentrank) {
        this.getcurrentrank = getcurrentrank;
    }

    public String getArrowname() {
        return arrowname;
    }

    public void setArrowname(String arrowname) {
        this.arrowname = arrowname;
    }

    public String getUserjoinid() {
        return userjoinid;
    }

    public void setUserjoinid(String userjoinid) {
        this.userjoinid = userjoinid;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public boolean isIs_show() {
        return is_show;
    }

    public void setIs_show(boolean is_show) {
        this.is_show = is_show;
    }

    public String getUserno() {
        return userno;
    }

    public void setUserno(String userno) {
        this.userno = userno;
    }

    public String getWiningamount() {
        return winingamount;
    }

    public void setWiningamount(String winingamount) {
        this.winingamount = winingamount;
    }
}
