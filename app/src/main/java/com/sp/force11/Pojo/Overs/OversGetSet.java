package com.sp.force11.Pojo.Overs;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class OversGetSet implements Parcelable{

    boolean success,status;
    String message;

    ArrayList<OversGetSet> data;

    protected OversGetSet(Parcel in) {
        success = in.readByte() != 0;
        status = in.readByte() != 0;
        message = in.readString();
        data = in.createTypedArrayList(OversGetSet.CREATOR);
        overId = in.readString();
        _id = in.readString();
        overNo = in.readString();
        teamId = in.readString();
        matchId = in.readString();
        teamName = in.readString();
        over_start_status = in.readString();
        is_joined_over = in.readByte() != 0;
        questions = in.createTypedArrayList(Questions.CREATOR);
        score = in.createTypedArrayList(Score.CREATOR);
    }

    public static final Creator<OversGetSet> CREATOR = new Creator<OversGetSet>() {
        @Override
        public OversGetSet createFromParcel(Parcel in) {
            return new OversGetSet(in);
        }

        @Override
        public OversGetSet[] newArray(int size) {
            return new OversGetSet[size];
        }
    };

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

    public ArrayList<OversGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<OversGetSet> data) {
        this.data = data;
    }

    String overId,_id,overNo,teamId,matchId,teamName,over_start_status;
    boolean is_joined_over;
    ArrayList<Questions> questions;
    ArrayList<Score> score;

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getOverNo() {
        return overNo;
    }

    public void setOverNo(String overNo) {
        this.overNo = overNo;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public ArrayList<Questions> getQuestions() {
        return questions;
    }

    public void setQuestions(ArrayList<Questions> questions) {
        this.questions = questions;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public ArrayList<Score> getScore() {
        return score;
    }

    public void setScore(ArrayList<Score> score) {
        this.score = score;
    }

    public String getOver_start_status() {
        return over_start_status;
    }

    public void setOver_start_status(String over_start_status) {
        this.over_start_status = over_start_status;
    }

    public String getOverId() {
        return overId;
    }

    public void setOverId(String overId) {
        this.overId = overId;
    }

    public boolean isIs_joined_over() {
        return is_joined_over;
    }

    public void setIs_joined_over(boolean is_joined_over) {
        this.is_joined_over = is_joined_over;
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
        dest.writeString(overId);
        dest.writeString(_id);
        dest.writeString(overNo);
        dest.writeString(teamId);
        dest.writeString(matchId);
        dest.writeString(teamName);
        dest.writeString(over_start_status);
        dest.writeByte((byte) (is_joined_over ? 1 : 0));
        dest.writeTypedList(questions);
        dest.writeTypedList(score);
    }
}
