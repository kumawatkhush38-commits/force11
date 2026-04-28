package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Adapter.MyTeamsAdapter;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

public class ChooseTeamActivity extends AppCompatActivity {

    Button btnJoinContest,btnCreateTeam;
    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    GlobalVariables gv;
    RecyclerView teams;
    String TAG = ChooseTeamActivity.class.getSimpleName();
    ArrayList<TeamsGetSet> teamList = new ArrayList<>();
    SportsData sportsData;

    String challenge_id;
    int maxTeams;
    boolean switchTeam = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_team);

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        progressDialog = AppUtils.getProgressDialog(this);
        requestQueue = Volley.newRequestQueue(this);
        gv = (GlobalVariables) getApplicationContext();

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Choose Team");


        //Data received from the Previous activities
        challenge_id = getIntent().getExtras().getString("challenge_id");
        maxTeams = getIntent().getExtras().getInt("maxTeams");
        teamList = getIntent().getParcelableArrayListExtra("teams");
        sportsData = getIntent().getParcelableExtra("sportsData");

        // Check if user come for join or switch team
        if(getIntent().hasExtra("switchTeam"))
            switchTeam = getIntent().getExtras().getBoolean("switchTeam");

        teams = findViewById(R.id.teams);
        teams.setLayoutManager(new LinearLayoutManager(this));
        teams.setAdapter(new MyTeamsAdapter(this,teamList,sportsData,"select","upcoming"));

        btnCreateTeam = findViewById(R.id.btnCreateTeam);
        // Create team to join the contest
        btnCreateTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(
                        new Intent(ChooseTeamActivity.this, CreateTeamActivity.class)
                                .putExtra("teamNumber",teamList.size()+1)
                                .putExtra("challenge_id",challenge_id)
                );
            }
        });

        btnJoinContest = findViewById(R.id.btnJoin);
        btnJoinContest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectedTeams = "";
                for(TeamsGetSet zz:teamList){
                    if(zz.isPicked())
                        selectedTeams += ","+zz.getJointeamid();
                }

                AppUtils.showLog(TAG,"Selected Teams : "+selectedTeams);

                if(selectedTeams.length() > 0){
                    selectedTeams = selectedTeams.substring(1);

                    if(selectedTeams.split(",").length > maxTeams){
                        AppUtils.showError(ChooseTeamActivity.this,"You can select only "+maxTeams+" teams only.");
                    } else {
                        if (switchTeam) {
                            // For Switching old team with new team
                            String leagueID = getIntent().getExtras().getString("leagueID");
                            if(cd.isConnectingToInternet()){
                                CommonFunctions.switchTeam(
                                        gv.getMatch_key(),                             // Match Key
                                        ChooseTeamActivity.this,                       // Context
                                        selectedTeams,                                 // Team ID
                                        leagueID,                                      // Join League ID
                                        challenge_id,                                  // Challenge ID
                                        requestQueue,                                  // Request Queue
                                        session,                                       // Session Manager
                                        TAG                                            // TAG for Logs
                                );
                            } else {
                                String finalSelectedTeams1 = selectedTeams;
                                AppUtils.showError_withAction(ChooseTeamActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                                    @Override
                                    public void onActionTapped(@NonNull Flashbar flashbar) {
                                        CommonFunctions.switchTeam(
                                                gv.getMatch_key(),                             // Match Key
                                                ChooseTeamActivity.this,                       // Context
                                                finalSelectedTeams1,                                 // Team ID
                                                leagueID,                                      // Join League ID
                                                challenge_id,                                  // Challenge ID
                                                requestQueue,                                  // Request Queue
                                                session,                                       // Session Manager
                                                TAG                                            // TAG for Logs
                                        );
                                    }
                                });
                            }
                        } else {
                            // For joining contest with new team
                            if (cd.isConnectingToInternet())
                                CommonFunctions.CheckBalance(
                                        ChooseTeamActivity.this,                     // Context
                                        challenge_id,                                       // Challenge ID
                                        selectedTeams,                                      // Team ID
                                        requestQueue,                                       // Request Queue
                                        session,
                                        TAG,
                                        true                                                // Check if activity is to be finished
                                );
                            else {
                                String finalSelectedTeams = selectedTeams;
                                AppUtils.showError_withAction(ChooseTeamActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                                    @Override
                                    public void onActionTapped(@NonNull Flashbar flashbar) {
                                        CommonFunctions.CheckBalance(
                                                ChooseTeamActivity.this,
                                                challenge_id,
                                                finalSelectedTeams,
                                                requestQueue,
                                                session,
                                                TAG,
                                                true
                                        );
                                    }
                                });
                            }
                        }
                    }
                } else
                    AppUtils.showError(ChooseTeamActivity.this,"Please select your team to join..");
            }
        });

        if(switchTeam){  // In case of switch team Hide Create team button
            btnCreateTeam.setVisibility(View.GONE);
            btnJoinContest.setText("Switch Team");
        }

    }
}