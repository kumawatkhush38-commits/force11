package com.sp.force11.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.sp.force11.R;

import org.json.JSONArray;
import org.json.JSONException;


public class PlayerStatsAdapter extends BaseAdapter {

    Context context;
    JSONArray matches;

    public PlayerStatsAdapter(Context context, JSONArray matches){
        this.context=context;
        this.matches= matches;
    }

    @Override
    public int getCount() {
        return matches.length();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        View v;
        TextView matchName,date,point,selectedBy;

        LayoutInflater inflater= (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        v= inflater.inflate(R.layout.player_stats_list,null);

        matchName=(TextView)v.findViewById(R.id.match_name);
        date=(TextView)v.findViewById(R.id.match_date);
        point=(TextView)v.findViewById(R.id.points);
        selectedBy=(TextView)v.findViewById(R.id.selectedBy);

        try {
            matchName.setText(matches.getJSONObject(i).getString("short_name"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        try {
            date.setText(matches.getJSONObject(i).getString("matchdate"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        try {
            point.setText(matches.getJSONObject(i).getString("total_points"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        try {
            selectedBy.setText(matches.getJSONObject(i).getString("selectper"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        if(i % 2 == 0){
//            v.setBackgroundColor(Color.parseColor("#F5F5F5"));
        } else {
            v.setBackgroundColor(Color.parseColor("#83B9AF"));
        }

        return v;
    }
}
