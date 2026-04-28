package com.sp.force11.Activity.OverFantasy;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Fragment.OverFantasy.LeaderboardUpcomingOversFragment;
import com.sp.force11.Fragment.PriceCardFragment;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.Overs.Questions;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

public class ChallengeOversDetailsActivity extends AppCompatActivity {

    ChallengesGetSet data;

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = ChallengeOversDetailsActivity.this.getClass().getSimpleName();

    TextView team1Name,team2Name,timeLeft;
    TabLayout tab_layout;
    ViewPager viewPager;

    TextView prizeAmount,bonus,entryFee,totalTeams,firstprize,percentageWinner,confirmed,entries;
    public static TextView teamsLeft;
    public static ProgressBar teamEnteredPB;
    ArrayList<Questions> questions;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_details);

        // Data Received from the previous activity
        data = getIntent().getParcelableExtra("datum");
        questions = getIntent().getParcelableArrayListExtra("questions");

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        //Back Button
        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        //Wallet Icon
        findViewById(R.id.wallet).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonFunctions.ForWallet(ChallengeOversDetailsActivity.this);
            }
        });

        //Variables from the UI File for Header
        team1Name = findViewById(R.id.team1Name);
        team2Name = findViewById(R.id.team2Name);
        timeLeft = findViewById(R.id.timeLeft);

        team1Name.setText(gv.getTeam1_name());
        team2Name.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer_overs(ChallengeOversDetailsActivity.this,gv.getMatch_time(),timeLeft);


        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        // Variables for the Contest Card
        prizeAmount = findViewById(R.id.prizeAmount);
        bonus = findViewById(R.id.bonus);
        entryFee = findViewById(R.id.entryFee);
        teamsLeft = findViewById(R.id.teamsLeft);
        totalTeams = findViewById(R.id.totalTeams);
        firstprize = findViewById(R.id.firstprize);
        percentageWinner = findViewById(R.id.percentageWinner);
        teamEnteredPB = findViewById(R.id.teamEnteredPB);
        confirmed = findViewById(R.id.confirmed);
        entries = findViewById(R.id.entries);
        
        LoadData();

    }

    /**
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

        if(data.getMulti_entry() == 0)
            entries.setText("Single Entry");
        else
            entries.setText(data.getTeam_limit()+" Entries");

        if(data.getMatchpricecards().size() > 0){
            firstprize.setText("₹"+ AppUtils.StringifyNumber(data.getMatchpricecards().get(0).getPrice()));
        } else
            firstprize.setText("₹"+AppUtils.StringifyNumber(data.getWin_amount()));

        if(data.getContest_type().equals("Amount")){
            teamEnteredPB.setMax(data.getMaximum_user());
            teamEnteredPB.setProgress(data.getJoinedusers());

            teamsLeft.setText((data.getMaximum_user() - data.getJoinedusers())+" Spots left");
            totalTeams.setText("Total "+data.getMaximum_user()+" Spots");
        } else {
            teamEnteredPB.setMax(data.getJoinedusers());
            teamEnteredPB.setProgress(data.getJoinedusers());

            teamsLeft.setText(data.getJoinedusers()+" Spots joined");
            totalTeams.setText("Unlimited Spots");
        }

        if(data.isIsselected()){
            entryFee.setText("Invite");
        } else {
            entryFee.setText("₹"+AppUtils.StringifyNumber(data.getEntryfee()));
        }

        if(data.getWin_amount().equals("0")){
            prizeAmount.setText("Net Practice");
        } else
            prizeAmount.setText("₹"+AppUtils.StringifyNumber(data.getWin_amount()));

        entryFee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(data.isIsselected()){
                    String shareBody = Constant.contestShareMessage
                            .replace("%TeamName%",session.getTeamName())
                            .replace("%Team1%",gv.getTeam1_name())
                            .replace("%Team2%",gv.getTeam2_name())
                            .replace("%AppName%",getString(R.string.app_name))
                            .replace("%inviteCode%",data.getRefercode());

                    Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                    sharingIntent.setType("text/plain");

                    sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                    startActivity(Intent.createChooser(sharingIntent, "Share via"));
                } else {
                    if(cd.isConnectingToInternet()){
                        gv.setChallenge_id(data.getMatchOverContestid());
                        CommonFunctions.CheckBalance_overFantasy(ChallengeOversDetailsActivity.this,data.getMatchOverContestid(),questions,TAG);
                    }
                    else
                        AppUtils.showError_withAction(ChallengeOversDetailsActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NonNull Flashbar flashbar) {
                                gv.setChallenge_id(data.getMatchOverContestid());
                                CommonFunctions.CheckBalance_overFantasy(ChallengeOversDetailsActivity.this,data.getMatchOverContestid(),questions,TAG);
                            }
                        });

                }
            }
        });

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));
        tab_layout.setupWithViewPager(viewPager);

    }


    /**
    *
    * Adapter for the ViewPager
    * 1. Price Card
    * 2. Leaderboard
    *
    * */
    class SectionPagerAdapter extends FragmentStatePagerAdapter{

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
                    LeaderboardUpcomingOversFragment leaderboardUpcomingFragment = new LeaderboardUpcomingOversFragment();
                    Bundle args_l = new Bundle();
                    args_l.putString("challenge_id",data.getMatchOverContestid());
                    args_l.putInt("maximum_users",data.getMaximum_user());
                    leaderboardUpcomingFragment.setArguments(args_l);
                    return leaderboardUpcomingFragment;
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