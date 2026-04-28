package com.sp.force11.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.sp.force11.Pojo.Scoreboard.Batsman;
import com.sp.force11.R;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class BatsmanAdapter extends BaseAdapter{

    Context context;
    ArrayList<Batsman> list;

    public BatsmanAdapter(Context context, ArrayList<Batsman> list) {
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
        View itemView = inflater.inflate(R.layout.scoreboard_batsman,null);

        CircleImageView playerImage;
        TextView playerName,outString,runs,balls,fours,sixs,strikeRate;

        playerImage = itemView.findViewById(R.id.playerImage);
        playerName = itemView.findViewById(R.id.playerName);
        outString = itemView.findViewById(R.id.outString);
        runs = itemView.findViewById(R.id.runs);
        fours = itemView.findViewById(R.id.fours);
        balls = itemView.findViewById(R.id.balls);
        sixs = itemView.findViewById(R.id.sixs);
        strikeRate = itemView.findViewById(R.id.strikeRate);

        playerName.setText(list.get(position).getName());
        outString.setText(list.get(position).getHowOut());
        runs.setText(list.get(position).getRuns());
        balls.setText(list.get(position).getBalls());
        fours.setText(list.get(position).getFours());
        sixs.setText(list.get(position).getSixes());
        strikeRate.setText(list.get(position).getStrikeRate());

        if(list.get(position).getDismissal().equals("")){
            itemView.setForeground(new ColorDrawable(Color.parseColor("#8012408A")));
        } else
            itemView.setForeground(new ColorDrawable(Color.parseColor("#0012408A")));

        return itemView;
    }
}
