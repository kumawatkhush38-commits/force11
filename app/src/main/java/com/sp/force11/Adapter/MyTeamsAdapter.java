package com.sp.force11.Adapter;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Activity.PreviewActivity;
import com.sp.force11.Pojo.MyTeamsPlayersGetSet;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class MyTeamsAdapter extends RecyclerView.Adapter<MyTeamsAdapter.TeamsViewHolder>{

    Context context;
    ArrayList<TeamsGetSet> list;

    SportsData sport_category;
    UserSessionManager session;
    GlobalVariables gv;
    String type,from;

    public MyTeamsAdapter(Context context, ArrayList<TeamsGetSet> list, SportsData sport_category, String type,String from) {
        this.context = context;
        this.list = list;
        this.sport_category = sport_category;
        this.type = type;
        this.from = from;

        session = new UserSessionManager(context);
        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public TeamsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new TeamsViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.team_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull TeamsViewHolder holder, int i) {
        holder.teamName.setText(session.getTeamName()+"("+list.get(i).getTeamnumber()+")");
        holder.team1Name.setText(gv.getTeam1_name());
        holder.team2Name.setText(gv.getTeam2_name());

        if(type.equals("view")){
            holder.switchTeamSelection.setVisibility(View.GONE);
        } else {
            holder.switchTeamSelection.setVisibility(View.VISIBLE);
        }

        String captainId = "", vice_captainId = "";
        int team1 = 0, team2 = 0;
        ArrayList<MyTeamsPlayersGetSet> players = list.get(i).getPlayer();
        for(int j = 0; j<players.size(); j++){
            MyTeamsPlayersGetSet zz = players.get(j);
            if(zz.getTeam().equals(list.get(i).getTeam1Id())) {
                team1++;
                zz.setTeam("team1");
            } else {
                team2++;
                zz.setTeam("team2");
            }

            if(zz.getId().equals(list.get(i).getCaptain_id())){
                holder.captainName.setText(zz.getName());
                captainId = zz.getId();
                if(!zz.getPlayerimg().equals(""))
                    Picasso.get().load(zz.getPlayerimg()).into(holder.captainImage);

                if(zz.getTeam().equals("team1") || zz.getTeam().equals(gv.getTeam1_name())) {
                    if(!gv.getTeam1Color().equals("")) {
                        holder.captainImage.setBorderColor(Color.parseColor(gv.getTeam1Color()));
                        holder.captainName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.captainName.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.captainName.setTextColor(context.getResources().getColor(R.color.text_color));

                        holder.captain.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.captain.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.captain.setTextColor(context.getResources().getColor(R.color.text_color));
                    }
                } else {
                    if(!gv.getTeam2Color().equals("")) {
                        holder.captainImage.setBorderColor(Color.parseColor(gv.getTeam2Color()));
                        holder.captainName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                            holder.captainName.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.captainName.setTextColor(context.getResources().getColor(R.color.text_color));

                        holder.captain.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.captain.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.captain.setTextColor(context.getResources().getColor(R.color.text_color));

                    }
                }
            }

            if(zz.getId().equals(list.get(i).getVicecaptain_id())){
                vice_captainId = zz.getId();
                holder.viceCaptainName.setText(zz.getName());
                if(!zz.getPlayerimg().equals(""))
                    Picasso.get().load(zz.getPlayerimg()).into(holder.viceCaptainImage);

                if(zz.getTeam().equals("team1") || zz.getTeam().equals(gv.getTeam1_name())) {
                    if(!gv.getTeam1Color().equals("")) {
                        holder.viceCaptainImage.setBorderColor(Color.parseColor(gv.getTeam1Color()));
                        holder.viceCaptainName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.viceCaptainName.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.viceCaptainName.setTextColor(context.getResources().getColor(R.color.text_color));

                        holder.viceCaptain.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.viceCaptain.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.viceCaptain.setTextColor(context.getResources().getColor(R.color.text_color));
                    }
                } else {
                    if(!gv.getTeam2Color().equals("")) {
                        holder.viceCaptainName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                        holder.viceCaptainImage.setBorderColor(Color.parseColor(gv.getTeam2Color()));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                            holder.viceCaptainName.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.viceCaptainName.setTextColor(context.getResources().getColor(R.color.text_color));

                        holder.viceCaptain.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));

                        if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                            holder.viceCaptain.setTextColor(context.getResources().getColor(R.color.white));
                        else
                            holder.viceCaptain.setTextColor(context.getResources().getColor(R.color.text_color));
                    }
                }

            }

        }

        holder.team1Count.setText(String.valueOf(team1));
        holder.team2Count.setText(String.valueOf(team2));

        holder.rolesLL.removeAllViews();
        if(sport_category != null) {
            for (PlayerPosition zz : sport_category.getPlayer_positions()) {
                String role = zz.getCode();
                int count = 0;
                for (MyTeamsPlayersGetSet xx : players) {
                    if (xx.getRole().equals(role))
                        count++;
                }

                View view;
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                view = inflater.inflate(R.layout.teams_role_single, null);

                TextView roleName, roleSize;
                roleName = view.findViewById(R.id.roleName);
                roleSize = view.findViewById(R.id.roleSize);

                roleName.setText(zz.getName());
                Log.d("role", "onBindViewHolder: " + roleName);
                roleSize.setText(String.valueOf(count));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.weight = 1.0f;
                params.gravity = Gravity.CENTER;
                view.setLayoutParams(params);

                holder.rolesLL.addView(view);
            }
        }

        String finalCaptainId = captainId;
        String finalVice_captainId = vice_captainId;
        holder.editTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.startActivity(
                        new Intent(context, CreateTeamActivity.class)
                                .putExtra("Edit",true)
                                .putExtra("teamNumber",list.get(i).getTeamnumber())
                                .putExtra("captain_id", finalCaptainId)
                                .putExtra("vicecaptain_id", finalVice_captainId)
                                .putParcelableArrayListExtra("PlayersFromTeam",players)
                );
            }
        });

        holder.cloneTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.startActivity(
                        new Intent(context, CreateTeamActivity.class)
                                .putExtra("Edit",true)
                                .putExtra("teamNumber",(list.size()+1))
                                .putExtra("captain_id", finalCaptainId)
                                .putExtra("vicecaptain_id", finalVice_captainId)
                                .putParcelableArrayListExtra("PlayersFromTeam",players)
                );
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<PlayersGetSet> selected = new ArrayList<>();
                ArrayList<PlayerPosition> player_position = sport_category.getPlayer_positions();

                for(MyTeamsPlayersGetSet zz:list.get(i).getPlayer()){
                    PlayersGetSet received = new PlayersGetSet();
                    if(zz.getId().equals(list.get(i).getCaptain_id()))
                        received.setCaptain(true);
                    else
                        received.setCaptain(false);
                    if(zz.getId().equals(list.get(i).getVicecaptain_id()))
                        received.setVicecaptain(true);
                    else
                        received.setVicecaptain(false);

                    received.setCredit(zz.getCredit());
                    received.setTeam(zz.getTeam());
                    received.setImage(zz.getPlayerimg());
                    received.setName(zz.getName());
                    received.setPlayerid(zz.getId());
                    received.setRole(zz.getRole());
                    Log.d("role", "onBindViewHolder: " + zz.getRole());
                    received.setPosition_new(zz.getRole());
                    received.setPlayingstatus(zz.getPlayingstatus());

                    selected.add(received);
                }

                context.startActivity(
                        new Intent(context, PreviewActivity.class)
                                .putParcelableArrayListExtra("selectedPlayers",selected)
                                .putParcelableArrayListExtra("player_position",player_position)
                                .putExtra("awayTeam",holder.team1Name.getText().toString())
                                .putExtra("homeTeam",holder.team2Name.getText().toString())
                                .putExtra("totalPlayers",sport_category.getMax_players())
                                .putExtra("teamNumber",list.get(i).getTeamnumber())
                                .putExtra("maxCredit",sport_category.getMax_credits())
                                .putExtra("category",sport_category.getCategory())

                );
            }
        });

        if(from.equals("live")) {
            holder.editTeam.setVisibility(View.GONE);
            holder.cloneTeam.setVisibility(View.GONE);
            holder.shareTeam.setVisibility(View.GONE);
        } else {
            holder.editTeam.setVisibility(View.VISIBLE);
            holder.cloneTeam.setVisibility(View.VISIBLE);
            holder.shareTeam.setVisibility(View.VISIBLE);
        }

        if(!type.equals("view") && list.get(i).isSelected()){
            holder.teamRL.setForeground(context.getDrawable(R.drawable.picked_team_forground));
            holder.switchTeamSelection.setVisibility(View.GONE);
        } else {
            if(list.get(i).isPicked()){
                holder.teamRL.setForeground(context.getDrawable(R.drawable.picked_team_forground));
            } else
                holder.teamRL.setForeground(null);
        }

        holder.switchTeamSelection.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    list.get(i).setPicked(true);
                } else
                    list.get(i).setPicked(false);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class TeamsViewHolder extends RecyclerView.ViewHolder {
        TextView teamName,team1Name,team1Count,team2Name,team2Count,captain,captainName,viceCaptain,viceCaptainName;
        ImageView editTeam,cloneTeam,shareTeam;
        CircleImageView captainImage,viceCaptainImage;
        LinearLayout rolesLL;
        RelativeLayout teamRL;
        CheckBox switchTeamSelection;
        public TeamsViewHolder(@NonNull View v) {
            super(v);

            teamName = v.findViewById(R.id.teamName);
            team1Name = v.findViewById(R.id.team1Name);
            team1Count = v.findViewById(R.id.team1Count);
            team2Name = v.findViewById(R.id.team2Name);
            team2Count = v.findViewById(R.id.team2Count);
            captain = v.findViewById(R.id.captain);
            captainName = v.findViewById(R.id.captainName);
            viceCaptain = v.findViewById(R.id.viceCaptain);
            viceCaptainName = v.findViewById(R.id.viceCaptainName);

            editTeam = v.findViewById(R.id.editTeam);
            cloneTeam = v.findViewById(R.id.cloneTeam);
            shareTeam = v.findViewById(R.id.shareTeam);
            captainImage = v.findViewById(R.id.captainImage);
            viceCaptainImage = v.findViewById(R.id.viceCaptainImage);

            rolesLL = v.findViewById(R.id.rolesLL);
            switchTeamSelection = v.findViewById(R.id.switchTeamSelection);
            teamRL = v.findViewById(R.id.teamRL);
        }
    }
}
