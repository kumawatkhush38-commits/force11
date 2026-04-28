package com.sp.force11.Pojo;

import com.google.gson.annotations.SerializedName;

public class DataItem{

	@SerializedName("totalpoints")
	private int totalpoints;

	@SerializedName("image")
	private String image;

	@SerializedName("role")
	private String role;

	@SerializedName("playingstatus")
	private int playingstatus;

	@SerializedName("totalSelected")
	private float  totalSelected;

	@SerializedName("vicecaptain")
	private int vicecaptain;

	@SerializedName("vicecaptainSelected")
	private float  vicecaptainSelected;

	@SerializedName("team")
	private String team;

	@SerializedName("captain")
	private int captain;

	@SerializedName("image1")
	private String image1;

	@SerializedName("points")
	private String points;

	@SerializedName("name")
	private String name;

	@SerializedName("isSelected")
	private boolean isSelected;

	@SerializedName("id")
	private String id;

	@SerializedName("captainSelected")
	private float  captainSelected;

	@SerializedName("credit")
	private int credit;

	@SerializedName("playerid")
	private String playerid;

	public int getTotalpoints(){
		return totalpoints;
	}

	public String getImage(){
		return image;
	}

	public String getRole(){
		return role;
	}

	public int getPlayingstatus(){
		return playingstatus;
	}

	public float  getTotalSelected(){
		return totalSelected;
	}

	public int getVicecaptain(){
		return vicecaptain;
	}

	public float  getVicecaptainSelected(){
		return vicecaptainSelected;
	}

	public String getTeam(){
		return team;
	}

	public int getCaptain(){
		return captain;
	}

	public String getImage1(){
		return image1;
	}

	public String getPoints(){
		return points;
	}

	public String getName(){
		return name;
	}

	public boolean isIsSelected(){
		return isSelected;
	}

	public String getId(){
		return id;
	}

	public float  getCaptainSelected(){
		return captainSelected;
	}

	public int getCredit(){
		return credit;
	}

	public String getPlayerid(){
		return playerid;
	}
}