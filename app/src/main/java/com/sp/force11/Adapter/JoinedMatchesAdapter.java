package com.sp.force11.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Activity.ChallengesActivity;
import com.sp.force11.Activity.LiveChallengesActivity;
import com.sp.force11.Pojo.JoinedMatches;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.GlobalVariables;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class JoinedMatchesAdapter extends RecyclerView.Adapter<JoinedMatchesAdapter.MatchesViewHolder>{

    Context context;
    ArrayList<JoinedMatches> list;
    String type;
    GlobalVariables gv;

    public JoinedMatchesAdapter(Context context, ArrayList<JoinedMatches> list, String type) {
        this.context = context;
        this.list = list;
        this.type = type;

        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public MatchesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MatchesViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.match_list_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MatchesViewHolder holder, int position) {
        holder.seriesName.setText(list.get(position).getSeries_name());
        holder.team1Name.setText(list.get(position).getTeam1ShortName());
        holder.team2Name.setText(list.get(position).getTeam2ShortName());
        holder.team1FullName.setText(list.get(position).getTeam1fullname());
        holder.team2FullName.setText(list.get(position).getTeam2fullname());

        Picasso.get().load(list.get(position).getTeam1logo()).into(holder.team1Logo);
        Picasso.get().load(list.get(position).getTeam2logo()).into(holder.team2Logo);
        Picasso.get().load(list.get(position).getTeam1logo()).into(holder.team1LogoBg);
        Picasso.get().load(list.get(position).getTeam2logo()).into(holder.team2LogoBg);

//        if(list.get(position).getMega().equals("0")){
            holder.megaPrizeLL.setVisibility(View.GONE);
//        } else {
//            holder.megaPrize.setText("₹ "+AppUtils.StringifyNumber(list.get(position).getMega()));
//            holder.megaPrize.setVisibility(View.VISIBLE);
//        }

        holder.joinDetails.setVisibility(View.VISIBLE);
        holder.countContests.setText(list.get(position).getJoinedcontest()+" Contests");
        holder.countTeams.setText(list.get(position).getTotal_teams()+" Teams");

        if (type.equals("upcoming")){
            AppUtils.setCountDownTimer(context,list.get(position).getStart_date(),holder.matchDate);
            holder.matchDate.setTextColor(context.getColor(R.color.red));
            AppUtils.setTime_text(list.get(position).getStart_date(),holder.matchTime);

            if(list.get(position).getPlaying11_status() == 1)
                holder.playing11.setVisibility(View.VISIBLE);
            else
                holder.playing11.setVisibility(View.GONE);
        } else {
            holder.matchDate.setTextColor(context.getColor(R.color.colorAccent));
            holder.matchDate.setText(list.get(position).getFinal_status());

            if(list.get(position).getFinal_status().equals("pending"))
                holder.matchDate.setText("Live");
            else if(list.get(position).getFinal_status().equals("isReviewed"))
                holder.matchDate.setText("Review");
            else
                holder.matchDate.setText("Completed");

            if(list.get(position).getFinal_status().equals("completed")){
                holder.matchDate.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getDrawable(R.drawable.green_light),null,null,null);
            } else
                holder.matchDate.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getDrawable(R.drawable.red_light),null,null,null);

            holder.matchTime.setVisibility(View.GONE);
        }
//            AppUtils.setDate_text(list.get(position).getStart_date(),holder.matchDate);

//        holder.playing11.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gv.setMatchData(
                        list.get(position).getMatchkey(),
                        list.get(position).getTeam1ShortName(),
                        list.get(position).getTeam2ShortName(),
                        list.get(position).getTeam1logo(),
                        list.get(position).getTeam2logo(),
                        list.get(position).getSeries_id(),
                        list.get(position).getStart_date()
                );
                gv.setTeam1Color("#FFFFFFFF");
                gv.setTeam2Color("#FF000000");
//                gv.setTeam1Color(list.get(position).getTeam1color());
//                gv.setTeam2Color(list.get(position).getTeam2color());
                gv.setSeriesName(list.get(position).getSeries_name());
                gv.setTeam1FullName(list.get(position).getTeam1fullname());
                gv.setTeam2FullName(list.get(position).getTeam2fullname());

                if (type.equals("upcoming")) {
                    gv.setMatchStatus("upcoming");
                    context.startActivity(new Intent(context, ChallengesActivity.class));
                } else {
                    if(list.get(position).getFinal_status().equals("pending"))
                        gv.setMatchStatus("Live");
                    else if(list.get(position).getFinal_status().equals("isReviewed"))
                        gv.setMatchStatus("Review");
                    else
                        gv.setMatchStatus("Completed");
                    context.startActivity(new Intent(context, LiveChallengesActivity.class));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class MatchesViewHolder extends RecyclerView.ViewHolder {

        TextView seriesName,megaPrize,team1Name,matchDate,matchTime,team2Name,team1FullName,team2FullName,playing11;
        ImageView team1Logo,team2Logo,team1LogoBg,team2LogoBg;

        LinearLayout joinDetails,megaPrizeLL;
        TextView countTeams,countContests;

        public MatchesViewHolder(@NonNull View v) {
            super(v);
            seriesName = v.findViewById(R.id.seriesName);
            megaPrize = v.findViewById(R.id.megaPrize);
            megaPrizeLL = v.findViewById(R.id.megaPrizeLL);
            team1Name = v.findViewById(R.id.team1Name);
            matchDate = v.findViewById(R.id.matchDate);
            matchTime = v.findViewById(R.id.matchTime);
            team2Name = v.findViewById(R.id.team2Name);
            playing11 = v.findViewById(R.id.playing11);
            team1FullName = v.findViewById(R.id.team1FullName);
            team2FullName = v.findViewById(R.id.team2FullName);

            team1Logo = v.findViewById(R.id.team1Logo);
            team2Logo = v.findViewById(R.id.team2Logo);
            team1LogoBg = v.findViewById(R.id.team1LogoBg);
            team2LogoBg = v.findViewById(R.id.team2LogoBg);

            joinDetails = v.findViewById(R.id.joinDetails);
            countTeams = v.findViewById(R.id.countTeams);
            countContests = v.findViewById(R.id.countContests);
        }
    }
}
