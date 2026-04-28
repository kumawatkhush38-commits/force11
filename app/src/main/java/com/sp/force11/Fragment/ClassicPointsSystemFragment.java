package com.sp.force11.Fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sp.force11.R;

public class ClassicPointsSystemFragment extends Fragment {

    Context context;
    TabLayout tabLayout;
    ViewPager viewPager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_classic_points_system,container,false);
        context = getActivity();

        tabLayout = v.findViewById(R.id.tab_layout);
        viewPager = v.findViewById(R.id.viewPager);
        tabLayout.setupWithViewPager(viewPager);
        viewPager.setAdapter(new SectionPagerAdapter(getChildFragmentManager()));

        return v;
    }

    public class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return new FantasyT10Fragment();
                case 1:
                    return new FantasyT20Fragment();
                case 2:
                    return new FantasyODIFragment();
                default:
                    return new FantasyTESTFragment();
            }
        }

        @Override
        public int getCount() {
            return 4;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            switch (position) {
                case 0:
                    return "T10";
                case 1:
                    return "T20";
                case 2:
                    return "ODI";
                default:
                    return "TEST";
            }
        }
    }

}
