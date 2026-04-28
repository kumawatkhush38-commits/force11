package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.MegaWinnersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class winnersAdapter extends RecyclerView.Adapter<winnersAdapter.WinnersViewHolder>{

    Context context;
    ArrayList<MegaWinnersGetSet> list;

    public winnersAdapter(Context context,ArrayList<MegaWinnersGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public WinnersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new WinnersViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.winners_card_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull WinnersViewHolder holder, int position) {

        holder.seriesName.setText(list.get(position).getSeriesname());
        AppUtils.setDate_text(list.get(position).getStart_date(),holder.matchDate);
        holder.team1Name.setText(list.get(position).getShort_name_team1());
        holder.team2Name.setText(list.get(position).getShort_name_team2());
        holder.team1FullName.setText(list.get(position).getTeam1name());
        holder.team2FullName.setText(list.get(position).getTeam2name());
        holder.prizeAmount.setText("₹"+AppUtils.StringifyNumber(list.get(position).getPrizepool()));

        Picasso.get().load(list.get(position).getImage_team1()).into(holder.team1Logo);
        Picasso.get().load(list.get(position).getImage_team2()).into(holder.team2Logo);

        holder.usersRV.setLayoutManager(new LinearLayoutManager(context,LinearLayoutManager.HORIZONTAL,false));
        holder.usersRV.setAdapter(new WinnersUserAdapter(context,list.get(position).getUserinfo()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class WinnersViewHolder extends RecyclerView.ViewHolder {

        TextView seriesName,matchDate,team1Name,team2Name,team1FullName,team2FullName,prizeAmount;
        ImageView team1Logo,team2Logo;
        RecyclerView usersRV;

        public WinnersViewHolder(@NonNull View v) {
            super(v);
            seriesName = v.findViewById(R.id.seriesName);
            matchDate = v.findViewById(R.id.matchDate);
            team1Name = v.findViewById(R.id.team1Name);
            team2Name = v.findViewById(R.id.team2Name);
            team1FullName = v.findViewById(R.id.team1FullName);
            team2FullName = v.findViewById(R.id.team2FullName);
            prizeAmount = v.findViewById(R.id.prizeAmount);

            team1Logo = v.findViewById(R.id.team1Logo);
            team2Logo = v.findViewById(R.id.team2Logo);

            usersRV = v.findViewById(R.id.usersRV);
        }
    }
}
