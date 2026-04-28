package com.sp.force11.Pojo.Overs;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class Options implements Parcelable{

    String value;
    boolean selected = false;


    protected Options(Parcel in) {
        value = in.readString();
        selected = in.readByte() != 0;
    }

    public static final Creator<Options> CREATOR = new Creator<Options>() {
        @Override
        public Options createFromParcel(Parcel in) {
            return new Options(in);
        }

        @Override
        public Options[] newArray(int size) {
            return new Options[size];
        }
    };

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(value);
        dest.writeByte((byte) (selected ? 1 : 0));
    }
}
