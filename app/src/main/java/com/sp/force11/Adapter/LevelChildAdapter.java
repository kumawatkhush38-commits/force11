package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.R;
import com.sp.force11.Utils.GlobalVariables;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.DecimalFormat;

public class LevelChildAdapter extends RecyclerView.Adapter<LevelChildAdapter.MatchesViewHolder>{

    Context context;
    JSONArray list;
    String type;

    GlobalVariables gv;

    public LevelChildAdapter(Context context, JSONArray list) {
        this.context = context;
        this.list = list;

        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public MatchesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MatchesViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.level_child_list,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MatchesViewHolder holder, int position) {


        String name;
        try {
            name = list.getJSONObject(position).getString("team");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        String amount;
        try {
            amount = list.getJSONObject(position).getString("income");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        holder.childLevelName.setText(name);
        double number = Double.parseDouble(amount);

        DecimalFormat df = new DecimalFormat("#.##");

        String formattedNumber = df.format(number);
        holder.childLevelAmount.setText("₹ "+formattedNumber);
    }

    @Override
    public int getItemCount() {
        return list.length();
    }

    class MatchesViewHolder extends RecyclerView.ViewHolder {

        TextView childLevelName,childLevelAmount;
        public MatchesViewHolder(@NonNull View v) {
            super(v);
            childLevelAmount = v.findViewById(R.id.childLevelAmount);
            childLevelName = v.findViewById(R.id.childLevelName);
        }
    }
}
