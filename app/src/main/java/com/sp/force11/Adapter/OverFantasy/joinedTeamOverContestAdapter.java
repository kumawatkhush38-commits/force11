package com.sp.force11.Adapter.OverFantasy;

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

public class joinedTeamOverContestAdapter extends RecyclerView.Adapter<joinedTeamOverContestAdapter.MyViewHolder>{

    Context context;
    ArrayList<UserTeams> list;

    public joinedTeamOverContestAdapter(Context context, ArrayList<UserTeams> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.user_over_team_contest_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.star1name.setText(list.get(position).getOnestar());
        holder.star2name.setText(list.get(position).getTwostar());
        holder.star3name.setText(list.get(position).getThreestar());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {

        TextView star1name,star2name,star3name;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            star1name = itemView.findViewById(R.id.star1name);
            star2name = itemView.findViewById(R.id.star2name);
            star3name = itemView.findViewById(R.id.star3name);
        }
    }
}
