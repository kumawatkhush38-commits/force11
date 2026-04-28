package com.sp.force11.Pojo;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class TransactionGetSet {

    @SerializedName("success")
    private Boolean success;
    @SerializedName("message")
    private String message;
//    @SerializedName("status")
//    private Boolean status;
    @SerializedName("data")
    private ArrayList<TransactionGetSet> data;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

//    public boolean getStatus() {
//        return status;
//    }
//
//    public void setStatus(boolean status) {
//        this.status = status;
//    }

    public ArrayList<TransactionGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<TransactionGetSet> data) {
        this.data = data;
    }


    @SerializedName("id")
    private String id;
    @SerializedName("transaction_type")
    private String transactionType;
    @SerializedName("type")
    private String type;
    @SerializedName("amount_type")
    private String amountType;
    @SerializedName("amount")
    private String amount;
    @SerializedName("team")
    private String team;
    @SerializedName("date_time")
    private String dateTime;
    @SerializedName("txnid")
    private String txnid;
    @SerializedName("paymentStatus")
    private int paymentStatus = 1;
    @SerializedName("date")
    private String date;

    public int getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(int paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAmountType() {
        return amountType;
    }

    public void setAmountType(String amountType) {
        this.amountType = amountType;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getTxnid() {
        return txnid;
    }

    public void setTxnid(String txnid) {
        this.txnid = txnid;
    }
}

