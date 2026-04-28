package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FallOfWicket implements Parcelable {
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("runs")
    @Expose
    private String runs;
    @SerializedName("balls")
    @Expose
    private String balls;
    @SerializedName("score_at_dismissal")
    @Expose
    private String scoreAtDismissal;
    @SerializedName("overs_at_dismissal")
    @Expose
    private String oversAtDismissal;
    @SerializedName("number")
    @Expose
    private Integer number;
    @SerializedName("dismissal")
    @Expose
    private String dismissal;
    public final static Creator<FallOfWicket> CREATOR = new Creator<FallOfWicket>() {


        public FallOfWicket createFromParcel(android.os.Parcel in) {
            return new FallOfWicket(in);
        }

        public FallOfWicket[] newArray(int size) {
            return (new FallOfWicket[size]);
        }

    }
            ;

    @SuppressWarnings({
            "unchecked"
    })
    protected FallOfWicket(android.os.Parcel in) {
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.runs = ((String) in.readValue((String.class.getClassLoader())));
        this.balls = ((String) in.readValue((String.class.getClassLoader())));
        this.scoreAtDismissal = ((String) in.readValue((String.class.getClassLoader())));
        this.oversAtDismissal = ((String) in.readValue((String.class.getClassLoader())));
        this.number = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.dismissal = ((String) in.readValue((String.class.getClassLoader())));
    }

    public FallOfWicket() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getScoreAtDismissal() {
        return scoreAtDismissal;
    }

    public void setScoreAtDismissal(String scoreAtDismissal) {
        this.scoreAtDismissal = scoreAtDismissal;
    }

    public String getOversAtDismissal() {
        return oversAtDismissal;
    }

    public void setOversAtDismissal(String oversAtDismissal) {
        this.oversAtDismissal = oversAtDismissal;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getDismissal() {
        return dismissal;
    }

    public void setDismissal(String dismissal) {
        this.dismissal = dismissal;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(runs);
        dest.writeValue(balls);
        dest.writeValue(scoreAtDismissal);
        dest.writeValue(oversAtDismissal);
        dest.writeValue(number);
        dest.writeValue(dismissal);
    }

    public int describeContents() {
        return 0;
    }

}