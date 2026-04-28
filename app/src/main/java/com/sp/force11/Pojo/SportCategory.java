package com.sp.force11.Pojo;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class SportCategory{

	@SerializedName("player_positions")
	private List<PlayerPositionsItem> playerPositions;

	@SerializedName("min_players_per_team")
	private int minPlayersPerTeam;

	@SerializedName("name")
	private String name;

	@SerializedName("max_credits")
	private int maxCredits;

	@SerializedName("icon")
	private String icon;

	@SerializedName("id")
	private int id;

	@SerializedName("max_players")
	private int maxPlayers;

	@SerializedName("category")
	private String category;

	public List<PlayerPositionsItem> getPlayerPositions(){
		return playerPositions;
	}

	public int getMinPlayersPerTeam(){
		return minPlayersPerTeam;
	}

	public String getName(){
		return name;
	}

	public int getMaxCredits(){
		return maxCredits;
	}

	public String getIcon(){
		return icon;
	}

	public int getId(){
		return id;
	}

	public int getMaxPlayers(){
		return maxPlayers;
	}

	public String getCategory(){
		return category;
	}
}