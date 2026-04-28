package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class PlayersGetSet implements Parcelable{

    boolean success,status;
    String message;
    ArrayList<PlayersGetSet> data;
    SportsData sport_category;

    public PlayersGetSet(){

    }
    protected PlayersGetSet(Parcel in) {
        success = in.readByte() != 0;
        status = in.readByte() != 0;
        message = in.readString();
        data = in.createTypedArrayList(PlayersGetSet.CREATOR);
        sport_category = in.readParcelable(SportsData.class.getClassLoader());
        points = in.readDouble();
        credit = in.readDouble();
        totalSelected = in.readDouble();
        captainSelected = in.readDouble();
        vicecaptainSelected = in.readDouble();
        player_selection_percentage = in.readDouble();
        captain_selection_percentage = in.readDouble();
        vice_captain_selection_percentage = in.readDouble();
        playingstatus = in.readInt();
        vplaying = in.readInt();
        role = in.readString();
        name = in.readString();
        playerid = in.readString();
        p_id = in.readString();
        players_key = in.readString();
        image = in.readString();
        teamName = in.readString();
        teamcolor = in.readString();
        team_logo = in.readString();
        team_short_name = in.readString();
        totalpoints = in.readString();
        team = in.readString();
        position_new = in.readString();
        isSelected = in.readByte() != 0;
        captain = in.readByte() != 0;
        Vicecaptain = in.readByte() != 0;
        star1 = in.readByte() != 0;
        star2 = in.readByte() != 0;
        star3 = in.readByte() != 0;
    }

    public static final Creator<PlayersGetSet> CREATOR = new Creator<PlayersGetSet>() {
        @Override
        public PlayersGetSet createFromParcel(Parcel in) {
            return new PlayersGetSet(in);
        }

        @Override
        public PlayersGetSet[] newArray(int size) {
            return new PlayersGetSet[size];
        }
    };

    public PlayersGetSet(String pId, boolean b, boolean b1) {

    }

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

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ArrayList<PlayersGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<PlayersGetSet> data) {
        this.data = data;
    }

    double points,credit,totalSelected,captainSelected,vicecaptainSelected,player_selection_percentage,
            captain_selection_percentage,vice_captain_selection_percentage;
    int playingstatus=-1,vplaying;
    String role,name,playerid,p_id,players_key,image,teamName,teamcolor,team_logo,team_short_name,
            totalpoints,team,position_new,Captain,vicecaptain;
    boolean isSelected = false, captain = false,Vicecaptain = false;
    boolean star1 = false, star2 = false, star3 = false;

    public boolean isCaptain() {
        return captain;
    }

    public void setCaptain(boolean captain) {
        this.captain = captain;
    }

    public boolean isVicecaptain() {
        return Vicecaptain;
    }

    public void setVicecaptain(boolean vicecaptain) {
        Vicecaptain = vicecaptain;
    }

    public String getCaptain() {
        return Captain;
    }

    public void SetCaptain(String captain) {
        Captain = captain;
    }

    public String getVicecaptain() {
        return vicecaptain;
    }

    public void setVicecaptain(String vicecaptain) {
        vicecaptain = vicecaptain;
    }

    public String getPosition_new() {
        return position_new;
    }

    public void setPosition_new(String position_new) {
        this.position_new = position_new;
    }

    public double getPoints() {
        return points;
    }

    public void setPoints(double points) {
        this.points = points;
    }

    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        this.credit = credit;
    }

    public double getTotalSelected() {
        return totalSelected;
    }

    public void setTotalSelected(double totalSelected) {
        this.totalSelected = totalSelected;
    }

    public double getCaptainSelected() {
        return captainSelected;
    }

    public void setCaptainSelected(double captainSelected) {
        this.captainSelected = captainSelected;
    }

    public double getVicecaptainSelected() {
        return vicecaptainSelected;
    }

    public void setVicecaptainSelected(double vicecaptainSelected) {
        this.vicecaptainSelected = vicecaptainSelected;
    }

    public double getPlayer_selection_percentage() {
        return player_selection_percentage;
    }

    public void setPlayer_selection_percentage(double player_selection_percentage) {
        this.player_selection_percentage = player_selection_percentage;
    }

    public double getCaptain_selection_percentage() {
        return captain_selection_percentage;
    }

    public void setCaptain_selection_percentage(double captain_selection_percentage) {
        this.captain_selection_percentage = captain_selection_percentage;
    }

    public double getVice_captain_selection_percentage() {
        return vice_captain_selection_percentage;
    }

    public void setVice_captain_selection_percentage(double vice_captain_selection_percentage) {
        this.vice_captain_selection_percentage = vice_captain_selection_percentage;
    }

    public int getPlayingstatus() {
        return playingstatus;
    }

    public void setPlayingstatus(int playingstatus) {
        this.playingstatus = playingstatus;
    }

    public int getVplaying() {
        return vplaying;
    }

    public void setVplaying(int vplaying) {
        this.vplaying = vplaying;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPlayerid() {
        return playerid;
    }

    public void setPlayerid(String playerid) {
        this.playerid = playerid;
    }

    public String getP_id() {
        return p_id;
    }

    public void setP_id(String p_id) {
        this.p_id = p_id;
    }

    public String getPlayers_key() {
        return players_key;
    }

    public void setPlayers_key(String players_key) {
        this.players_key = players_key;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getTeamcolor() {
        return teamcolor;
    }

    public void setTeamcolor(String teamcolor) {
        this.teamcolor = teamcolor;
    }

    public String getTeam_logo() {
        return team_logo;
    }

    public void setTeam_logo(String team_logo) {
        this.team_logo = team_logo;
    }

    public String getTeam_short_name() {
        return team_short_name;
    }

    public void setTeam_short_name(String team_short_name) {
        this.team_short_name = team_short_name;
    }

    public String getTotalpoints() {
        return totalpoints;
    }

    public void setTotalpoints(String totalpoints) {
        this.totalpoints = totalpoints;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public boolean isStar1() {
        return star1;
    }

    public void setStar1(boolean star1) {
        this.star1 = star1;
    }

    public boolean isStar2() {
        return star2;
    }

    public void setStar2(boolean star2) {
        this.star2 = star2;
    }

    public boolean isStar3() {
        return star3;
    }

    public void setStar3(boolean star3) {
        this.star3 = star3;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeByte((byte) (success ? 1 : 0));
        dest.writeByte((byte) (status ? 1 : 0));
        dest.writeString(message);
        dest.writeTypedList(data);
        dest.writeParcelable(sport_category, flags);
        dest.writeDouble(points);
        dest.writeDouble(credit);
        dest.writeDouble(totalSelected);
        dest.writeDouble(captainSelected);
        dest.writeDouble(vicecaptainSelected);
        dest.writeDouble(player_selection_percentage);
        dest.writeDouble(captain_selection_percentage);
        dest.writeDouble(vice_captain_selection_percentage);
        dest.writeInt(playingstatus);
        dest.writeInt(vplaying);
        dest.writeString(role);
        dest.writeString(name);
        dest.writeString(playerid);
        dest.writeString(p_id);
        dest.writeString(players_key);
        dest.writeString(image);
        dest.writeString(teamName);
        dest.writeString(teamcolor);
        dest.writeString(team_logo);
        dest.writeString(team_short_name);
        dest.writeString(totalpoints);
        dest.writeString(team);
        dest.writeString(position_new);
        dest.writeByte((byte) (isSelected ? 1 : 0));
        dest.writeByte((byte) (captain ? 1 : 0));
        dest.writeByte((byte) (Vicecaptain ? 1 : 0));
        dest.writeByte((byte) (star1 ? 1 : 0));
        dest.writeByte((byte) (star2 ? 1 : 0));
        dest.writeByte((byte) (star3 ? 1 : 0));
    }
}
