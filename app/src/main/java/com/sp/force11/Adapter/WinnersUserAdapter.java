package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.MegaWinnersGetSet;
import com.sp.force11.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class WinnersUserAdapter extends RecyclerView.Adapter<WinnersUserAdapter.WinnersUserViewHolder>{

    Context context;
    ArrayList<MegaWinnersGetSet.UserInfo> list;

    public WinnersUserAdapter(Context context, ArrayList<MegaWinnersGetSet.UserInfo> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public WinnersUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new WinnersUserViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.winner_user_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull WinnersUserViewHolder holder, int position) {
        Picasso.get().load(list.get(position).getUser().getImage()).into(holder.userImage);
        holder.userName.setText(list.get(position).getUser().getTeam());
        holder.rank.setText("Rank #"+list.get(position).getRank());
        holder.wonAmount.setText("₹"+list.get(position).getAmount());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class WinnersUserViewHolder extends RecyclerView.ViewHolder {

        CircleImageView userImage;
        TextView rank,userName,wonAmount;
        public WinnersUserViewHolder(@NonNull View v) {
            super(v);

            userImage = v.findViewById(R.id.userImage);
            rank = v.findViewById(R.id.rank);
            userName = v.findViewById(R.id.userName);
            wonAmount = v.findViewById(R.id.wonAmount);
        }
    }
}
