package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class UserTeams implements Parcelable{
    String _id,captain,vicecaptain,onestar,twostar,threestar;

    protected UserTeams(Parcel in) {
        _id = in.readString();
        captain = in.readString();
        vicecaptain = in.readString();
        onestar = in.readString();
        twostar = in.readString();
        threestar = in.readString();
    }

    public static final Creator<UserTeams> CREATOR = new Creator<UserTeams>() {
        @Override
        public UserTeams createFromParcel(Parcel in) {
            return new UserTeams(in);
        }

        @Override
        public UserTeams[] newArray(int size) {
            return new UserTeams[size];
        }
    };

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        this.captain = captain;
    }

    public String getVicecaptain() {
        return vicecaptain;
    }

    public void setVicecaptain(String vicecaptain) {
        this.vicecaptain = vicecaptain;
    }

    public String getOnestar() {
        return onestar;
    }

    public void setOnestar(String onestar) {
        this.onestar = onestar;
    }

    public String getTwostar() {
        return twostar;
    }

    public void setTwostar(String twostar) {
        this.twostar = twostar;
    }

    public String getThreestar() {
        return threestar;
    }

    public void setThreestar(String threestar) {
        this.threestar = threestar;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(_id);
        dest.writeString(captain);
        dest.writeString(vicecaptain);
        dest.writeString(onestar);
        dest.writeString(twostar);
        dest.writeString(threestar);
    }
}
