package com.sp.force11.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.sp.force11.Pojo.bannersGetSet;
import com.sp.force11.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class SlideBannerAdapter extends RecyclerView.Adapter<SlideBannerAdapter.BannerViewHolder> {

    private Context context;
    private ArrayList<bannersGetSet> list;

    public SlideBannerAdapter(Context context, ArrayList<bannersGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public BannerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View itemView = inflater.inflate(R.layout.banner_item, parent, false);
        return new BannerViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(BannerViewHolder holder, int position) {
        // Load image into ImageView using Picasso
        Picasso.get().load(list.get(position).getImage()).into(holder.imgFlag);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ViewHolder class to hold views for each banner
    public static class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFlag;

        public BannerViewHolder(View itemView) {
            super(itemView);
            imgFlag = itemView.findViewById(R.id.imageView);
        }
    }
}
