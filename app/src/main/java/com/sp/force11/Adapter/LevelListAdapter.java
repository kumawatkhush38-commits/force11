package com.sp.force11.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;

public class LevelListAdapter extends BaseExpandableListAdapter {

    Context context;
    JSONArray list;
    int length;

    public LevelListAdapter(Context context, JSONArray list,int length) {
        this.context = context;
        this.list = list;
        this.length = length;
    }

    @Override
    public int getGroupCount() {
        return 15;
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
        View v = inflater.inflate(R.layout.level_parent,null);
        TextView levelcount,LevelAmount;
        levelcount = v.findViewById(R.id.levelcount);
        LevelAmount = v.findViewById(R.id.LevelAmount);
        int level = groupPosition+1;
        levelcount.setText("Level "+ level);
        ImageView icon = v.findViewById(R.id.icon);
        if(length > groupPosition){
            String amount;
            try {
                amount = list.getJSONObject(groupPosition).getString("totalAmount");
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            double number = Double.parseDouble(amount);

            DecimalFormat df = new DecimalFormat("#.##");

            String formattedNumber = df.format(number);
            LevelAmount.setText("₹ "+formattedNumber);
            if(isExpanded) {
                icon.setImageResource(R.drawable.ic_up);
                v.setBackgroundColor(Color.parseColor("#8012408A"));
            } else {
                icon.setImageResource(R.drawable.ic_down);
                v.setBackgroundColor(Color.parseColor("#0012408A"));
            }
        }

        return v;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View v = inflater.inflate(R.layout.level_child,null);

// Define RecyclerView
        RecyclerView levellistchild = v.findViewById(R.id.levellistchild);

        if(length > groupPosition) {
// Extract levelData from the first data object in your list
            JSONObject firstDataObject = null;
            JSONArray levelData = null;
            try {
                firstDataObject = list.getJSONObject(groupPosition);
                levelData = firstDataObject.getJSONArray("levelData");
            } catch (JSONException e) {
                e.printStackTrace();
            }

// Initialize RecyclerView and set adapter if levelData is not empty
            if (levelData != null && levelData.length() > 0) {
                levellistchild.setLayoutManager(new LinearLayoutManager(context)); // Use a layout manager appropriate for your use case
                levellistchild.setAdapter(new LevelChildAdapter(context, levelData));
            }

        }
        return v;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}
