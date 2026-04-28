package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.NotificationGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;

import java.util.ArrayList;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>{

    Context context;
    ArrayList<NotificationGetSet> list;

    public NotificationAdapter(Context context, ArrayList<NotificationGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new NotificationViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_layout,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.typeTV.setText(list.get(position).getTitle());
        AppUtils.setDate_Time_text(list.get(position).getCreatedAt(),holder.DataAndTimeTV);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {

        TextView typeTV,DataAndTimeTV;
        public NotificationViewHolder(@NonNull View v) {
            super(v);
            typeTV = v.findViewById(R.id.typeTV);
            DataAndTimeTV = v.findViewById(R.id.DataAndTimeTV);
        }
    }
}
