package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Fragment.BankDetailsFragment;
import com.sp.force11.Fragment.DetailsFragment;
import com.sp.force11.Fragment.IDProofFragment;
import com.sp.force11.R;

public class KYCActivity extends AppCompatActivity {

    TabLayout tab_layout;
    ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kyc);

        TextView title = findViewById(R.id.title);
        title.setText("Complete your KYC");

        findViewById(R.id.back).setOnClickListener(v -> onBackPressed());

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        tab_layout.setupWithViewPager(viewPager);
        viewPager.setAdapter(new KYCAdapter(getSupportFragmentManager()));

//        viewPager.setOffscreenPageLimit(3);
    }

    /**
    *
    * Section Pager Adapter to load 3 fragments
     * 1. User Details
     * 2. ID Proof [Aadhar Card / Pan Card / Voter Id]
     * 3. Bank Details
     *
    * */

    class KYCAdapter extends FragmentStatePagerAdapter {

        public KYCAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            if (position == 0) {
                return new IDProofFragment();
            }
            return new BankDetailsFragment();
        }

        @Override
        public int getCount() {
            return 2;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            if (position == 1) {
                return "PAN Card";
            }
            return "Bank Details";
        }
    }
}