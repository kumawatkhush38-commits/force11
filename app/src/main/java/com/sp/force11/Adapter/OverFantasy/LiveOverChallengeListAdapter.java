package com.sp.force11.Adapter.OverFantasy;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Activity.OverFantasy.LiveChallengeOverDetailsActivity;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;


public class LiveOverChallengeListAdapter extends RecyclerView.Adapter<LiveOverChallengeListAdapter.challengesViewHolder>{

    Context context;
    ArrayList<ChallengesGetSet> list;
    GlobalVariables gv;
    UserSessionManager session;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    ConnectionDetector cd;

    public LiveOverChallengeListAdapter(Context context, ArrayList<ChallengesGetSet> list) {
        this.context = context;
        this.list = list;

        gv = (GlobalVariables) context.getApplicationContext();
        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
    }

    @NonNull
    @Override
    public challengesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new challengesViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.live_challenge_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull challengesViewHolder holder, int position) {
        if(list.get(position).getIs_bonus() == 1){// Check if bonus is allowed
            holder.bonus.setText(list.get(position).getBonus_percentage()+"% Bonus");
            holder.bonus.setVisibility(View.VISIBLE);
        } else
            holder.bonus.setVisibility(View.GONE);

//        if(list.get(position).getConfirmed_challenge() == 1)
//            holder.confirmed.setVisibility(View.VISIBLE);
//        else
//            holder.confirmed.setVisibility(View.GONE);

        if(list.get(position).getMulti_entry() == 0)  // check if multi entry allowed
            holder.entries.setText("Single Entry");
        else
            holder.entries.setText(list.get(position).getTeam_limit()+" Entries");

        if(list.get(position).getMatchpricecards().size() > 0){  // If price card exists than, price cards 1st prize/ price
            holder.firstprize.setText("₹"+AppUtils.StringifyNumber(list.get(position).getMatchpricecards().get(0).getPrice()));
        } else
            holder.firstprize.setText("₹"+AppUtils.StringifyNumber(list.get(position).getWin_amount()));

        holder.entryFee.setText("₹"+AppUtils.StringifyNumber(list.get(position).getEntryfee()));

        if(list.get(position).getWin_amount().equals("0")){  // if win amount is 0 than practice contest
            holder.prizeAmount.setText("Net Practice");
        } else
            holder.prizeAmount.setText("₹"+AppUtils.StringifyNumber(list.get(position).getWin_amount()));

        holder.teamName.setText(session.getTeamName()+" - T"+list.get(position).getUserteamnumber());
        holder.points.setText(list.get(position).getUserpoints()+" Points");
        holder.rank.setText("#"+list.get(position).getUserrank());

        if(list.get(position).getTotalwinning() != 0) {  // Check if any winning..
            holder.winAmount.setVisibility(View.VISIBLE);
            holder.winAmount.setText("Won ₹"+list.get(position).getTotalwinning());
        } else if(list.get(position).getUserrank() <= list.get(position).getTotalwinners()  ) {  // If not winning, than if in winning zone
            holder.winAmount.setVisibility(View.VISIBLE);
            holder.winAmount.setText("In Winning Zone");
        } else {
            holder.winAmount.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gv.setChallenge_id(list.get(position).getMatchchallengeid());
                context.startActivity(
                        new Intent(context, LiveChallengeOverDetailsActivity.class)
                                .putExtra("datum",list.get(position))
                );
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class challengesViewHolder extends RecyclerView.ViewHolder {

        TextView prizeAmount,bonus,entryFee,firstprize,percentageWinner,confirmed,entries,teamName,winAmount,points,rank;

        public challengesViewHolder(@NonNull View v) {
            super(v);
            prizeAmount = v.findViewById(R.id.prizeAmount);
            bonus = v.findViewById(R.id.bonus);
            entryFee = v.findViewById(R.id.entryFee);
            firstprize = v.findViewById(R.id.firstprize);
            percentageWinner = v.findViewById(R.id.percentageWinner);
            confirmed = v.findViewById(R.id.confirmed);
            entries = v.findViewById(R.id.entries);
            teamName = v.findViewById(R.id.teamName);
            winAmount = v.findViewById(R.id.winAmount);
            points = v.findViewById(R.id.points);
            rank = v.findViewById(R.id.rank);
        }
    }
}
