package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class  SportsData implements Parcelable {
    int id;
    String name,category;
    int max_players,max_credits,min_players_per_team;
    ArrayList<PlayerPosition> player_positions;

    protected SportsData(Parcel in) {
        id = in.readInt();
        name = in.readString();
        category = in.readString();
        max_players = in.readInt();
        max_credits = in.readInt();
        min_players_per_team = in.readInt();
        player_positions = in.createTypedArrayList(PlayerPosition.CREATOR);
    }

    public static final Creator<SportsData> CREATOR = new Creator<SportsData>() {
        @Override
        public SportsData createFromParcel(Parcel in) {
            return new SportsData(in);
        }

        @Override
        public SportsData[] newArray(int size) {
            return new SportsData[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getMax_players() {
        return max_players;
    }

    public void setMax_players(int max_players) {
        this.max_players = max_players;
    }

    public int getMax_credits() {
        return max_credits;
    }

    public void setMax_credits(int max_credits) {
        this.max_credits = max_credits;
    }

    public int getMin_players_per_team() {
        return min_players_per_team;
    }

    public void setMin_players_per_team(int min_players_per_team) {
        this.min_players_per_team = min_players_per_team;
    }

    public ArrayList<PlayerPosition> getPlayer_positions() {
        return player_positions;
    }

    public void setPlayer_positions(ArrayList<PlayerPosition> player_positions) {
        this.player_positions = player_positions;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeString(category);
        dest.writeInt(max_players);
        dest.writeInt(max_credits);
        dest.writeInt(min_players_per_team);
        dest.writeTypedList(player_positions);
    }
}
