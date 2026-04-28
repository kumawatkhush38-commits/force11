package com.sp.force11.Pojo;

import java.util.ArrayList;

public class UpcomingMatches{

    boolean success;
    String message;
    UpcomingMatches data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UpcomingMatches getData() {
        return data;
    }

    public void setData(UpcomingMatches data) {
        this.data = data;
    }

    // Data
    ArrayList<MyUpcomingMatches> upcomingMatches;

    public ArrayList<MyUpcomingMatches> getUpcomingMatches() {
        return upcomingMatches;
    }

    public void setUpcomingMatches(ArrayList<MyUpcomingMatches> upcomingMatches) {
        this.upcomingMatches = upcomingMatches;
    }
}
