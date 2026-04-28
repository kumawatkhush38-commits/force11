package com.sp.force11.Pojo;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class GetOffers{

	@SerializedName("data")
	private List<DataItem1> data;

	@SerializedName("success")
	private boolean success;

	@SerializedName("message")
	private String message;

	@SerializedName("status")
	private boolean status;

	public List<DataItem1> getData(){
		return data;
	}

	public boolean isSuccess(){
		return success;
	}

	public String getMessage(){
		return message;
	}

	public boolean isStatus(){
		return status;
	}
}