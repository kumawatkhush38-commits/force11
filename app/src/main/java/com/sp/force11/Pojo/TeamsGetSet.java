package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class TeamsGetSet implements Parcelable {

    boolean success;
    String message;
    ArrayList<TeamsGetSet> data;
    SportsData sport_category;

    protected TeamsGetSet(Parcel in) {
        success = in.readByte() != 0;
        message = in.readString();
        data = in.createTypedArrayList(TeamsGetSet.CREATOR);
        sport_category = in.readParcelable(SportsData.class.getClassLoader());
        userid = in.readString();
        jointeamid = in.readString();
        team1Id = in.readString();
        team2Id = in.readString();
        captain_id = in.readString();
        vicecaptain_id = in.readString();
        teamnumber = in.readInt();
        isSelected = in.readByte() != 0;
        picked = in.readByte() != 0;
        player = in.createTypedArrayList(MyTeamsPlayersGetSet.CREATOR);
    }

    public static final Creator<TeamsGetSet> CREATOR = new Creator<TeamsGetSet>() {
        @Override
        public TeamsGetSet createFromParcel(Parcel in) {
            return new TeamsGetSet(in);
        }

        @Override
        public TeamsGetSet[] newArray(int size) {
            return new TeamsGetSet[size];
        }
    };

    public SportsData getSport_category() {
        return sport_category;
    }

    public void setSport_category(SportsData sport_category) {
        this.sport_category = sport_category;
    }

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

    public ArrayList<TeamsGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<TeamsGetSet> data) {
        this.data = data;
    }

    String userid,jointeamid,team1Id,team2Id,captain_id,vicecaptain_id;
    int teamnumber;
    boolean isSelected,picked = false;
    ArrayList<MyTeamsPlayersGetSet> player;

    public boolean isPicked() {
        return picked;
    }

    public void setPicked(boolean picked) {
        this.picked = picked;
    }

    public String getTeam1Id() {
        return team1Id;
    }

    public void setTeam1Id(String team1Id) {
        this.team1Id = team1Id;
    }

    public String getTeam2Id() {
        return team2Id;
    }

    public void setTeam2Id(String team2Id) {
        this.team2Id = team2Id;
    }

    public String getCaptain_id() {
        return captain_id;
    }

    public void setCaptain_id(String captain_id) {
        this.captain_id = captain_id;
    }

    public String getVicecaptain_id() {
        return vicecaptain_id;
    }

    public void setVicecaptain_id(String vicecaptain_id) {
        this.vicecaptain_id = vicecaptain_id;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getJointeamid() {
        return jointeamid;
    }

    public void setJointeamid(String jointeamid) {
        this.jointeamid = jointeamid;
    }

    public int getTeamnumber() {
        return teamnumber;
    }

    public void setTeamnumber(int teamnumber) {
        this.teamnumber = teamnumber;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public ArrayList<MyTeamsPlayersGetSet> getPlayer() {
        return player;
    }

    public void setPlayer(ArrayList<MyTeamsPlayersGetSet> player) {
        this.player = player;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeByte((byte) (success ? 1 : 0));
        dest.writeString(message);
        dest.writeTypedList(data);
        dest.writeParcelable(sport_category, flags);
        dest.writeString(userid);
        dest.writeString(jointeamid);
        dest.writeString(team1Id);
        dest.writeString(team2Id);
        dest.writeString(captain_id);
        dest.writeString(vicecaptain_id);
        dest.writeInt(teamnumber);
        dest.writeByte((byte) (isSelected ? 1 : 0));
        dest.writeByte((byte) (picked ? 1 : 0));
        dest.writeTypedList(player);
    }
}
