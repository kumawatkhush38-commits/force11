package com.sp.force11.Adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.DataItem1;
import com.sp.force11.databinding.RvOffersItemListBinding;

import java.util.List;

public class RvCouponsAdapter extends RecyclerView.Adapter<RvCouponsAdapter.MyViewHolder> {

    private final List<DataItem1> couponList;
    private int appliedPosition = -1; // Keeps track of the currently applied position

    public interface OnAppliedCouponChangeListener {
        void onCouponApplied(String appliedCouponId);
    }

    private OnAppliedCouponChangeListener listener;

    public RvCouponsAdapter(List<DataItem1> couponList) {
        this.couponList = couponList;
    }

    public void setOnAppliedCouponChangeListener(OnAppliedCouponChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RvOffersItemListBinding binding = RvOffersItemListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DataItem1 coupon = couponList.get(holder.getAdapterPosition());

        // Bind data to the views
        holder.binding.tvDeposit.setText(coupon.getTitle());
        holder.binding.tvDaysLeft.setText(coupon.getUserTime() + " Days Left");
        holder.binding.tvMaxBonus.setText(String.valueOf(coupon.getMaxAmount()));

        // Retrieve applied coupon ID from SharedPreferences
        SharedPreferences sharedPreferences = holder.itemView.getContext().getSharedPreferences("AppPreferences", Context.MODE_PRIVATE);
        String appliedCouponId = sharedPreferences.getString("appliedCouponId", null);

        // Determine if this coupon is currently applied
        if (coupon.getId().equals(appliedCouponId)) {
            appliedPosition = holder.getAdapterPosition();
            holder.binding.tvApply.setText("Applied");
            holder.binding.applyBtn.setEnabled(false);
        } else {
            holder.binding.tvApply.setText("Apply");
            holder.binding.applyBtn.setEnabled(true);
        }

        // Handle click event for the Apply button
        holder.binding.applyBtn.setOnClickListener(v -> {
            int clickedPosition = holder.getAdapterPosition();

            if (clickedPosition != RecyclerView.NO_POSITION) { // Ensure the position is valid
                // Save the applied coupon ID in SharedPreferences
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("appliedCouponId", coupon.getId());
                editor.apply();

                // Notify the previously applied item to reset
                int previousAppliedPosition = appliedPosition;
                appliedPosition = clickedPosition;

                if (previousAppliedPosition != -1) {
                    notifyItemChanged(previousAppliedPosition);
                }
                notifyItemChanged(appliedPosition);

                // Notify the listener about the applied coupon
                if (listener != null) {
                    listener.onCouponApplied(coupon.getId()); // Passing the coupon ID
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return couponList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        private final RvOffersItemListBinding binding;

        public MyViewHolder(@NonNull RvOffersItemListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
