package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Fragment.ChallengesFragment;
import com.sp.force11.Fragment.JoinedChallengesFragment;
import com.sp.force11.Fragment.MyTeamsFragment;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

public class ChallengesActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = ChallengesActivity.this.getClass().getSimpleName();

    TextView team1Name,team2Name,timeLeft;
    TabLayout tab_layout;
    ViewPager viewPager;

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
                Intent intent = new Intent(v.getContext(), FragmentManagerActivity.class);
                v.getContext().startActivity(intent);
            }
        });

        findViewById(R.id.wallet).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonFunctions.ForWallet(ChallengesActivity.this);
            }
        });

        team1Name = findViewById(R.id.team1Name);
        team2Name = findViewById(R.id.team2Name);
        timeLeft = findViewById(R.id.timeLeft);

        team1Name.setText(gv.getTeam1_name());
        team2Name.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer(ChallengesActivity.this,gv.getMatch_time(),timeLeft);

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));
        tab_layout.setupWithViewPager(viewPager);
    }

    /**
     *
     * Adapter for the ViewPager
     * 1. All Challenges
     * 2. Joined Challenges
     * 3. Teams Created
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
                    ChallengesFragment challengesFragment = new ChallengesFragment();
                    challengesFragment.setArguments(args_challenge);
                    return challengesFragment;
                case 1 :
                    Bundle args_joiend = new Bundle();
                    args_joiend.putString("match_key",gv.getMatch_key());
                    JoinedChallengesFragment joinedChallengesFragment = new JoinedChallengesFragment();
                    joinedChallengesFragment.setArguments(args_joiend);
                    return joinedChallengesFragment;
                default:
                    Bundle args_myTeams = new Bundle();
                    args_myTeams.putString("match_key",gv.getMatch_key());
                    args_myTeams.putString("from","upcoming");
                    MyTeamsFragment myTeamsFragment = new MyTeamsFragment("upcoming");
                    myTeamsFragment.setArguments(args_myTeams);
                    return myTeamsFragment;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position){
                case 0 : return "Contests";
                case 1 : return "My Contests";
                default: return "My Teams";
            }
        }
    }

}