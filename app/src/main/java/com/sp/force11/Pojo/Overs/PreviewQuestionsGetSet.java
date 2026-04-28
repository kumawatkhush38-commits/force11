package com.sp.force11.Pojo.Overs;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class PreviewQuestionsGetSet implements Parcelable {

    String _id,question,given_answer,correct_answer;
    double actual_point;

    protected PreviewQuestionsGetSet(Parcel in) {
        _id = in.readString();
        question = in.readString();
        given_answer = in.readString();
        correct_answer = in.readString();
        actual_point = in.readDouble();
    }

    public PreviewQuestionsGetSet() {
    }

    public static final Creator<PreviewQuestionsGetSet> CREATOR = new Creator<PreviewQuestionsGetSet>() {
        @Override
        public PreviewQuestionsGetSet createFromParcel(Parcel in) {
            return new PreviewQuestionsGetSet(in);
        }

        @Override
        public PreviewQuestionsGetSet[] newArray(int size) {
            return new PreviewQuestionsGetSet[size];
        }
    };

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getGiven_answer() {
        return given_answer;
    }

    public void setGiven_answer(String given_answer) {
        this.given_answer = given_answer;
    }

    public String getCorrect_answer() {
        return correct_answer;
    }

    public void setCorrect_answer(String correct_answer) {
        this.correct_answer = correct_answer;
    }

    public double getActual_point() {
        return actual_point;
    }

    public void setActual_point(double actual_point) {
        this.actual_point = actual_point;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(_id);
        dest.writeString(question);
        dest.writeString(given_answer);
        dest.writeString(correct_answer);
        dest.writeDouble(actual_point);
    }
}
