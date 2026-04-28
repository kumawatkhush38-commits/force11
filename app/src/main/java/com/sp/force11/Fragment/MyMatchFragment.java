package com.sp.force11.Fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Activity.FragmentManagerActivity;
import com.sp.force11.R;
import com.sp.force11.Utils.CommonFunctions;

public class MyMatchFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager viewPager;
    private ImageView wallet, notification;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_match, container, false);

        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.viewPager);
        wallet = view.findViewById(R.id.wallet);
        notification = view.findViewById(R.id.notification);

        TextView title = view.findViewById(R.id.title);
        title.setText("My Matches");

        wallet.setVisibility(View.VISIBLE);
        notification.setVisibility(View.VISIBLE);

        wallet.setOnClickListener(v -> CommonFunctions.ForWallet(requireActivity()));
        notification.setOnClickListener(v -> CommonFunctions.Notification(requireActivity()));

        view.findViewById(R.id.back).setOnClickListener(v->{
                Intent intent = new Intent(v.getContext(), FragmentManagerActivity.class);
                v.getContext().startActivity(intent);

        });



        // Set up ViewPager and TabLayout
        tabLayout.setupWithViewPager(viewPager);
        viewPager.setAdapter(new SectionPagerAdapter(getChildFragmentManager()));

        viewPager.setCurrentItem(0);
        viewPager.setOnTouchListener((v, event) -> true);

        return view;
    }

    /**
     * Section Pager Adapter to show fragments of joined matches
     * 1. Classic Fantasy: Normal Fantasy
     * 2. Quick Fantasy: Overs Fantasy
     */
    class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(@NonNull FragmentManager fm) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            MyMatchesFragment fragment = new MyMatchesFragment();
            Bundle args = new Bundle();
            args.putString("type", position == 0 ? "classic" : "quick");
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public int getCount() {
            return 1;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return position == 0 ? "Classic Cricket" : "Quick Cricket";
        }

        @Override
        public Parcelable saveState() {
            return null; // Prevent state-saving issues
        }

        @Override
        public void restoreState(Parcelable state, ClassLoader loader) {
            // Do nothing to avoid restoration issues
        }
    }
}
