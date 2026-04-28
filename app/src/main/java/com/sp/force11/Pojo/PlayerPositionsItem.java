package com.sp.force11.Pojo;

import com.google.gson.annotations.SerializedName;

public class PlayerPositionsItem{

	@SerializedName("full_name")
	private String fullName;

	@SerializedName("code")
	private String code;

	@SerializedName("min_players_per_team")
	private int minPlayersPerTeam;

	@SerializedName("name")
	private String name;

	@SerializedName("icon")
	private String icon;

	@SerializedName("max_players_per_team")
	private int maxPlayersPerTeam;

	@SerializedName("id")
	private int id;

	@SerializedName("sport_category_id")
	private int sportCategoryId;

	public String getFullName(){
		return fullName;
	}

	public String getCode(){
		return code;
	}

	public int getMinPlayersPerTeam(){
		return minPlayersPerTeam;
	}

	public String getName(){
		return name;
	}

	public String getIcon(){
		return icon;
	}

	public int getMaxPlayersPerTeam(){
		return maxPlayersPerTeam;
	}

	public int getId(){
		return id;
	}

	public int getSportCategoryId(){
		return sportCategoryId;
	}
}