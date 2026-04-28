package com.sp.force11.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Activity.ChallengesActivity;
import com.sp.force11.Activity.OverFantasy.OversActivity;
import com.sp.force11.Pojo.MyUpcomingMatches;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.GlobalVariables;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class MatchesAdapter extends RecyclerView.Adapter<MatchesAdapter.MatchesViewHolder> {

    Context context;
    ArrayList<MyUpcomingMatches> list;
    String type;

    GlobalVariables gv;

    public MatchesAdapter(Context context, ArrayList<MyUpcomingMatches> list, String type) {
        this.context = context;
        this.list = list;
        this.type = type;

        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public MatchesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MatchesViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.match_list_single, parent, false));
    }

    @SuppressLint({"SuspiciousIndentation", "SetTextI18n"})
    @Override
    public void onBindViewHolder(@NonNull MatchesViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.seriesName.setText(list.get(position).getSeriesname());
        holder.team1Name.setText(list.get(position).getTeam1name());
        holder.team2Name.setText(list.get(position).getTeam2name());
        holder.team1FullName.setText(list.get(position).getTeamfullname1());
        holder.team2FullName.setText(list.get(position).getTeamfullname2());

        Picasso.get().load(list.get(position).getTeam1logo()).into(holder.team1Logo);
        Picasso.get().load(list.get(position).getTeam2logo()).into(holder.team2Logo);
        Picasso.get().load(list.get(position).getTeam1logo()).into(holder.team1LogoBg);
        Picasso.get().load(list.get(position).getTeam2logo()).into(holder.team2LogoBg);

        if (list.get(position).getMega().equals("0")) {
            holder.megaPrizeLL.setVisibility(View.GONE);
        } else {
            holder.megaPrize.setText("Mega Prize ₹ " + AppUtils.StringifyNumber(list.get(position).getMega()));
            holder.megaPrizeLL.setVisibility(View.VISIBLE);
        }

        if (list.get(position).getPlaying11_status() == 1) {
            holder.playing11.setVisibility(View.VISIBLE);
            holder.playing11.setTextColor(ContextCompat.getColor(context, R.color.line_up_color)); // Set the color to green
        }
        else {
            holder.playing11.setVisibility(View.GONE);
        }


        AppUtils.setDate_text(list.get(position).getTime_start(), holder.matchDate);
        AppUtils.setTime_text(list.get(position).getTime_start(), holder.matchTime);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gv.setMatchData(
                        list.get(position).getId(),
                        list.get(position).getTeam1name(),
                        list.get(position).getTeam2name(),
                        list.get(position).getTeam1logo(),
                        list.get(position).getTeam2logo(),
                        list.get(position).getSeries(),
                        list.get(position).getTime_start()
                );
                gv.setMatchStatus("upcoming");
                gv.setTeam1Color("#FFFFFFFF");
                gv.setTeam2Color("#FF000000");
//                gv.setTeam1Color(list.get(position).getTeam1color());
//                gv.setTeam2Color(list.get(position).getTeam2color());
                if (type.equals("classic")) {
                    context.startActivity(new Intent(context, ChallengesActivity.class));
                } else {
                    context.startActivity(
                            new Intent(context, OversActivity.class)
                                    .putExtra("from", "upcoming")
                    );
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class MatchesViewHolder extends RecyclerView.ViewHolder {

        TextView playing11, seriesName, megaPrize, team1Name, matchDate, matchTime, team2Name, team1FullName, team2FullName;
        ImageView team1Logo, team2Logo, team1LogoBg, team2LogoBg;
        LinearLayout megaPrizeLL;

        public MatchesViewHolder(@NonNull View v) {
            super(v);
            seriesName = v.findViewById(R.id.seriesName);
            megaPrize = v.findViewById(R.id.megaPrize);
            team1Name = v.findViewById(R.id.team1Name);
            matchDate = v.findViewById(R.id.matchDate);
            matchTime = v.findViewById(R.id.matchTime);
            team2Name = v.findViewById(R.id.team2Name);
            team1FullName = v.findViewById(R.id.team1FullName);
            team2FullName = v.findViewById(R.id.team2FullName);
            team1LogoBg = v.findViewById(R.id.team1LogoBg);
            team2LogoBg = v.findViewById(R.id.team2LogoBg);

            megaPrizeLL = v.findViewById(R.id.megaPrizeLL);

            team1Logo = v.findViewById(R.id.team1Logo);
            team2Logo = v.findViewById(R.id.team2Logo);
            playing11 = v.findViewById(R.id.playing11);
        }
    }
}
