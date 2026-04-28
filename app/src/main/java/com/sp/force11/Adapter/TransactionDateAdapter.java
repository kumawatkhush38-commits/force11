package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.TransactionGetSet;
import com.sp.force11.R;

import java.util.ArrayList;

public class TransactionDateAdapter extends RecyclerView.Adapter<TransactionDateAdapter.MyViewHolder> {

    Context context;
    ArrayList<TransactionGetSet> list;

    public TransactionDateAdapter(Context context, ArrayList<TransactionGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.transaction_layout_date, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
        holder.date.setText(list.get(i).getDate());

        holder.transactionRV.setLayoutManager(new LinearLayoutManager(context));
        holder.transactionRV.setAdapter(new TransactionAdapter(context, list.get(i).getData()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView date;
        RecyclerView transactionRV;

        public MyViewHolder(@NonNull View v) {
            super(v);
            date = v.findViewById(R.id.date);
            transactionRV = v.findViewById(R.id.transactionRV);
        }
    }

}
