package com.sp.force11.Pojo.Scoreboard;

import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ExtraRuns implements Parcelable {
    @SerializedName("byes")
    @Expose
    private int byes;
    @SerializedName("legbyes")
    @Expose
    private int legbyes;
    @SerializedName("wides")
    @Expose
    private int wides;
    @SerializedName("noballs")
    @Expose
    private int noballs;
    @SerializedName("penalty")
    @Expose
    private String penalty;
    @SerializedName("total")
    @Expose
    private int total;
    public final static Creator<ExtraRuns> CREATOR = new Creator<ExtraRuns>() {


        public ExtraRuns createFromParcel(android.os.Parcel in) {
            return new ExtraRuns(in);
        }

        public ExtraRuns[] newArray(int size) {
            return (new ExtraRuns[size]);
        }

    }
            ;

    @SuppressWarnings({
            "unchecked"
    })
    protected ExtraRuns(android.os.Parcel in) {
        this.byes = ((int) in.readValue((int.class.getClassLoader())));
        this.legbyes = ((int) in.readValue((int.class.getClassLoader())));
        this.wides = ((int) in.readValue((int.class.getClassLoader())));
        this.noballs = ((int) in.readValue((int.class.getClassLoader())));
        this.penalty = ((String) in.readValue((String.class.getClassLoader())));
        this.total = ((int) in.readValue((int.class.getClassLoader())));
    }

    public ExtraRuns() {
    }

    public int getByes() {
        return byes;
    }

    public void setByes(int byes) {
        this.byes = byes;
    }

    public int getLegbyes() {
        return legbyes;
    }

    public void setLegbyes(int legbyes) {
        this.legbyes = legbyes;
    }

    public int getWides() {
        return wides;
    }

    public void setWides(int wides) {
        this.wides = wides;
    }

    public int getNoballs() {
        return noballs;
    }

    public void setNoballs(int noballs) {
        this.noballs = noballs;
    }

    public String getPenalty() {
        return penalty;
    }

    public void setPenalty(String penalty) {
        this.penalty = penalty;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(byes);
        dest.writeValue(legbyes);
        dest.writeValue(wides);
        dest.writeValue(noballs);
        dest.writeValue(penalty);
        dest.writeValue(total);
    }

    public int describeContents() {
        return 0;
    }

}