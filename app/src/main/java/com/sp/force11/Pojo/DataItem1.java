package com.sp.force11.Pojo;

import com.google.gson.annotations.SerializedName;

public class DataItem1 {

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("bonus")
    private int bonus;

    @SerializedName("bonus_type")
    private String bonusType;

    @SerializedName("max_amount")
    private int maxAmount;

    @SerializedName("_id")
    private String id;

    @SerializedName("offer_code")
    private String offerCode;

    @SerializedName("title")
    private String title;

    @SerializedName("type")
    private String type;

    @SerializedName("user_time")
    private int userTime;

    public String getCreatedAt() {
        return createdAt;
    }

    public int getBonus() {
        return bonus;
    }

    public String getBonusType() {
        return bonusType;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public String getId() {
        return id;
    }

    public String getOfferCode() {
        return offerCode;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public int getUserTime() {
        return userTime;
    }
}