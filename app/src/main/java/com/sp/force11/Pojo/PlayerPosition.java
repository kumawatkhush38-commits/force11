package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class PlayerPosition implements Parcelable {
    int id,sport_category_id,min_players_per_team,max_players_per_team;
    String name,full_name,code, position_new;

    public PlayerPosition(){

    }

    protected PlayerPosition(Parcel in) {
        id = in.readInt();
        sport_category_id = in.readInt();
        min_players_per_team = in.readInt();
        max_players_per_team = in.readInt();
        name = in.readString();
        full_name = in.readString();
        code = in.readString();
        position_new = in.readString();
    }

    public static final Creator<PlayerPosition> CREATOR = new Creator<PlayerPosition>() {
        @Override
        public PlayerPosition createFromParcel(Parcel in) {
            return new PlayerPosition(in);
        }

        @Override
        public PlayerPosition[] newArray(int size) {
            return new PlayerPosition[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSport_category_id() {
        return sport_category_id;
    }

    public void setSport_category_id(int sport_category_id) {
        this.sport_category_id = sport_category_id;
    }

    public int getMin_players_per_team() {
        return min_players_per_team;
    }

    public void setMin_players_per_team(int min_players_per_team) {
        this.min_players_per_team = min_players_per_team;
    }

    public int getMax_players_per_team() {
        return max_players_per_team;
    }

    public void setMax_players_per_team(int max_players_per_team) {
        this.max_players_per_team = max_players_per_team;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getPosition_new() {
        return position_new;
    }

    public void setPosition_new(String position_new) {
        this.position_new = position_new;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(sport_category_id);
        dest.writeInt(min_players_per_team);
        dest.writeInt(max_players_per_team);
        dest.writeString(name);
        dest.writeString(full_name);
        dest.writeString(code);
        dest.writeString(position_new);
    }
}
