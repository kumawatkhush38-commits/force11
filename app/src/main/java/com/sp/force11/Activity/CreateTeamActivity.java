package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Fragment.PlayersFragment;
import com.sp.force11.Pojo.MyTeamsPlayersGetSet;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateTeamActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = CreateTeamActivity.this.getClass().getSimpleName();
    public static String sortBy = "selectionPercentage_desc";
    TextView timeLeft, maxPlayers, team1, team2, btnPreview;
    ImageView team1Logo, team2Logo;
    public static TabLayout tab_layout;
    ViewPager viewPager;
    public static LinearLayout counterll;
    public static TextView leftPlayers, leftAmount,count1team,count2team;
    public static Button btnContinue;
    public static Activity fa;

    ArrayList<ArrayList<PlayersGetSet>> listSinglePlayers = new ArrayList<>();
    ArrayList<PlayersGetSet> list, selected;
    SportsData sport_category;
    ArrayList<PlayerPosition> player_position;
    String challenge_id = "";
    int teamNumber, checkStatus = 0;
    boolean edit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_team);

        fa = this;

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

        findViewById(R.id.info).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        teamNumber = getIntent().getExtras().getInt("teamNumber");  // team Number to create or edit a team
        if (getIntent().hasExtra("Edit"))    // Check if user is creating new team or editing any existing team.
            edit = getIntent().getExtras().getBoolean("Edit");


