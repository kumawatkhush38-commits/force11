package com.sp.force11.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Activity.OverFantasy.PreviewQuestionActivity;
import com.sp.force11.Pojo.MyTeamsPlayersGetSet;
import com.sp.force11.Pojo.Overs.PreviewQuestionsGetSet;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class PreviewActivity extends AppCompatActivity {

    TextView playerSelected,totalPlayers,homeTeamName,homeTeamCount,awayTeamCount
            ,awayTeamName,creditsLeft;
    ImageView team1Logo,team2Logo;
    LinearLayout allPlayersLL;
    ImageView editTeam;
    Button allQuestions;

    ArrayList<PlayersGetSet> list = new ArrayList<>();
    ArrayList<PlayerPosition> player_position;
    int totalPlayersCount,maxCredit;

    ArrayList<ArrayList<PlayersGetSet>> listSinglePlayers;
    ArrayList<PreviewQuestionsGetSet> questionsList = new ArrayList<>();
    ArrayList<String> titles;

    RequestQueue requestQueue;
    UserSessionManager session;
    GlobalVariables gv;

    String CaptainId,Vice_captainId;
    int teamNumber;
    boolean overs = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        findViewById(R.id.edit).setVisibility(View.VISIBLE);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        session = new UserSessionManager(this);
        gv = (GlobalVariables)getApplicationContext();
        requestQueue = Volley.newRequestQueue(this);

        String pointsValue = getIntent().getStringExtra("points");

        TextView title = findViewById(R.id.title);
        title.setText("Preview");



        // Add this line to find the totalPoints TextView
        TextView totalPointsTextView = findViewById(R.id.total_points);


        totalPointsTextView.setText(pointsValue);

        list = getIntent().getParcelableArrayListExtra("selectedPlayers");  //list of selected players
        player_position = getIntent().getParcelableArrayListExtra("player_position");  // Player position object for the type of players.
        totalPlayersCount = getIntent().getExtras().getInt("totalPlayers"); // Max Players count
        maxCredit = getIntent().getExtras().getInt("maxCredit"); // max credit
        teamNumber = getIntent().getExtras().getInt("teamNumber"); // team number

        if(getIntent().hasExtra("overs"))
            overs = getIntent().getExtras().getBoolean("overs");

        allQuestions = findViewById(R.id.allQuestions);
        if(overs) {
            double quesPoints = 0;
            questionsList = getIntent().getParcelableArrayListExtra("questionsList");

            for(PreviewQuestionsGetSet zz:questionsList){
                quesPoints += zz.getActual_point();
            }

            allQuestions.setVisibility(View.VISIBLE);
            allQuestions.setText("Preview Answers - ("+quesPoints+" pts)");
        } else
            allQuestions.setVisibility(View.GONE);

        editTeam = findViewById(R.id.edit);
        if(gv.getMatchStatus()=="upcoming"){
            editTeam.setVisibility(View.VISIBLE);
        }else{
            editTeam.setVisibility(View.GONE);
        }
        editTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ArrayList<MyTeamsPlayersGetSet> PlayersFromTeam = new ArrayList<>();
                for(PlayersGetSet zz:list){
                    MyTeamsPlayersGetSet ob = new MyTeamsPlayersGetSet();
                    ob.setTeam(zz.getTeam());
                    if(zz.isCaptain())
                        ob.setCaptain(1);
                    else
                        ob.setCaptain(0);
                    if(zz.isVicecaptain())
                        ob.setVicecaptain(1);
                    else
                        ob.setVicecaptain(0);
                    ob.setCredit(zz.getCredit());
                    ob.setId(zz.getName());
                    ob.setId(zz.getPlayerid());
                    ob.setPlayingstatus(zz.getPlayingstatus());
                    ob.setRole(zz.getRole());
                    ob.setImage1(zz.getImage());
                    ob.setPlayerimg(zz.getImage());
                    PlayersFromTeam.add(ob);
                }

                startActivity(
                        new Intent(PreviewActivity.this, CreateTeamActivity.class)
                                .putExtra("Edit",true)
                                .putExtra("teamNumber",teamNumber)
                                .putExtra("captain_id", CaptainId)
                                .putExtra("vicecaptain_id", Vice_captainId)
                                .putParcelableArrayListExtra("PlayersFromTeam",PlayersFromTeam)
                );
            }
        });

        allQuestions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(
                        new Intent(PreviewActivity.this, PreviewQuestionActivity.class)
                                .putParcelableArrayListExtra("questionsList",questionsList)
                );
