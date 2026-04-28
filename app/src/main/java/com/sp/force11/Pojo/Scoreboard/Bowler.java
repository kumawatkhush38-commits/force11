package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Bowler implements Parcelable {
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("overs")
    @Expose
    private String overs;
    @SerializedName("maidens")
    @Expose
    private String maidens;
    @SerializedName("runs")
    @Expose
    private String runs;
    @SerializedName("wickets")
    @Expose
    private String wickets;
    @SerializedName("economy_rate")
    @Expose
    private String economyRate;
    @SerializedName("bowling")
    @Expose
    private String bowling;
    public final static Creator<Bowler> CREATOR = new Creator<Bowler>() {


        public Bowler createFromParcel(android.os.Parcel in) {
            return new Bowler(in);
        }

        public Bowler[] newArray(int size) {
            return (new Bowler[size]);
        }

    };

    @SuppressWarnings({
            "unchecked"
    })
    protected Bowler(android.os.Parcel in) {
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.overs = ((String) in.readValue((String.class.getClassLoader())));
        this.maidens = ((String) in.readValue((String.class.getClassLoader())));
        this.runs = ((String) in.readValue((String.class.getClassLoader())));
        this.wickets = ((String) in.readValue((String.class.getClassLoader())));
        this.economyRate = ((String) in.readValue((String.class.getClassLoader())));
        this.bowling = ((String) in.readValue((String.class.getClassLoader())));
    }

    public Bowler() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOvers() {
        return overs;
    }

    public void setOvers(String overs) {
        this.overs = overs;
    }

    public String getMaidens() {
        return maidens;
    }

    public void setMaidens(String maidens) {
        this.maidens = maidens;
    }

    public String getRuns() {
        return runs;
    }

    public void setRuns(String runs) {
        this.runs = runs;
    }

    public String getWickets() {
        return wickets;
    }

    public void setWickets(String wickets) {
        this.wickets = wickets;
    }

    public String getEconomyRate() {
        return economyRate;
    }

    public void setEconomyRate(String economyRate) {
        this.economyRate = economyRate;
    }

    public String getBowling() {
        return bowling;
    }

    public void setBowling(String bowling) {
        this.bowling = bowling;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(overs);
        dest.writeValue(maidens);
        dest.writeValue(runs);
        dest.writeValue(wickets);
        dest.writeValue(economyRate);
        dest.writeValue(bowling);
    }

    public int describeContents() {
        return 0;
    }

}