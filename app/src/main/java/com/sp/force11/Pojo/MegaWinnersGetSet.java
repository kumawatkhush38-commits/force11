package com.sp.force11.Pojo;

import java.util.ArrayList;

public class MegaWinnersGetSet {

    ArrayList<MegaWinnersGetSet> data;

    public ArrayList<MegaWinnersGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<MegaWinnersGetSet> data) {
        this.data = data;
    }

    String seriesname,start_date,team1name,team2name,short_name_team1,short_name_team2,image_team1,image_team2,prizepool;
    ArrayList<UserInfo> userinfo;

    public String getSeriesname() {
        return seriesname;
    }

    public void setSeriesname(String seriesname) {
        this.seriesname = seriesname;
    }

    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getTeam1name() {
        return team1name;
    }

    public void setTeam1name(String team1name) {
        this.team1name = team1name;
    }

    public String getTeam2name() {
        return team2name;
    }

    public void setTeam2name(String team2name) {
        this.team2name = team2name;
    }

    public String getShort_name_team1() {
        return short_name_team1;
    }

    public void setShort_name_team1(String short_name_team1) {
        this.short_name_team1 = short_name_team1;
    }

    public String getShort_name_team2() {
        return short_name_team2;
    }

    public void setShort_name_team2(String short_name_team2) {
        this.short_name_team2 = short_name_team2;
    }

    public String getImage_team1() {
        return image_team1;
    }

    public void setImage_team1(String image_team1) {
        this.image_team1 = image_team1;
    }

    public String getImage_team2() {
        return image_team2;
    }

    public void setImage_team2(String image_team2) {
        this.image_team2 = image_team2;
    }

    public String getPrizepool() {
        return prizepool;
    }

    public void setPrizepool(String prizepool) {
        this.prizepool = prizepool;
    }

    public ArrayList<UserInfo> getUserinfo() {
        return userinfo;
    }

    public void setUserinfo(ArrayList<UserInfo> userinfo) {
        this.userinfo = userinfo;
    }

    public class UserInfo{
        String _id,userid,challengeid,amount,rank;
        User user;

        public String get_id() {
            return _id;
        }

        public void set_id(String _id) {
            this._id = _id;
        }

        public String getUserid() {
            return userid;
        }

        public void setUserid(String userid) {
            this.userid = userid;
        }

        public String getChallengeid() {
            return challengeid;
        }

        public void setChallengeid(String challengeid) {
            this.challengeid = challengeid;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getRank() {
            return rank;
        }

        public void setRank(String rank) {
            this.rank = rank;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }
    }

    public class User {
        String _id,email,image,team;

        public String get_id() {
            return _id;
        }

        public void set_id(String _id) {
            this._id = _id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getTeam() {
            return team;
        }

        public void setTeam(String team) {
            this.team = team;
        }
    }
}
