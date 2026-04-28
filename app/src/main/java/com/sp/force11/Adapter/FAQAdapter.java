package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.FAQGetSet;
import com.sp.force11.R;

import java.util.ArrayList;

public class FAQAdapter extends RecyclerView.Adapter<FAQAdapter.FaqViewHolder>{

    Context context;
    ArrayList<FAQGetSet> list;

    public FAQAdapter(Context context, ArrayList<FAQGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public FaqViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FaqViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.faq_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull FaqViewHolder holder, int position) {
        holder.title.setText(list.get(position).getQuestion());
        holder.message.setText(list.get(position).getAnswer());

        if(list.get(position).isExpanded()) {
            holder.message.setVisibility(View.VISIBLE);
            holder.icon.setImageDrawable(context.getDrawable(R.drawable.ic_up));
        } else {
            holder.message.setVisibility(View.GONE);
            holder.icon.setImageDrawable(context.getDrawable(R.drawable.ic_down));
        }

        holder.title.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(list.get(position).isExpanded())
                    list.get(position).setExpanded(false);
                else {
                    for(int i=0; i<list.size(); i++){
                        if(i == position)
                            list.get(i).setExpanded(true);
                        else
                            list.get(i).setExpanded(false);
                    }
                }
                notifyDataSetChanged();
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class FaqViewHolder extends RecyclerView.ViewHolder {

        TextView title,message;
        ImageView icon;

        public FaqViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.title);
            message = itemView.findViewById(R.id.message);
            icon = itemView.findViewById(R.id.icon);
        }
    }
}
