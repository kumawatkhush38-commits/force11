package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.sp.force11.Pojo.Scoreboard.Bowler;
import com.sp.force11.R;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class BowlerAdapter extends BaseAdapter{

    Context context;
    ArrayList<Bowler> list;

    public BowlerAdapter(Context context, ArrayList<Bowler> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View itemView = inflater.inflate(R.layout.scoreboard_bowler,null);

        CircleImageView playerImage;
        TextView playerName,overs,runs,maiden,wickets,economyRate;

        playerImage = itemView.findViewById(R.id.playerImage);
        playerName = itemView.findViewById(R.id.playerName);
        overs = itemView.findViewById(R.id.overs);
        runs = itemView.findViewById(R.id.runs);
        maiden = itemView.findViewById(R.id.maiden);
        wickets = itemView.findViewById(R.id.wickets);
        economyRate = itemView.findViewById(R.id.economyRate);

        playerName.setText(list.get(position).getName());
        overs.setText(list.get(position).getOvers());
        runs.setText(list.get(position).getRuns());
        maiden.setText(list.get(position).getMaidens());
        wickets.setText(list.get(position).getWickets());
        economyRate.setText(list.get(position).getEconomyRate());

        return itemView;
    }
}
