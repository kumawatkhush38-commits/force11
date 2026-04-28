package com.sp.force11.Pojo;

import java.util.ArrayList;

public class bannersGetSet {

    boolean success,status;
    String message;
    ArrayList<bannersGetSet> data;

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

    public ArrayList<bannersGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<bannersGetSet> data) {
        this.data = data;
    }

    String url,image,bannerType;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getBannerType() {
        return bannerType;
    }

    public void setBannerType(String bannerType) {
        this.bannerType = bannerType;
    }
}
