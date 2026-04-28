package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Equations implements Parcelable {
    @SerializedName("runs")
    @Expose
    private int runs;
    @SerializedName("wickets")
    @Expose
    private int wickets;
    @SerializedName("overs")
    @Expose
    private String overs;
    @SerializedName("bowlers_used")
    @Expose
    private int bowlersUsed;
    @SerializedName("runrate")
    @Expose
    private String runrate;
    public final static Creator<Equations> CREATOR = new Creator<Equations>() {


        public Equations createFromParcel(android.os.Parcel in) {
            return new Equations(in);
        }

        public Equations[] newArray(int size) {
            return (new Equations[size]);
        }

    }
            ;

    @SuppressWarnings({
            "unchecked"
    })
    protected Equations(android.os.Parcel in) {
        this.runs = ((int) in.readValue((int.class.getClassLoader())));
        this.wickets = ((int) in.readValue((int.class.getClassLoader())));
        this.overs = ((String) in.readValue((String.class.getClassLoader())));
        this.bowlersUsed = ((int) in.readValue((int.class.getClassLoader())));
        this.runrate = ((String) in.readValue((String.class.getClassLoader())));
    }

    public Equations() {
    }

    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public int getWickets() {
        return wickets;
    }

    public void setWickets(int wickets) {
        this.wickets = wickets;
    }

    public String getOvers() {
        return overs;
    }

    public void setOvers(String overs) {
        this.overs = overs;
    }

    public int getBowlersUsed() {
        return bowlersUsed;
    }

    public void setBowlersUsed(int bowlersUsed) {
        this.bowlersUsed = bowlersUsed;
    }

    public String getRunrate() {
        return runrate;
    }

    public void setRunrate(String runrate) {
        this.runrate = runrate;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(runs);
        dest.writeValue(wickets);
        dest.writeValue(overs);
        dest.writeValue(bowlersUsed);
        dest.writeValue(runrate);
    }

    public int describeContents() {
        return 0;
    }

}