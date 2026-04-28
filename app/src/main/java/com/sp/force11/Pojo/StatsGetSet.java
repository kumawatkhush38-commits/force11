package com.sp.force11.Pojo;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class StatsGetSet{

	@SerializedName("data")
	private List<DataItem> data;

	@SerializedName("success")
	private boolean success;

	@SerializedName("sport_category")
	private SportCategory sportCategory;

	@SerializedName("message")
	private String message;

	@SerializedName("status")
	private boolean status;

	public List<DataItem> getData(){
		return data;
	}

	public boolean isSuccess(){
		return success;
	}

	public SportCategory getSportCategory(){
		return sportCategory;
	}

	public String getMessage(){
		return message;
	}

	public boolean isStatus(){
		return status;
	}
}