//                Dialog d = new Dialog(PreviewActivity.this);
//                d.setContentView(R.layout.dialog_preview_questions);
//
//                TextView totalPoints = d.findViewById(R.id.totalPoints);
//
//                RecyclerView questions = d.findViewById(R.id.questions);
//                questions.setLayoutManager(new LinearLayoutManager(PreviewActivity.this));
//                questions.setAdapter(new previewQuestionsAdapter(PreviewActivity.this,questionsList));
//
//                d.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
//                d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//                d.show();
            }
        });

        // If team number is 0 than no edit button should be visible.
        if(teamNumber == 0)
            editTeam.setVisibility(View.GONE);

        playerSelected = findViewById(R.id.playerSelected);
        totalPlayers = findViewById(R.id.totalPlayers);
        homeTeamName = findViewById(R.id.homeTeamName);
        homeTeamCount = findViewById(R.id.homeTeamCount);
        awayTeamCount = findViewById(R.id.awayTeamCount);
        awayTeamName = findViewById(R.id.awayTeamName);
        creditsLeft = findViewById(R.id.creditsLeft);

        team1Logo = findViewById(R.id.team1Logo);
        team2Logo = findViewById(R.id.team2Logo);

        Picasso.get().load(gv.getTeam1_logo()).into(team1Logo);
        Picasso.get().load(gv.getTeam2_logo()).into(team2Logo);

        allPlayersLL = findViewById(R.id.allPlayersLL);

        listSinglePlayers = new ArrayList<>();
        titles = new ArrayList<>();

        // loop to enter the titles of each player type to array list.
        for(PlayerPosition zz:player_position){
            listSinglePlayers.add(new ArrayList<>());
            titles.add(zz.getFull_name());
        }

        // loop to enter the players of each type to their particular list
        for(int i = 0; i<player_position.size(); i++){
            for (PlayersGetSet zz : list){
                if (zz.getPosition_new().equalsIgnoreCase(player_position.get(i).getName()) || zz.getPosition_new().equalsIgnoreCase(player_position.get(i).getCode()))
                    listSinglePlayers.get(i).add(zz);
            }
        }

        int CR = maxCredit, homeCount = 0, awayCount = 0;
        // loop to count the credit used, and player count of both teams
        for (PlayersGetSet zz : list){
            CR -= zz.getCredit();
            if(zz.getTeam().equals("team2"))
                awayCount++;
            else
                homeCount++;
        }

        playerSelected.setText(String.valueOf(list.size()));
        totalPlayers.setText("/"+totalPlayersCount);
        homeTeamName.setText(gv.getTeam1_name());
        homeTeamCount.setText(String.valueOf(homeCount));
        awayTeamName.setText(gv.getTeam2_name());
        awayTeamCount.setText(String.valueOf(awayCount));
        creditsLeft.setText(String.valueOf(CR));

        if(!gv.getTeam1Color().equals("")) {
            homeTeamName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
            if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                homeTeamName.setTextColor(getResources().getColor(R.color.white));
            else
                homeTeamName.setTextColor(getResources().getColor(R.color.text_color));
        }

        if(!gv.getTeam2Color().equals("")) {
            awayTeamName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
            if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                awayTeamName.setTextColor(getResources().getColor(R.color.white));
            else
                awayTeamName.setTextColor(getResources().getColor(R.color.text_color));
        }


        allPlayersLL.removeAllViews();
        // loop to show the players on preview screen
        for(int i=0; i<player_position.size(); i++){
            AddPlayers(titles.get(i),listSinglePlayers.get(i));
            Log.d("list", "onCreate: " + i);
        }

    }

    /**
     *
     * Add Player function to show the player of the specific category to the preview screen.
     * @ Add Player
     * @param title_txt - title of the category;
     * @param list - Players list for that category.
     *
     *
     * */
    public void AddPlayers(String title_txt,ArrayList<PlayersGetSet> list){
        // show specific category.
        View view;
        LayoutInflater inflater = (LayoutInflater)getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = inflater.inflate(R.layout.preview_single, null);

        TextView title = view.findViewById(R.id.title);
        title.setText(title_txt);
        Log.d("list", "AddPlayers: " + title_txt);

        LinearLayout playersLayout,playersLayout1;
        playersLayout = view.findViewById(R.id.playersLayout);
        playersLayout1 = view.findViewById(R.id.playersLayout1);

        playersLayout.removeAllViews();
        playersLayout1.removeAllViews();

        // loop to show the players of that category
        for (int f = 0 ;f < list.size();f++) {

            View v;
            LayoutInflater inflater1 = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            v = inflater1.inflate(R.layout.preview_layout, null);

            CircleImageView image;
            TextView name, credit, cap, vc,playingstatus;
            RatingBar starValue;

            image = v.findViewById(R.id.image);

            name = v.findViewById(R.id.name);
            credit = v.findViewById(R.id.credit);
            cap = v.findViewById(R.id.cap);
            vc = v.findViewById(R.id.vc);
            starValue = v.findViewById(R.id.starValue);
            playingstatus = v.findViewById(R.id.playingstatus);



            if (list.get(f).isCaptain()) {
                cap.setVisibility(View.VISIBLE);
                CaptainId = list.get(f).getPlayerid();
//                list.get(f).setPoints(2 * list.get(f).getPoints());
            } else
                cap.setVisibility(View.GONE);

            if (list.get(f).isVicecaptain()) {
                vc.setVisibility(View.VISIBLE);
                Vice_captainId = list.get(f).getPlayerid();
//                list.get(f).setPoints(1.5 * list.get(f).getPoints());
            } else
                vc.setVisibility(View.GONE);

            if(list.get(f).isStar1()) {
                starValue.setVisibility(View.VISIBLE);
                starValue.setNumStars(1);
                starValue.setRating(1.0f);
//                list.get(f).setPoints(1.5 * list.get(f).getPoints());
            } else if(list.get(f).isStar2()) {
                starValue.setVisibility(View.VISIBLE);
                starValue.setNumStars(2);
                starValue.setRating(2.0f);
//                list.get(f).setPoints(2 * list.get(f).getPoints());
            } else if(list.get(f).isStar3()) {
                starValue.setVisibility(View.VISIBLE);
                starValue.setNumStars(3);
                starValue.setRating(3.0f);
//                list.get(f).setPoints(3 * list.get(f).getPoints());
            } else
                starValue.setVisibility(View.GONE);

            if(list.get(f).getImage() != null && !list.get(f).getImage().equals(""))
                Picasso.get().load(list.get(f).getImage()).into(image);
            name.setText(list.get(f).getName());
            Log.d("list", "AddPlayersN: " + list.get(f).getName());
            if(teamNumber == 0) {
                credit.setText(list.get(f).getCredit() + " Cr");

            }
            else{
                credit.setText(list.get(f).getPoints() + " Pts");
                Log.d("list", "AddPlayersPoints: " + list.get(f).getPoints());
            }
            if(gv.getMatchStatus().equals("upcoming")){
                if(list.get(f).getPlayingstatus() == 1) {
                    playingstatus.setVisibility(View.VISIBLE);
                    playingstatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#00CA20")));
                }else if(list.get(f).getPlayingstatus() == 0){
                    playingstatus.setVisibility(View.VISIBLE);
                    playingstatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DD0000")));
                }else{
                    starValue.setVisibility(View.GONE);
                }
            }else{
                starValue.setVisibility(View.GONE);
            }

//            if (list.get(f).getCaptain().equals("1")) {
//                cap.setVisibility(View.VISIBLE);
//                CaptainId = list.get(f).getPlayerid();
//            } else
//                cap.setVisibility(View.GONE);
//
//            if (list.get(f).getVicecaptain().equals("1")) {
//                cap.setVisibility(View.VISIBLE);
//                CaptainId = list.get(f).getPlayerid();
//            } else
//                cap.setVisibility(View.GONE);

            if(list.get(f).getTeam().equals("team1")) {
                if(!gv.getTeam1Color().equals("")) {
                    name.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                    cap.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                    vc.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                    image.setBorderColor(Color.parseColor(gv.getTeam1Color()));

                    if (ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5) {
                        name.setTextColor(getResources().getColor(R.color.white));
                        cap.setTextColor(getResources().getColor(R.color.white));
                        vc.setTextColor(getResources().getColor(R.color.white));
                    } else {
                        name.setTextColor(getResources().getColor(R.color.text_color));
                        cap.setTextColor(getResources().getColor(R.color.text_color));
                        vc.setTextColor(getResources().getColor(R.color.text_color));
                    }
                }
            } else {
                if(!gv.getTeam2Color().equals("")) {
                    name.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                    cap.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                    vc.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                    image.setBorderColor(Color.parseColor(gv.getTeam2Color()));

                    if (ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5) {
                        name.setTextColor(getResources().getColor(R.color.white));
                        cap.setTextColor(getResources().getColor(R.color.white));
                        vc.setTextColor(getResources().getColor(R.color.white));
                    } else {
                        name.setTextColor(getResources().getColor(R.color.text_color));
                        cap.setTextColor(getResources().getColor(R.color.text_color));
                        vc.setTextColor(getResources().getColor(R.color.text_color));
                    }
                }
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT);
            params.weight = 1.0f;
            params.gravity = Gravity.CENTER;
            v.setLayoutParams(params);

            if (f < 4) {
                playersLayout.addView(v);
                playersLayout.setVisibility(View.VISIBLE);
            } else {
                playersLayout1.setVisibility(View.VISIBLE);
                playersLayout1.addView(v);
            }
        }

        if(list.size() > 0) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.weight = 1.0f;
            params.gravity = Gravity.CENTER;
            view.setLayoutParams(params);
            allPlayersLL.addView(view);
        }
    }

}