package com.sp.force11.Activity.OverFantasy;

import android.app.Dialog;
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
import com.sp.force11.Fragment.OverFantasy.OverChallengesFragment;
import com.sp.force11.Fragment.OverFantasy.OverJoinedChallengesFragment;
import com.sp.force11.Pojo.Overs.Questions;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

public class OverChallengesActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = OverChallengesActivity.this.getClass().getSimpleName();

    TextView team1Name,team2Name,timeLeft;
    TabLayout tab_layout;
    ViewPager viewPager;

    ArrayList<Questions> questions_list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenges);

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
                CommonFunctions.ForWallet(OverChallengesActivity.this);
            }
        });

        questions_list = getIntent().getParcelableArrayListExtra("questions");

        team1Name = findViewById(R.id.team1Name);
        team2Name = findViewById(R.id.team2Name);
        timeLeft = findViewById(R.id.timeLeft);

        team1Name.setText(gv.getTeam1_name());
        team2Name.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer_overs(OverChallengesActivity.this,gv.getMatch_time(),timeLeft);

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));
        tab_layout.setupWithViewPager(viewPager);
    }


    /*
     *
     * Adapter for the ViewPager
     * 1. All Challenges
     * 2. Joined Challenges
     *
     * */
    private class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            switch (position){
                case 0 :
                    Bundle args_challenge = new Bundle();
                    args_challenge.putString("match_key",gv.getMatch_key());
                    args_challenge.putString("over_id",gv.getOver_key());
                    args_challenge.putParcelableArrayList("questions",questions_list);
                    OverChallengesFragment OverChallengesFragment = new OverChallengesFragment();
                    OverChallengesFragment.setArguments(args_challenge);
                    return OverChallengesFragment;
                default:
                    Bundle args_joiend = new Bundle();
                    args_joiend.putString("match_key",gv.getMatch_key());
                    args_joiend.putString("over_id",gv.getOver_key());
                    args_joiend.putParcelableArrayList("questions",questions_list);
                    OverJoinedChallengesFragment joinedChallengesFragment = new OverJoinedChallengesFragment();
                    joinedChallengesFragment.setArguments(args_joiend);
                    return joinedChallengesFragment;
             /*   default:
                    Bundle args_myTeams = new Bundle();
                    args_myTeams.putString("match_key",gv.getMatch_key());
                    args_myTeams.putString("over_id",gv.getOver_key());
                    args_myTeams.putString("from","upcoming");
                    OverMyTeamsFragment myTeamsFragment = new OverMyTeamsFragment();
                    myTeamsFragment.setArguments(args_myTeams);
                    return myTeamsFragment;*/
            }
        }

        @Override
        public int getCount() {
            return 2;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position){
                case 0 : return "Contests";
                default: return "My Contests";
                /*default: return "My Teams";*/
            }
        }
    }

}