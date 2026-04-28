package com.sp.force11.Fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Fragment.OverFantasy.JoinedMatchOverFragment;
import com.sp.force11.R;

public class MyMatchesFragment extends Fragment {

    Context context;
    String type;
    TabLayout tab_layout;
    ViewPager viewPager;

    public MyMatchesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
           type = getArguments().getString("type");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_my_matches, container, false);
        context = getActivity();

        tab_layout = v.findViewById(R.id.tab_layout);
        viewPager = v.findViewById(R.id.viewPager);

        // Set up the ViewPager and TabLayout
        setupViewPager(viewPager);
        tab_layout.setupWithViewPager(viewPager);

        return v;
    }

    private void setupViewPager(ViewPager viewPager) {
        if (type != null && type.equals("classic")) {
            viewPager.setAdapter(new SectionPagerAdapter_classic(getChildFragmentManager()));
        } else {
            viewPager.setAdapter(new SectionPagerAdapter_quick(getChildFragmentManager()));
        }
    }


    static class SectionPagerAdapter_classic extends FragmentPagerAdapter {
        public SectionPagerAdapter_classic(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            JoinedMatchFragment fragment = new JoinedMatchFragment();
            Bundle args = new Bundle();
            switch (position) {
                case 0:
                    args.putString("type", "upcoming");
                    break;
                case 1:
                    args.putString("type", "live");
                    break;
                default:
                    args.putString("type", "completed");
                    break;
            }
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public int getCount() {
            return 3;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position) {
                case 0:
                    return "Upcoming";
                case 1:
                    return "Live Match";
                default:
                    return "Completed";
            }
        }
    }

    class SectionPagerAdapter_quick extends FragmentStatePagerAdapter {

        public SectionPagerAdapter_quick(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            JoinedMatchOverFragment fragment = new JoinedMatchOverFragment();
            Bundle args = new Bundle();
            switch (position){
                case 0 :
                    args.putString("type","upcoming");
                    break;
                case 1 :
                    args.putString("type","live");
                    break;
                default:
                    args.putString("type","completed");
                    break;
            }
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public int getCount() {
            return 3;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position){
                case 0 : return "Upcoming";
                case 1 : return "Live Match";
                default:  return "Completed";
            }
        }
    }

}