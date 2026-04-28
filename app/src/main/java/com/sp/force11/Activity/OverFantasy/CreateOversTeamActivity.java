package com.sp.force11.Activity.OverFantasy;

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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.PreviewActivity;
import com.sp.force11.Fragment.OverFantasy.PlayersOversFragment;
import com.sp.force11.Pojo.Overs.Questions;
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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateOversTeamActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = CreateOversTeamActivity.this.getClass().getSimpleName();
    TextView timeLeft,maxPlayers,team1,team2;
    ImageView team1Logo,team2Logo;
    public static TabLayout tab_layout;
    ViewPager viewPager;
    public static LinearLayout counterll;
    public static TextView leftPlayers,leftAmount;
    public static Button btnContinue,btnPreview;
    public static Activity fa;

    ArrayList<Questions> questions_list;

    ArrayList<ArrayList<PlayersGetSet>> listSinglePlayers = new ArrayList<>();
    ArrayList<PlayersGetSet> list,selected;
    SportsData sport_category;
    ArrayList<PlayerPosition> player_position;
    String challenge_id = "";
    int teamNumber = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_team);

        fa = this;

        // Basic Variables
        cd = new ConnectionDetector(getApplicationContext());  // to Check Internet Connection
        gv = (GlobalVariables) getApplicationContext();   // for the global variables
        requestQueue = Volley.newRequestQueue(getApplicationContext());   // Request Queue for volley
        session = new UserSessionManager(getApplicationContext());  // Session for shared Prefrence
        progressDialog = new AppUtils().getProgressDialog(this);   // Progress Dialog


        // Back Button
        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Info Icon
        findViewById(R.id.info).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        // Question list received from the previous activity
        questions_list = getIntent().getParcelableArrayListExtra("questions");

//        Header
        TextView title = findViewById(R.id.title);
        title.setText("Create Team - "+teamNumber);

        timeLeft = findViewById(R.id.timeLeft);

        maxPlayers = findViewById(R.id.maxPlayers);
        team1 = findViewById(R.id.team1);
        team2 = findViewById(R.id.team2);
        team1Logo = findViewById(R.id.team1Logo);
        team2Logo = findViewById(R.id.team2Logo);

        team1.setText(gv.getTeam1_name());
        team2.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer_overs(CreateOversTeamActivity.this,gv.getMatch_time(),timeLeft);

        Picasso.get().load(gv.getTeam1_logo()).into(team1Logo);
        Picasso.get().load(gv.getTeam2_logo()).into(team2Logo);

        // Main Layout
        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);
        counterll = findViewById(R.id.counterll);

        leftPlayers = findViewById(R.id.selectedPlayers);
        leftAmount = findViewById(R.id.credits);
        btnContinue = findViewById(R.id.btnContinue);
        btnPreview = findViewById(R.id.btnPreview);

        challenge_id = gv.getChallenge_id();

        if(cd.isConnectingToInternet()){
            getPlayers();
        } else
            AppUtils.showError_withAction(CreateOversTeamActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getPlayers();
                }
            });

        // Continue button to send data to next activity (Choose Captain & Vice Captain)
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selected = new ArrayList<>();
                for(PlayersGetSet zz:list){
                    if(zz.isSelected())
                        selected.add(zz);
                }

                if(sport_category.getCategory() == null)
                    sport_category.setCategory("cricket");

                Intent ii = new Intent(CreateOversTeamActivity.this, StarsActivity.class)
                        .putParcelableArrayListExtra("selectedPlayers",selected)
                        .putParcelableArrayListExtra("player_position",player_position)
                        .putParcelableArrayListExtra("questions",questions_list)
                        .putExtra("maxCredit",sport_category.getMax_credits())
                        .putExtra("totalPlayers",sport_category.getMax_players())
                        .putExtra("category",sport_category.getCategory())
                        .putExtra("teamNumber",teamNumber)
                        .putExtra("challenge_id",challenge_id);
                startActivity(ii);
            }
        });


        // Preview Button to show all the selected Players
        btnPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selected = new ArrayList<>();
                for(PlayersGetSet zz:list){
                    if(zz.isSelected())
                        selected.add(zz);
                }

                for(PlayerPosition zz:player_position){
                    for(int i =0; i<selected.size(); i++){
                        if(zz.getCode().equals(selected.get(i).getRole()))
                            selected.get(i).setPosition_new(zz.getName());
                    }
                }

                if(sport_category.getCategory() == null)
                    sport_category.setCategory("cricket");

                startActivity(
                        new Intent(CreateOversTeamActivity.this, PreviewActivity.class)
                                .putParcelableArrayListExtra("selectedPlayers",selected)
                                .putParcelableArrayListExtra("player_position",player_position)
                                .putExtra("teamNumber",0)
                                .putExtra("totalPlayers",sport_category.getMax_players())
                                .putExtra("maxCredit",sport_category.getMax_credits())
                                .putExtra("category",sport_category.getCategory())
                );
            }
        });
    }


    /*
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
            PlayersOversFragment fragment = new PlayersOversFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelableArrayList("list",list);
            bundle.putParcelableArrayList("list1",listSinglePlayers.get(position));
            bundle.putString("text","Pick "+player_position.get(position).getMin_players_per_team()+"-"+player_position.get(position).getMax_players_per_team()+" "+player_position.get(position).getFull_name());
            bundle.putInt("Max_Players",sport_category.getMax_players());
            bundle.putInt("MaxCredits",sport_category.getMax_credits());
            bundle.putString("playerCode",player_position.get(position).getCode());
            bundle.putParcelable("SportCategory",sport_category);
            bundle.putParcelableArrayList("player_position",player_position);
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


    /*
    *
    * Get all players & their types
    *
    * */
    void getPlayers(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<PlayersGetSet> call = apiInterface.getPlayers_overs(session.getUserAuth(),gv.getMatch_key());
        call.enqueue(new Callback<PlayersGetSet>() {
            @Override
            public void onResponse(Call<PlayersGetSet> call, Response<PlayersGetSet> response) {
                progressDialog.dismiss();
                if(response.code() == 200){
                    try{
                        list = response.body().getData();

                        sport_category = response.body().getSport_category();
                        player_position = sport_category.getPlayer_positions();

                        maxPlayers.setText(" /"+sport_category.getMax_players());

                        for(PlayerPosition zz:player_position){
                            listSinglePlayers.add(new ArrayList<>());
                        }

                        for(int i = 0; i<player_position.size(); i++){
                            for (PlayersGetSet zz : list){
                                if (zz.getRole().equals(player_position.get(i).getCode()))
                                    listSinglePlayers.get(i).add(zz);
                            }
                        }

                        viewPager.setOffscreenPageLimit(4);

                        tab_layout.setupWithViewPager(viewPager);
                        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));

                        for(int i =0; i<player_position.size(); i++){
                            tab_layout.getTabAt(i).setId(i);
                        }

                    } catch (Exception e){
                        AppUtils.showLog(TAG,e.getMessage());
                        AppUtils.showRetryOption(CreateOversTeamActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getPlayers();
                            }
                        });
                    }
                } else if(response.code()==401){
                    AppUtils.customToast(CreateOversTeamActivity.this,"Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(CreateOversTeamActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(CreateOversTeamActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getPlayers();
                        }
                    });
            }

            @Override
            public void onFailure(Call<PlayersGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showRetryOption(CreateOversTeamActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getPlayers();
                    }
                });
            }
        });
    }

}