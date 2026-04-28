package com.sp.force11.Utils;

import android.app.Application;

import im.crisp.client.Crisp;

public class GlobalVariables extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Crisp.configure(getApplicationContext(), "b2722e5a-e9f8-4002-b98e-80c1f8711726");
    }

    public boolean isShowPopup() {
        return showPopup;
    }

    public void setShowPopup(boolean showPopup) {
        this.showPopup = showPopup;
    }


    boolean showPopup = true;
    String match_key,team1_name,team2_name,team1_logo,team2_logo,series_id,match_time,team1Color,
            team2Color,seriesName,team1FullName,team2FullName,matchStatus,addamount,startrefer="";
    String challenge_id, over_key;
    int currentTabPositionHome = 0;
    int team1count = 0,team2count = 0;
    String base_url = "https://api.dhoom11.in/api/";

    public void setMatchData(String match_key,String team1_name,String team2_name,String team1_logo,
                             String team2_logo,String series_id,String match_time){
        this.match_key = match_key;
        this.series_id = series_id;
        this.team1_logo = team1_logo;
        this.team2_logo = team2_logo;
        this.team1_name = team1_name;
        this.team2_name = team2_name;
        this.match_time = match_time;
    }

    public String getMatch_key() {
        return match_key;
    }

    public void setMatch_key(String match_key) {
        this.match_key = match_key;
    }

    public String getStartrefer() {
        return startrefer;
    }

    public void setStartrefer(String startrefer) {
        this.startrefer = startrefer;
    }

    public String getTeam1_name() {
        return team1_name;
    }

    public void setTeam1_name(String team1_name) {
        this.team1_name = team1_name;
    }

    public String getTeam2_name() {
        return team2_name;
    }

    public void setTeam2_name(String team2_name) {
        this.team2_name = team2_name;
    }

    public String getTeam1_logo() {
        return team1_logo;
    }

    public void setTeam1_logo(String team1_logo) {
        this.team1_logo = team1_logo;
    }

    public String getTeam2_logo() {
        return team2_logo;
    }

    public void setTeam2_logo(String team2_logo) {
        this.team2_logo = team2_logo;
    }


    public int getTeam1Count() {
        return team1count;
    }

    public void setTeam1Count(int team1count) {
        this.team1count = team1count;
    }
    public int getTeam2Count() {
        return team2count;
    }

    public void setTeam2Count(int team2count) {
        this.team2count = team1count;
    }



    public String getSeries_id() {
        return series_id;
    }

    public void setSeries_id(String series_id) {
        this.series_id = series_id;
    }

    public String getMatch_time() {
        return match_time;
    }

    public void setMatch_time(String match_time) {
        this.match_time = match_time;
    }

    public String getChallenge_id() {
        return challenge_id;
    }

    public void setChallenge_id(String challenge_id) {
        this.challenge_id = challenge_id;
    }

    public String getTeam1Color() {
        return team1Color;
    }

    public void setTeam1Color(String team1Color) {
        this.team1Color = team1Color;
    }

    public String getTeam2Color() {
        return team2Color;
    }

    public void setTeam2Color(String team2Color) {
        this.team2Color = team2Color;
    }

    public String getSeriesName() {
        return seriesName;
    }

    public void setSeriesName(String seriesName) {
        this.seriesName = seriesName;
    }

    public String getTeam1FullName() {
        return team1FullName;
    }

    public void setTeam1FullName(String team1FullName) {
        this.team1FullName = team1FullName;
    }

    public String getTeam2FullName() {
        return team2FullName;
    }

    public void setTeam2FullName(String team2FullName) {
        this.team2FullName = team2FullName;
    }

    public String getMatchStatus() {
        return matchStatus;
    }

    public void setMatchStatus(String matchStatus) {
        this.matchStatus = matchStatus;
    }


    public String getAddAmount() {
        return addamount;
    }

    public void setAddAmount(String addamount) {
        this.addamount = addamount;
    }

    public String getOver_key() {
        return over_key;
    }

    public void setOver_key(String over_key) {
        this.over_key = over_key;
    }

    public int getCurrentTabPositionHome() {
        return currentTabPositionHome;
    }

    public void setCurrentTabPositionHome(int currentTabPositionHome) {
        this.currentTabPositionHome = currentTabPositionHome;
    }

    public String getBaseURL() {
        return base_url;
    }
}
