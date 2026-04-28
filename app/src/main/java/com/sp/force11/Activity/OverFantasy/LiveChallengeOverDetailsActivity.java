package com.sp.force11.Activity.OverFantasy;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Fragment.OverFantasy.LeaderboardLiveOverFragment;
import com.sp.force11.Fragment.PriceCardFragment;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

public class LiveChallengeOverDetailsActivity extends AppCompatActivity {

    UserSessionManager session;
    ConnectionDetector cd;
    GlobalVariables gv;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    String TAG = LiveChallengeOverDetailsActivity.class.getSimpleName();

    ChallengesGetSet data;
    TextView prizeAmount,bonus,entryFee,firstprize,percentageWinner,confirmed,entries,teamName,winAmount,points,rank;

    TabLayout tab_layout;
    ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_challenge_details);

        //Back Button
        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Back");

        data = getIntent().getParcelableExtra("datum");  // Data of challenge from previous activity

        // Basic Variables
        cd = new ConnectionDetector(getApplicationContext());  // to Check Internet Connection
        gv = (GlobalVariables) getApplicationContext();   // for the global variables
        requestQueue = Volley.newRequestQueue(getApplicationContext());   // Request Queue for volley
        session = new UserSessionManager(getApplicationContext());  // Session for shared Prefrence
        progressDialog = new AppUtils().getProgressDialog(this);   // Progress Dialog

        // Variables from the XML
        prizeAmount = findViewById(R.id.prizeAmount);
        bonus = findViewById(R.id.bonus);
        entryFee = findViewById(R.id.entryFee);
        firstprize = findViewById(R.id.firstprize);
        percentageWinner = findViewById(R.id.percentageWinner);
        confirmed = findViewById(R.id.confirmed);
        entries = findViewById(R.id.entries);
        teamName = findViewById(R.id.teamName);
        winAmount = findViewById(R.id.winAmount);
        points = findViewById(R.id.points);
        rank = findViewById(R.id.rank);

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        LoadData();
    }

    /*
     *
     * Set Data in the contest card
     *
     * */
    void LoadData(){
        if(data.getIs_bonus() == 1){
            bonus.setText(data.getBonus_percentage()+"% Bonus");
            bonus.setVisibility(View.VISIBLE);
        } else
            bonus.setVisibility(View.GONE);

//        if(data.getConfirmed_challenge() == 1)
//            confirmed.setVisibility(View.VISIBLE);
//        else
//            confirmed.setVisibility(View.GONE);

        if(data.getMulti_entry() == 0)
            entries.setText("Single Entry");
        else
            entries.setText(data.getTeam_limit()+" Entries");

        if(data.getMatchpricecards().size() > 0){
            firstprize.setText("₹"+ AppUtils.StringifyNumber(data.getMatchpricecards().get(0).getPrice()));
        } else
            firstprize.setText("₹"+AppUtils.StringifyNumber(data.getWin_amount()));

        entryFee.setText("₹"+AppUtils.StringifyNumber(data.getEntryfee()));

        if(data.getWin_amount().equals("0")){
            prizeAmount.setText("Net Practice");
        } else
            prizeAmount.setText("₹"+AppUtils.StringifyNumber(data.getWin_amount()));

        teamName.setText(session.getTeamName()+" - T"+data.getUserteamnumber());
        points.setText(data.getUserpoints()+" Points");
        rank.setText("#"+data.getUserrank());
        if(data.getTotalwinning() == 0)
            winAmount.setVisibility(View.GONE);
        else {
            winAmount.setVisibility(View.VISIBLE);
            winAmount.setText("Won ₹"+data.getTotalwinning());
        }

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));
        tab_layout.setupWithViewPager(viewPager);

    }

    /*
     *
     * Adapter for the ViewPager
     * 1. Price Card
     * 2. Leaderboard
     *
     * */
    class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            switch (position){
                case 0:
                    PriceCardFragment priceCardFragment = new PriceCardFragment();
                    Bundle args = new Bundle();
                    args.putParcelableArrayList("price_list",data.getMatchpricecards());
                    priceCardFragment.setArguments(args);
                    return priceCardFragment;
                default:
                    LeaderboardLiveOverFragment leaderboardLiveFragment = new LeaderboardLiveOverFragment();
                    Bundle args_l = new Bundle();
                    args_l.putString("challenge_id",data.getMatchOverContestid());
                    leaderboardLiveFragment.setArguments(args_l);
                    return leaderboardLiveFragment;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position) {
                case 0 : return "Winnings";
                default: return "Leaderboard";
            }
        }
    }

}