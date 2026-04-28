package com.sp.force11.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.DataItem;
import com.sp.force11.Pojo.DataItem1;
import com.sp.force11.R;
import com.squareup.picasso.Picasso;

import java.util.List;

public class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.StatsViewHolder> {

    private List<DataItem> dataItems;

    public StatsAdapter(List<DataItem> dataItems) {
        this.dataItems = dataItems;
    }

    @NonNull
    @Override
    public StatsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.stats_list_items, parent, false);
        return new StatsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatsViewHolder holder, int position) {
        DataItem item = dataItems.get(position);
        holder.tvPlayerName.setText(item.getName());
        holder.tvTeamName.setText(item.getTeam() +"  " + item.getRole());
        holder.tvSelectedBy.setText((item.getTotalSelected() + "%"));
        holder.tvTeamPoints.setText(String.valueOf(item.getPoints()));

        // Load image using Picasso or any image loading library
        Picasso.get().load(item.getImage()).into(holder.ivPlayerImage);
    }

    @Override
    public int getItemCount() {
        return dataItems.size();
    }

    static class StatsViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlayerImage;
        TextView tvPlayerName;
        TextView tvTeamName;
        TextView tvSelectedBy;
        TextView tvTeamPoints;

        StatsViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPlayerImage = itemView.findViewById(R.id.iv_player_image);
            tvPlayerName = itemView.findViewById(R.id.tv_player_name);
            tvTeamName = itemView.findViewById(R.id.tv_team_name);
            tvSelectedBy = itemView.findViewById(R.id.tv_selected_by);
            tvTeamPoints = itemView.findViewById(R.id.tv_team_points);
        }
    }
}
