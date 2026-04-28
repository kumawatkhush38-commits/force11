package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.TransactionGetSet;
import com.sp.force11.R;

import java.util.ArrayList;


public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.MyViewHolder> {

    Context context;
    ArrayList<TransactionGetSet> list;

    public TransactionAdapter(Context context, ArrayList<TransactionGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.transaction_layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionAdapter.MyViewHolder holder, int i) {
        holder.TypeTV.setText(list.get(i).getType());
        holder.DataAndTimeTV.setText(list.get(i).getDateTime());
        holder.RsTV.setText("₹ " + list.get(i).getAmount());
        if(list.get(i).getPaymentStatus() == 0){
            holder.statusTr.setText("Pending");
            holder.statusTr.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView TypeTV ,DataAndTimeTV , RsTV,statusTr;

        public MyViewHolder(@NonNull View v) {
            super(v);
            TypeTV = v.findViewById(R.id.typeTV);
            DataAndTimeTV = v.findViewById(R.id.DataAndTimeTV);
            RsTV = v.findViewById(R.id.RsTV);
            statusTr = v.findViewById(R.id.statusTr);
        }
    }
}
