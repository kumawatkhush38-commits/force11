package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Fragment.LeaderboardUpcomingFragment;
import com.sp.force11.Fragment.PriceCardFragment;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class ChallengeDetailsActivity extends AppCompatActivity {

    ChallengesGetSet data;

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = ChallengeDetailsActivity.this.getClass().getSimpleName();

    TextView team1Name,team2Name,timeLeft;
    TabLayout tab_layout;
    ViewPager viewPager;

    TextView prizeAmount,bonus,entryFee,totalTeams,firstprize,percentageWinner,confirmed,entries;
    public static TextView teamsLeft;
    public static ProgressBar teamEnteredPB;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_details);

        data = getIntent().getParcelableExtra("datum");

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        findViewById(R.id.wallet).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonFunctions.ForWallet(ChallengeDetailsActivity.this);
            }
        });

        team1Name = findViewById(R.id.team1Name);
        team2Name = findViewById(R.id.team2Name);
        timeLeft = findViewById(R.id.timeLeft);

        team1Name.setText(gv.getTeam1_name());
        team2Name.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer(ChallengeDetailsActivity.this,gv.getMatch_time(),timeLeft);

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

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

        if(data.getContest_type().equals("Amount")){
            teamEnteredPB.setMax(data.getMaximum_user());
            teamEnteredPB.setProgress(data.getJoinedusers());

            teamsLeft.setText((data.getMaximum_user() - data.getJoinedusers())+" Spots left");
            totalTeams.setText("Total "+data.getMaximum_user()+" Spots");

            double winP = (data.getTotalwinners()*100)/data.getMaximum_user();
            percentageWinner.setText(winP+"% Winners");
        } else {
            teamEnteredPB.setMax(data.getJoinedusers());
            teamEnteredPB.setProgress(data.getJoinedusers());

            teamsLeft.setText(data.getJoinedusers()+" Spots joined");
            totalTeams.setText("Unlimited Spots");

            percentageWinner.setText(data.getWinning_percentage()+"% Winners");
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
                    if(cd.isConnectingToInternet())
                        MyTeams(data.getMatchchallengeid(), Integer.parseInt(data.getTeam_limit()));
                    else
                        AppUtils.showError_withAction(ChallengeDetailsActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NonNull Flashbar flashbar) {
                                MyTeams(data.getMatchchallengeid(), Integer.parseInt(data.getTeam_limit()));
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
                    LeaderboardUpcomingFragment leaderboardUpcomingFragment = new LeaderboardUpcomingFragment();
                    Bundle args_l = new Bundle();
                    args_l.putString("challenge_id",data.getMatchchallengeid());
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

    void MyTeams(String challenge_id, int max_teams) {
        String TAG = "ChallengeAdapter";
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<TeamsGetSet> call = apiInterface.getMyTeams(session.getUserAuth(),gv.getMatch_key(),challenge_id);
        call.enqueue(new Callback<TeamsGetSet>() {
            @Override
            public void onResponse(Call<TeamsGetSet> call, retrofit2.Response<TeamsGetSet> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        ArrayList<TeamsGetSet> teamList = new ArrayList<>();
                        teamList = response.body().getData();
                        SportsData sportsData = response.body().getSport_category();

                        int count = 0, joined = 0;
                        String teamid = "";
                        for(TeamsGetSet zz:teamList){
                            if(!zz.isSelected()) {
                                count++;
                                teamid = zz.getJointeamid();
                            } else
                                joined++;
                        }
                        int canJoin = max_teams - joined;

                        AppUtils.showLog(TAG,"Max Teams : "+max_teams);
                        AppUtils.showLog(TAG,"joined : "+joined);
                        AppUtils.showLog(TAG,"Can Join : "+canJoin);


                        if(count == 0){
                            startActivity(
                                    new Intent(ChallengeDetailsActivity.this, CreateTeamActivity.class)
                                            .putExtra("teamNumber",teamList.size()+1)
                                            .putExtra("challenge_id",challenge_id)
                            );
                        }else if(count == 1){
                            CommonFunctions.CheckBalance(
                                    ChallengeDetailsActivity.this,
                                    challenge_id,
                                    teamid,
                                    requestQueue,
                                    session,
                                    TAG,
                                    false
                            );

                        } else {
                            startActivity(
                                    new Intent(ChallengeDetailsActivity.this, ChooseTeamActivity.class)
                                            .putExtra("challenge_id",challenge_id)
                                            .putParcelableArrayListExtra("teams",teamList)
                                            .putExtra("sportsData",sportsData)
                                            .putExtra("maxTeams",canJoin)
                            );
                        }

                    } else if(response.code() == 401){
                        AppUtils.customToast(ChallengeDetailsActivity.this,"Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(ChallengeDetailsActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        AppUtils.showRetryOption(ChallengeDetailsActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                MyTeams(challenge_id,max_teams);
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(ChallengeDetailsActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            MyTeams(challenge_id,max_teams);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<TeamsGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(ChallengeDetailsActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MyTeams(challenge_id,max_teams);
                    }
                });
            }
        });
    }

}