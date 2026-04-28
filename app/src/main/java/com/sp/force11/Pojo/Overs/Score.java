package com.sp.force11.Pojo.Overs;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class Score implements Parcelable{

    String ball,score;
    int noball_run,wide_run,bye_run,legbye_run,bat_run;
    boolean wicket;

    public Score() {

    }

    protected Score(Parcel in) {
        ball = in.readString();
        score = in.readString();
        noball_run = in.readInt();
        wide_run = in.readInt();
        bye_run = in.readInt();
        legbye_run = in.readInt();
        bat_run = in.readInt();
        wicket = in.readByte() != 0;
    }

    public static final Creator<Score> CREATOR = new Creator<Score>() {
        @Override
        public Score createFromParcel(Parcel in) {
            return new Score(in);
        }

        @Override
        public Score[] newArray(int size) {
            return new Score[size];
        }
    };

    public String getBall() {
        return ball;
    }

    public void setBall(String ball) {
        this.ball = ball;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public int getNoball_run() {
        return noball_run;
    }

    public void setNoball_run(int noball_run) {
        this.noball_run = noball_run;
    }

    public int getWide_run() {
        return wide_run;
    }

    public void setWide_run(int wide_run) {
        this.wide_run = wide_run;
    }

    public int getBye_run() {
        return bye_run;
    }

    public void setBye_run(int bye_run) {
        this.bye_run = bye_run;
    }

    public int getLegbye_run() {
        return legbye_run;
    }

    public void setLegbye_run(int legbye_run) {
        this.legbye_run = legbye_run;
    }

    public int getBat_run() {
        return bat_run;
    }

    public void setBat_run(int bat_run) {
        this.bat_run = bat_run;
    }

    public boolean isWicket() {
        return wicket;
    }

    public void setWicket(boolean wicket) {
        this.wicket = wicket;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(ball);
        dest.writeString(score);
        dest.writeInt(noball_run);
        dest.writeInt(wide_run);
        dest.writeInt(bye_run);
        dest.writeInt(legbye_run);
        dest.writeInt(bat_run);
        dest.writeByte((byte) (wicket ? 1 : 0));
    }
}
