package com.sp.force11.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.sp.force11.Pojo.Scoreboard.Datum;
import com.sp.force11.Pojo.Scoreboard.ExtraRuns;
import com.sp.force11.R;
import com.sp.force11.Utils.ExpandableHeightListView;

import java.util.ArrayList;

public class ScroeboardAdapter extends BaseExpandableListAdapter {

    Context context;
    ArrayList<Datum> list;

    public ScroeboardAdapter(Context context, ArrayList<Datum> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getGroupCount() {
        return list.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return 1;
    }

    @Override
    public Object getGroup(int groupPosition) {
        return null;
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return null;
    }

    @Override
    public long getGroupId(int groupPosition) {
        return 0;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return 0;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View v = inflater.inflate(R.layout.scoreboard_parent,null);

        TextView team_name_score = v.findViewById(R.id.team_name_score);
        ImageView icon = v.findViewById(R.id.icon);

        team_name_score.setText(list.get(groupPosition).getShort_name()+" - "+list.get(groupPosition).getScores());
        if(isExpanded) {
            icon.setImageResource(R.drawable.ic_up);
            team_name_score.setTextColor(context.getColor(R.color.colorAccent));
            v.setBackgroundColor(Color.parseColor("#8012408A"));
        } else {
            icon.setImageResource(R.drawable.ic_down);
            team_name_score.setTextColor(context.getColor(R.color.blue_text_color));
            v.setBackgroundColor(Color.parseColor("#0012408A"));
        }

        return v;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View v = inflater.inflate(R.layout.scoreboard_child,null);

        TextView totalExtras,extras,notBatted,wicket_over,totalRuns;
        ExpandableHeightListView batsman,bowler;

        totalExtras = v.findViewById(R.id.totalExtras);
        extras = v.findViewById(R.id.extras);
        notBatted = v.findViewById(R.id.notBatted);
        wicket_over = v.findViewById(R.id.wicket_over);
        totalRuns = v.findViewById(R.id.totalRuns);

        ExtraRuns extraRuns = list.get(groupPosition).getExtraRuns();

        totalExtras.setText(String.valueOf(extraRuns.getTotal()));
        extras.setText("("+
                "Wd "+extraRuns.getWides()+
                ", NB "+extraRuns.getNoballs()+
                ", B "+extraRuns.getByes()+
                ", LB "+extraRuns.getLegbyes()+
                ", Pen "+extraRuns.getPenalty()+
                ")");

        notBatted.setText(list.get(groupPosition).getDidNotBat());
        if(list.get(groupPosition).getDidNotBat().equals(""))
            notBatted.setText("-");

        wicket_over.setText("("+list.get(groupPosition).getEquations().getWickets()+" Wickets, "
                +list.get(groupPosition).getEquations().getOvers()+" Overs)");
        totalRuns.setText(String.valueOf(list.get(groupPosition).getEquations().getRuns()));

        bowler = v.findViewById(R.id.bowler);
        bowler.setExpanded(true);
//        bowler.setLayoutManager(new LinearLayoutManager(context,LinearLayoutManager.VERTICAL,true));
        bowler.setAdapter(new BowlerAdapter(context,list.get(groupPosition).getBowlers()));

        batsman = v.findViewById(R.id.batsman);
        batsman.setExpanded(true);
//        batsman.setLayoutManager(new LinearLayoutManager(context));
        batsman.setAdapter(new BatsmanAdapter(context,list.get(groupPosition).getBatsmen()));

        return v;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}
