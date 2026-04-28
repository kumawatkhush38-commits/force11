package com.sp.force11.Adapter.OverFantasy;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.Overs.Options;
import com.sp.force11.R;

import java.util.ArrayList;

public class answersAdapter extends RecyclerView.Adapter<answersAdapter.AnswersViewHolder>{

    Context context;
    ArrayList<Options> list;

    public answersAdapter(Context context, ArrayList<Options> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public AnswersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AnswersViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.answer_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull AnswersViewHolder holder, int position) {
        holder.answer.setText(list.get(position).getValue());

        if(list.get(position).isSelected()) {
            holder.answer.setTextColor(context.getColor(R.color.black));
            holder.answer.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.colorAccent)));
        } else {
            holder.answer.setTextColor(context.getColor(R.color.white));
            holder.answer.setBackgroundTintList(null);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for(Options zz:list)
                    zz.setSelected(false);

                list.get(position).setSelected(true);
                notifyDataSetChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class AnswersViewHolder extends RecyclerView.ViewHolder {

        TextView answer;
        public AnswersViewHolder(@NonNull View v) {
            super(v);
            answer = v.findViewById(R.id.answer);
        }
    }
}
