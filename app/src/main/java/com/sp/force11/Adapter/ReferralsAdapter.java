package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sp.force11.Pojo.ReferralsGetSet;
import com.sp.force11.R;
import com.squareup.picasso.Picasso;
import java.util.ArrayList;
import de.hdodenhof.circleimageview.CircleImageView;

public class ReferralsAdapter extends RecyclerView.Adapter<ReferralsAdapter.MyViewHolder> {

    Context context;
    ArrayList<ReferralsGetSet.Data> list;

    public ReferralsAdapter(Context context, ArrayList<ReferralsGetSet.Data> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ReferralsAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).
                inflate(R.layout.refer_earn_layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ReferralsAdapter.MyViewHolder holder, int i) {
        Picasso.get().load(list.get(i).getImage()).into(holder.UserImageView);
        holder.UsernameTV.setText(list.get(i).getTeam());
        holder.AmountTV.setText("₹ " + list.get(i).getAmount());
        holder.MessageTV.setText(list.get(i).getMessage());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        CircleImageView UserImageView;
        TextView UsernameTV , AmountTV , MessageTV;

        public MyViewHolder(@NonNull View v) {
            super(v);
            UserImageView = v.findViewById(R.id.UserImageView);
            AmountTV = v.findViewById(R.id.AmountTV);
            MessageTV = v.findViewById(R.id.MessageTV);
            UsernameTV = v.findViewById(R.id.UsernameTV);
        }
    }
}
