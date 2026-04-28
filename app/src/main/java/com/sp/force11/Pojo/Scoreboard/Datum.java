package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class Datum implements Parcelable {
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("short_name")
    @Expose
    private String short_name;
    @SerializedName("scores")
    @Expose
    private String scores;
    @SerializedName("batsmen")
    @Expose
    private ArrayList<Batsman> batsmen;
    @SerializedName("extra_runs")
    @Expose
    private ExtraRuns extraRuns;
    @SerializedName("equations")
    @Expose
    private Equations equations;
    @SerializedName("did_not_bat")
    @Expose
    private String didNotBat;
    @SerializedName("bowlers")
    @Expose
    private ArrayList<Bowler> bowlers;
    @SerializedName("fall_of_wickets")
    @Expose
    private ArrayList<FallOfWicket> fallOfWickets;
    public final static Creator<Datum> CREATOR = new Creator<Datum>() {


        public Datum createFromParcel(android.os.Parcel in) {
            return new Datum(in);
        }

        public Datum[] newArray(int size) {
            return (new Datum[size]);
        }

    }
            ;

    @SuppressWarnings({
            "unchecked"
    })
    protected Datum(android.os.Parcel in) {
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.short_name = ((String) in.readValue((String.class.getClassLoader())));
        this.scores = ((String) in.readValue((String.class.getClassLoader())));
        in.readList(this.batsmen, (Batsman.class.getClassLoader()));
        this.extraRuns = ((ExtraRuns) in.readValue((ExtraRuns.class.getClassLoader())));
        this.equations = ((Equations) in.readValue((Equations.class.getClassLoader())));
        this.didNotBat = ((String) in.readValue((String.class.getClassLoader())));
        in.readList(this.bowlers, (Bowler.class.getClassLoader()));
        in.readList(this.fallOfWickets, (FallOfWicket.class.getClassLoader()));
    }

    public Datum() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScores() {
        return scores;
    }

    public void setScores(String scores) {
        this.scores = scores;
    }

    public ArrayList<Batsman> getBatsmen() {
        return batsmen;
    }

    public void setBatsmen(ArrayList<Batsman> batsmen) {
        this.batsmen = batsmen;
    }

    public ExtraRuns getExtraRuns() {
        return extraRuns;
    }

    public void setExtraRuns(ExtraRuns extraRuns) {
        this.extraRuns = extraRuns;
    }

    public Equations getEquations() {
        return equations;
    }

    public void setEquations(Equations equations) {
        this.equations = equations;
    }

    public String getDidNotBat() {
        return didNotBat;
    }

    public void setDidNotBat(String didNotBat) {
        this.didNotBat = didNotBat;
    }

    public ArrayList<Bowler> getBowlers() {
        return bowlers;
    }

    public void setBowlers(ArrayList<Bowler> bowlers) {
        this.bowlers = bowlers;
    }

    public ArrayList<FallOfWicket> getFallOfWickets() {
        return fallOfWickets;
    }

    public void setFallOfWickets(ArrayList<FallOfWicket> fallOfWickets) {
        this.fallOfWickets = fallOfWickets;
    }

    public String getShort_name() {
        return short_name;
    }

    public void setShort_name(String short_name) {
        this.short_name = short_name;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(short_name);
        dest.writeValue(scores);
        dest.writeList(batsmen);
        dest.writeValue(extraRuns);
        dest.writeValue(equations);
        dest.writeValue(didNotBat);
        dest.writeList(bowlers);
        dest.writeList(fallOfWickets);
    }

    public int describeContents() {
        return 0;
    }

}