package com.sp.force11.Pojo;

import java.util.ArrayList;

public class JoinedMatches {

    boolean success;
    String message;

    ArrayList<JoinedMatches> data = new ArrayList<>();

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ArrayList<JoinedMatches> getData() {
        return data;
    }

    public void setData(ArrayList<JoinedMatches> data) {
        this.data = data;
    }

    String matchkey,matchname,team1ShortName,team2ShortName,team1fullname,team2fullname,team1color,team2color,start_date,
            team1logo,team2logo,start_date1,status,launch_status,final_status,series_name,type,series_id;
    int available_status,joinedcontest,playing11_status,total_teams = 1;

    public String getMatchkey() {
        return matchkey;
    }

    public void setMatchkey(String matchkey) {
        this.matchkey = matchkey;
    }

    public String getMatchname() {
        return matchname;
    }

    public void setMatchname(String matchname) {
        this.matchname = matchname;
    }

    public String getTeam1ShortName() {
        return team1ShortName;
    }

    public void setTeam1ShortName(String team1ShortName) {
        this.team1ShortName = team1ShortName;
    }

    public String getTeam2ShortName() {
        return team2ShortName;
    }

    public void setTeam2ShortName(String team2ShortName) {
        this.team2ShortName = team2ShortName;
    }

    public String getTeam1fullname() {
        return team1fullname;
    }

    public void setTeam1fullname(String team1fullname) {
        this.team1fullname = team1fullname;
    }

    public String getTeam2fullname() {
        return team2fullname;
    }

    public void setTeam2fullname(String team2fullname) {
        this.team2fullname = team2fullname;
    }

    public String getTeam1color() {
        return team1color;
    }

    public void setTeam1color(String team1color) {
        this.team1color = team1color;
    }

    public String getTeam2color() {
        return team2color;
    }

    public void setTeam2color(String team2color) {
        this.team2color = team2color;
    }

    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getTeam1logo() {
        return team1logo;
    }

    public void setTeam1logo(String team1logo) {
        this.team1logo = team1logo;
    }

    public String getTeam2logo() {
        return team2logo;
    }

    public void setTeam2logo(String team2logo) {
        this.team2logo = team2logo;
    }

    public String getStart_date1() {
        return start_date1;
    }

    public void setStart_date1(String start_date1) {
        this.start_date1 = start_date1;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLaunch_status() {
        return launch_status;
    }

    public void setLaunch_status(String launch_status) {
        this.launch_status = launch_status;
    }

    public String getFinal_status() {
        return final_status;
    }

    public void setFinal_status(String final_status) {
        this.final_status = final_status;
    }

    public String getSeries_name() {
        return series_name;
    }

    public void setSeries_name(String series_name) {
        this.series_name = series_name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSeries_id() {
        return series_id;
    }

    public void setSeries_id(String series_id) {
        this.series_id = series_id;
    }

    public int getAvailable_status() {
        return available_status;
    }

    public void setAvailable_status(int available_status) {
        this.available_status = available_status;
    }

    public int getJoinedcontest() {
        return joinedcontest;
    }

    public void setJoinedcontest(int joinedcontest) {
        this.joinedcontest = joinedcontest;
    }

    public int getPlaying11_status() {
        return playing11_status;
    }

    public void setPlaying11_status(int playing11_status) {
        this.playing11_status = playing11_status;
    }

    public int getTotal_teams() {
        return total_teams;
    }

    public void setTotal_teams(int total_teams) {
        this.total_teams = total_teams;
    }
}
