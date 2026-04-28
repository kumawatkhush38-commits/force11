package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.priceCardGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;

import java.util.ArrayList;

public class PriceCardAdapter extends RecyclerView.Adapter<PriceCardAdapter.priceViewHolder>{

    Context context;
    ArrayList<priceCardGetSet> list;

    public PriceCardAdapter(Context context, ArrayList<priceCardGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public priceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new priceViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.price_card_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull priceViewHolder holder, int position) {

        if(list.get(position).getMax_position() == 1) {
            holder.rank.setText("");
            holder.rank.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getDrawable(R.drawable.rank_1),null,null,null);
        } else  if(list.get(position).getMax_position() == 2) {
            holder.rank.setText("");
            holder.rank.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getDrawable(R.drawable.rank_2),null,null,null);
        } else  if(list.get(position).getMax_position() == 3) {
            holder.rank.setText("");
            holder.rank.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getDrawable(R.drawable.rank_3),null,null,null);
        } else {
            holder.rank.setCompoundDrawablesRelativeWithIntrinsicBounds(null,null,null,null);
            if(list.get(position).getMin_position()+1 == list.get(position).getMax_position())
                holder.rank.setText("# "+list.get(position).getMax_position());
            else
                holder.rank.setText("# "+(list.get(position).getMin_position()+1)+" - "+list.get(position).getMax_position());
            holder.rank.setCompoundDrawables(null,null,null,null);
        }

        holder.amount.setText("₹ "+ AppUtils.StringifyNumber(list.get(position).getPrice()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class priceViewHolder extends RecyclerView.ViewHolder {

        TextView rank,amount;

        public priceViewHolder(@NonNull View itemView) {
            super(itemView);
            rank = itemView.findViewById(R.id.rank);
            amount = itemView.findViewById(R.id.amount);
        }
    }
}
