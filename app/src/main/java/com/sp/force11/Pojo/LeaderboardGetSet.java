package com.sp.force11.Pojo;

import java.util.ArrayList;

public class LeaderboardGetSet {

    ArrayList<LeaderboardGetSet> data;
    boolean success;
    int total_joined_teams = 10;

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

    public ArrayList<LeaderboardGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<LeaderboardGetSet> data) {
        this.data = data;
    }

    int usernumber,joinTeamNumber,teamnumber;
    String joinleaugeid,jointeamid,userid,team,image,points,getcurrentrank;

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

    public int getTeamnumber() {
        return teamnumber;
    }

    public void setTeamnumber(int teamnumber) {
        this.teamnumber = teamnumber;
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

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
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

    public String getGetcurrentrank() {
        return getcurrentrank;
    }

    public void setGetcurrentrank(String getcurrentrank) {
        this.getcurrentrank = getcurrentrank;
    }
}
