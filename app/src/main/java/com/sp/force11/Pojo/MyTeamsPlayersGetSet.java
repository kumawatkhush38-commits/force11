package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class MyTeamsPlayersGetSet implements Parcelable {

    String id,playerimg,team,name,role,image1;
    double credit;
    int playingstatus;
    int captain,vicecaptain;

    public MyTeamsPlayersGetSet() {

    }

    protected MyTeamsPlayersGetSet(Parcel in) {
        id = in.readString();
        playerimg = in.readString();
        team = in.readString();
        name = in.readString();
        role = in.readString();
        image1 = in.readString();
        credit = in.readDouble();
        playingstatus = in.readInt();
        captain = in.readInt();
        vicecaptain = in.readInt();
    }

    public static final Creator<MyTeamsPlayersGetSet> CREATOR = new Creator<MyTeamsPlayersGetSet>() {
        @Override
        public MyTeamsPlayersGetSet createFromParcel(Parcel in) {
            return new MyTeamsPlayersGetSet(in);
        }

        @Override
        public MyTeamsPlayersGetSet[] newArray(int size) {
            return new MyTeamsPlayersGetSet[size];
        }
    };

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPlayerimg() {
        return playerimg;
    }

    public void setPlayerimg(String playerimg) {
        this.playerimg = playerimg;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getImage1() {
        return image1;
    }

    public void setImage1(String image1) {
        this.image1 = image1;
    }

    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        this.credit = credit;
    }

    public int getPlayingstatus() {
        return playingstatus;
    }

    public void setPlayingstatus(int playingstatus) {
        this.playingstatus = playingstatus;
    }

    public int getCaptain() {
        return captain;
    }

    public void setCaptain(int captain) {
        this.captain = captain;
    }

    public int getVicecaptain() {
        return vicecaptain;
    }

    public void setVicecaptain(int vicecaptain) {
        this.vicecaptain = vicecaptain;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(playerimg);
        dest.writeString(team);
        dest.writeString(name);
        dest.writeString(role);
        dest.writeString(image1);
        dest.writeDouble(credit);
        dest.writeInt(playingstatus);
        dest.writeInt(captain);
        dest.writeInt(vicecaptain);
    }
}
