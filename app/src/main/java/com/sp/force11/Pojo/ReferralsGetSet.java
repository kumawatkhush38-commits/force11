package com.sp.force11.Pojo;

import java.util.ArrayList;

public class ReferralsGetSet {
    Boolean success, status;
    String message;
    int totalamount;
    ArrayList<Data> data;

    public class Data {
        public String get_id() {
            return _id;
        }

        public void set_id(String _id) {
            this._id = _id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getTeam() {
            return team;
        }

        public void setTeam(String team) {
            this.team = team;
        }

//        public int getMobile() {
//            return mobile;
//        }
//
//        public void setMobile(int mobile) {
//            this.mobile = mobile;
//        }

        String _id, email, image, team, message;
        int amount,totalamount;
//        int mobile;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }


        public int getAmount() {
            return amount;
        }
        public void setAmount(int totalamount) {
            this.amount = amount;
        }
        public int getTotalAmount() {
            return totalamount;
        }

        public void setTotalAmount(int totalamount) {
            this.totalamount = totalamount;
        }

    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ArrayList<Data> getData() {
        return data;
    }

    public void setData(ArrayList<Data> data) {
        this.data = data;
    }


    public int getTotalAmount() {
        return totalamount;
    }

    public void setTotalAmount(int totalamount) {
        this.totalamount = totalamount;
    }
}
