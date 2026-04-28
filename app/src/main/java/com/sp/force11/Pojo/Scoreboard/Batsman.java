package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Batsman implements Parcelable {

    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("role")
    @Expose
    private String role;
    @SerializedName("how_out")
    @Expose
    private String howOut;
    @SerializedName("runs")
    @Expose
    private String runs;
    @SerializedName("balls")
    @Expose
    private String balls;
    @SerializedName("fours")
    @Expose
    private String fours;
    @SerializedName("sixes")
    @Expose
    private String sixes;
    @SerializedName("strike_rate")
    @Expose
    private String strikeRate;
    @SerializedName("batting")
    @Expose
    private String batting;
    @SerializedName("dismissal")
    @Expose
    private String dismissal;
    public final static Creator<Batsman> CREATOR = new Creator<Batsman>() {
        public Batsman createFromParcel(android.os.Parcel in) {
            return new Batsman(in);
        }

        public Batsman[] newArray(int size) {
            return (new Batsman[size]);
        }
    };

    @SuppressWarnings({"unchecked"})
    protected Batsman(android.os.Parcel in) {
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.role = ((String) in.readValue((String.class.getClassLoader())));
        this.howOut = ((String) in.readValue((String.class.getClassLoader())));
        this.runs = ((String) in.readValue((String.class.getClassLoader())));
        this.balls = ((String) in.readValue((String.class.getClassLoader())));
        this.fours = ((String) in.readValue((String.class.getClassLoader())));
        this.sixes = ((String) in.readValue((String.class.getClassLoader())));
        this.strikeRate = ((String) in.readValue((String.class.getClassLoader())));
        this.batting = ((String) in.readValue((String.class.getClassLoader())));
        this.dismissal = ((String) in.readValue((String.class.getClassLoader())));
    }

    public Batsman() {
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

    public String getHowOut() {
        return howOut;
    }

    public void setHowOut(String howOut) {
        this.howOut = howOut;
    }

    public String getRuns() {
        return runs;
    }

    public void setRuns(String runs) {
        this.runs = runs;
    }

    public String getBalls() {
        return balls;
    }

    public void setBalls(String balls) {
        this.balls = balls;
    }

    public String getFours() {
        return fours;
    }

    public void setFours(String fours) {
        this.fours = fours;
    }

    public String getSixes() {
        return sixes;
    }

    public void setSixes(String sixes) {
        this.sixes = sixes;
    }

    public String getStrikeRate() {
        return strikeRate;
    }

    public void setStrikeRate(String strikeRate) {
        this.strikeRate = strikeRate;
    }

    public String getBatting() {
        return batting;
    }

    public void setBatting(String batting) {
        this.batting = batting;
    }

    public String getDismissal() {
        return dismissal;
    }

    public void setDismissal(String dismissal) {
        this.dismissal = dismissal;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(role);
        dest.writeValue(howOut);
        dest.writeValue(runs);
        dest.writeValue(balls);
        dest.writeValue(fours);
        dest.writeValue(sixes);
        dest.writeValue(strikeRate);
        dest.writeValue(batting);
        dest.writeValue(dismissal);
    }

    public int describeContents() {
        return 0;
    }

}