//        Header
        TextView title = findViewById(R.id.title);
        title.setText("Create Team - " + teamNumber);

        timeLeft = findViewById(R.id.timeLeft);

        maxPlayers = findViewById(R.id.maxPlayers);
        team1 = findViewById(R.id.team1);
        team2 = findViewById(R.id.team2);
        team1Logo = findViewById(R.id.team1Logo);
        team2Logo = findViewById(R.id.team2Logo);

        team1.setText(gv.getTeam1_name());
        team2.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer(CreateTeamActivity.this, gv.getMatch_time(), timeLeft);


        Picasso.get().load(gv.getTeam1_logo()).into(team1Logo);
        Picasso.get().load(gv.getTeam2_logo()).into(team2Logo);

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);
        counterll = findViewById(R.id.counterll);

        leftPlayers = findViewById(R.id.selectedPlayers);
        leftAmount = findViewById(R.id.credits);
        btnContinue = findViewById(R.id.btnContinue);
        btnPreview = findViewById(R.id.btnPreview);
        count1team = findViewById(R.id.count1team);
        count2team = findViewById(R.id.count2team);


        if (getIntent().hasExtra("challenge_id"))
            challenge_id = getIntent().getExtras().getString("challenge_id");
        // Challenge id to check if team created has to join any contest

        if (cd.isConnectingToInternet()) {
            getPlayers();
        } else
            AppUtils.showError_withAction(CreateTeamActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getPlayers();
                }
            });

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selected = new ArrayList<>();
                for (PlayersGetSet zz : list) {
                    if (zz.isSelected())
                        selected.add(zz);
                }

                if (sport_category.getCategory() == null)
                    sport_category.setCategory("cricket");

                Intent ii = new Intent(CreateTeamActivity.this, CaptainActivity.class)
                        .putParcelableArrayListExtra("selectedPlayers", selected)
                        .putParcelableArrayListExtra("player_position", player_position)
                        .putExtra("maxCredit", sport_category.getMax_credits())
                        .putExtra("totalPlayers", sport_category.getMax_players())
                        .putExtra("category", sport_category.getCategory())
                        .putExtra("teamNumber", teamNumber)
                        .putExtra("challenge_id", challenge_id);


                startActivity(ii);
            }
        });

        btnPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selected = new ArrayList<>();
                for (PlayersGetSet zz : list) {
                    if (zz.isSelected())
                        selected.add(zz);
                }

                for (PlayerPosition zz : player_position) {
                    for (int i = 0; i < selected.size(); i++) {
                        if (zz.getCode().equals(selected.get(i).getRole()))
                            selected.get(i).setPosition_new(zz.getName());
                    }
                }

                if (sport_category.getCategory() == null)
                    sport_category.setCategory("cricket");

                startActivity(
                        new Intent(CreateTeamActivity.this, PreviewActivity.class)
                                .putParcelableArrayListExtra("selectedPlayers", selected)
                                .putParcelableArrayListExtra("player_position", player_position)
                                .putExtra("teamNumber", 0)
                                .putExtra("totalPlayers", sport_category.getMax_players())
                                .putExtra("maxCredit", sport_category.getMax_credits())
                                .putExtra("category", sport_category.getCategory())
                );
            }
        });
    }

    /**
     *
     * View Pager Class for the Players type received from the API
     *
     * */

    public class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            PlayersFragment fragment = new PlayersFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelableArrayList("list", list);
            bundle.putParcelableArrayList("list1", listSinglePlayers.get(position));
            bundle.putString("text", "Pick " + player_position.get(position).getMin_players_per_team() + "-" + player_position.get(position).getMax_players_per_team() + " " + player_position.get(position).getFull_name());
            bundle.putInt("Max_Players", sport_category.getMax_players());
            bundle.putInt("MaxCredits", sport_category.getMax_credits());
            bundle.putString("playerCode", player_position.get(position).getCode());
            bundle.putParcelable("SportCategory", sport_category);
            bundle.putParcelableArrayList("player_position", player_position);
            fragment.setArguments(bundle);

            return fragment;
        }

        @Override
        public int getCount() {
            return player_position.size();
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return player_position.get(position).getName();
        }

    }

    /**
     *
     * get list of all Players and their categories [Like Keeper/batsman/..]
     *
     * */


    void getPlayers() {
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<PlayersGetSet> call = apiInterface.getPlayers(session.getUserAuth(), gv.getMatch_key());
        call.enqueue(new Callback<PlayersGetSet>() {
            @Override
            public void onResponse(Call<PlayersGetSet> call, Response<PlayersGetSet> response) {
                progressDialog.dismiss();
                if (response.code() == 200) {
                    try {
                        list = response.body().getData();

                        for (PlayersGetSet obj : list) {
                            if (obj.getPlayingstatus() == 1){
                                checkStatus = 1;
                            }
                        }
                        if(checkStatus == 1){
                            Collections.sort(list, new Comparator<PlayersGetSet>() {
                                @Override
                                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                                    return (ob1.getPlayingstatus() > ob2.getPlayingstatus()) ? -1 : (ob1.getPlayingstatus() > ob2.getPlayingstatus()) ? 1 : 0;
                                }
                            });
                        }
                        sport_category = response.body().getSport_category();
                        player_position = sport_category.getPlayer_positions();

                        maxPlayers.setText(" /" + sport_category.getMax_players());

                        if (edit) {  // if team is for edit or clone than select the players that are in the team that is to be copied or edited
                            ArrayList<MyTeamsPlayersGetSet> PlayersFromTeam = getIntent().getParcelableArrayListExtra("PlayersFromTeam");
                            String captain_id = getIntent().getExtras().getString("captain_id");
                            String vicecaptain_id = getIntent().getExtras().getString("vicecaptain_id");

                            for (MyTeamsPlayersGetSet xx : PlayersFromTeam) {
                                for (int i = 0; i < list.size(); i++) {
                                    if (xx.getId().equals(list.get(i).getPlayerid())) {
                                        list.get(i).setSelected(true);
                                        if (list.get(i).getPlayerid().equals(captain_id))
                                            list.get(i).setCaptain(true);
                                        if (list.get(i).getPlayerid().equals(vicecaptain_id))
                                            list.get(i).setVicecaptain(true);
                                    }
                                }
                            }
                        }

                        // Creating empty list for the players
                        for (PlayerPosition zz : player_position) {
                            listSinglePlayers.add(new ArrayList<>());
                        }

                        // Entering the players in the list of their category
                        for (int i = 0; i < player_position.size(); i++) {
                            for (PlayersGetSet zz : list) {
                                if (zz.getRole().equals(player_position.get(i).getCode()))  // check if player's role is equal to the role of the category,
                                                                                            // if same then enter the player to the list of that category.
                                    listSinglePlayers.get(i).add(zz);
                            }
                        }

                        viewPager.setOffscreenPageLimit(4);

                        tab_layout.setupWithViewPager(viewPager);
                        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));

                        for (int i = 0; i < player_position.size(); i++) {
                            tab_layout.getTabAt(i).setId(i);
                        }

                    } catch (Exception e) {
                        AppUtils.showLog(TAG, e.getMessage());
                        AppUtils.showRetryOption(CreateTeamActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getPlayers();
                            }
                        });
                    }
                } else if (response.code() == 401) {
                    AppUtils.customToast(CreateTeamActivity.this, "Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(CreateTeamActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(CreateTeamActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getPlayers();
                        }
                    });
            }

            @Override
            public void onFailure(Call<PlayersGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showRetryOption(CreateTeamActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getPlayers();
                    }
                });
            }
        });
    }

}