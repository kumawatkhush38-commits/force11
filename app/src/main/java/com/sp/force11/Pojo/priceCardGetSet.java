package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class priceCardGetSet implements Parcelable {

    String challengersId,prize_name,image,winners,price,total,gift_type,type,_id;
    int min_position,max_position;

    protected priceCardGetSet(Parcel in) {
        challengersId = in.readString();
        prize_name = in.readString();
        image = in.readString();
        winners = in.readString();
        price = in.readString();
        min_position = in.readInt();
        max_position = in.readInt();
        total = in.readString();
        gift_type = in.readString();
        type = in.readString();
        _id = in.readString();
    }

    public static final Creator<priceCardGetSet> CREATOR = new Creator<priceCardGetSet>() {
        @Override
        public priceCardGetSet createFromParcel(Parcel in) {
            return new priceCardGetSet(in);
        }

        @Override
        public priceCardGetSet[] newArray(int size) {
            return new priceCardGetSet[size];
        }
    };

    public String getChallengersId() {
        return challengersId;
    }

    public void setChallengersId(String challengersId) {
        this.challengersId = challengersId;
    }

    public String getPrize_name() {
        return prize_name;
    }

    public void setPrize_name(String prize_name) {
        this.prize_name = prize_name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getWinners() {
        return winners;
    }

    public void setWinners(String winners) {
        this.winners = winners;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public int getMin_position() {
        return min_position;
    }

    public void setMin_position(int min_position) {
        this.min_position = min_position;
    }

    public int getMax_position() {
        return max_position;
    }

    public void setMax_position(int max_position) {
        this.max_position = max_position;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getGift_type() {
        return gift_type;
    }

    public void setGift_type(String gift_type) {
        this.gift_type = gift_type;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(challengersId);
        dest.writeString(prize_name);
        dest.writeString(image);
        dest.writeString(winners);
        dest.writeString(price);
        dest.writeInt(min_position);
        dest.writeInt(max_position);
        dest.writeString(total);
        dest.writeString(gift_type);
        dest.writeString(type);
        dest.writeString(_id);
    }
}
