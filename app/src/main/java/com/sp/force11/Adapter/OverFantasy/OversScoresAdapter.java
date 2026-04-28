package com.sp.force11.Adapter.OverFantasy;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.Overs.Score;
import com.sp.force11.R;

import java.util.ArrayList;

public class OversScoresAdapter extends RecyclerView.Adapter<OversScoresAdapter.OversViewHolder> {

    Context context;
    ArrayList<Score> list;

    public OversScoresAdapter(Context context, ArrayList<Score> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public OversViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OversViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.single_ball,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull OversViewHolder holder, int position) {
        holder.score.setText(list.get(position).getScore());
        if(list.get(position).getScore().equalsIgnoreCase("w")){  // If wicket ball
            holder.score.setBackground(context.getDrawable(R.drawable.captain_selected));
            holder.score.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.red)));
        } else if(list.get(position).getScore().equalsIgnoreCase("")){  // if ball not bowled
            holder.score.setBackground(context.getDrawable(R.drawable.captain_deselected));
            holder.score.setBackgroundTintList(null);
        } else {                                                                    // any other score
            holder.score.setBackground(context.getDrawable(R.drawable.captain_selected));
            holder.score.setBackgroundTintList(null);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class OversViewHolder extends RecyclerView.ViewHolder {

        TextView score;

        public OversViewHolder(@NonNull View itemView) {
            super(itemView);
            score = itemView.findViewById(R.id.score);
        }
    }
}
