package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.UserTeams;
import com.sp.force11.R;

import java.util.ArrayList;

public class joinedTeamContestAdapter extends RecyclerView.Adapter<joinedTeamContestAdapter.MyViewHolder>{

    Context context;
    ArrayList<UserTeams> list;

    public joinedTeamContestAdapter(Context context, ArrayList<UserTeams> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.user_team_contest_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.captainName.setText(list.get(position).getCaptain());
        holder.viceCaptainName.setText(list.get(position).getVicecaptain());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {

        TextView captainName,viceCaptainName;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            captainName = itemView.findViewById(R.id.captainName);
            viceCaptainName = itemView.findViewById(R.id.viceCaptainName);
        }
    }
}
