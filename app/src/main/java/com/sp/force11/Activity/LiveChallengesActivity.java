package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sp.force11.Fragment.StatsFragment;
import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sp.force11.Adapter.OverFantasy.OversScoresAdapter;
import com.sp.force11.Fragment.MyContestJoinedFragment;
import com.sp.force11.Fragment.MyTeamsFragment;
import com.sp.force11.Fragment.ScoreboardFragment;
import com.sp.force11.Pojo.Overs.Score;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LiveChallengesActivity extends AppCompatActivity {

    UserSessionManager session;
    ConnectionDetector cd;
    GlobalVariables gv;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    String TAG = LiveChallengesActivity.class.getSimpleName();

    TextView seriesName, matchDate, team1Name, team1FullName, team1Score, match_status, score_status,
            team2Name, team2FullName, team2Score, score_status_completed, wonAmount;
    ImageView team1Logo, team2Logo;
    TextView bat1_name, bat1_score, bat2_name, bat2_score, bowl_name, bowl_overs;
    RecyclerView overData;
    LinearLayout currentPlayersLL, wonAmountLL;

    TabLayout tab_layout;
    ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_challenges);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Back");

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        gv = (GlobalVariables) getApplicationContext();
        progressDialog = AppUtils.getProgressDialog(this);
        requestQueue = Volley.newRequestQueue(this);

        /**
         *
         * Scorecard Variables
         *
         * */
        seriesName = findViewById(R.id.seriesName);
        matchDate = findViewById(R.id.matchDate);
        team1Name = findViewById(R.id.team1Name);
        team1FullName = findViewById(R.id.team1FullName);
        team1Score = findViewById(R.id.team1Score);
        team1Logo = findViewById(R.id.team1Logo);
        team2Name = findViewById(R.id.team2Name);
        team2FullName = findViewById(R.id.team2FullName);
        team2Score = findViewById(R.id.team2Score);
        team2Logo = findViewById(R.id.team2Logo);
        match_status = findViewById(R.id.match_status);
        score_status = findViewById(R.id.score_status);
        score_status_completed = findViewById(R.id.score_status_completed);
        currentPlayersLL = findViewById(R.id.currentPlayersLL);
        wonAmountLL = findViewById(R.id.wonAmountLL);
        wonAmount = findViewById(R.id.wonAmount);

        seriesName.setText(gv.getSeriesName());
        AppUtils.setDate_text(gv.getMatch_time(), matchDate);
        team1Name.setText(gv.getTeam1_name());
        team1FullName.setText(gv.getTeam1FullName());
        team2Name.setText(gv.getTeam2_name());
        team2FullName.setText(gv.getTeam2FullName());

        match_status.setText(gv.getMatchStatus());

        Picasso.get().load(gv.getTeam1_logo()).into(team1Logo);
        Picasso.get().load(gv.getTeam2_logo()).into(team2Logo);

        bat1_name = findViewById(R.id.bat1_name);
        bat1_score = findViewById(R.id.bat1_score);
        bat2_name = findViewById(R.id.bat2_name);
        bat2_score = findViewById(R.id.bat2_score);
        bowl_name = findViewById(R.id.bowl_name);
        bowl_overs = findViewById(R.id.bowl_overs);

        overData = findViewById(R.id.overData);
        overData.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));

        tab_layout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.viewPager);

        tab_layout.setupWithViewPager(viewPager);
        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));

        if (cd.isConnectingToInternet()) {
            getScorecard();
        } else
            AppUtils.showError_withAction(LiveChallengesActivity.this, "Internet not Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getScorecard();
                }
            });
    }

    /**
     * Section Pager Adapter for fragments
     * 1. Live Joined Contests
     * 2. My Created Teams
     * 3. Scorecard
     */
    class SectionPagerAdapter extends FragmentStatePagerAdapter {

        public SectionPagerAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    MyContestJoinedFragment myContestJoinedAdapter = new MyContestJoinedFragment();
                    Bundle args = new Bundle();
                    args.putString("match_key", gv.getMatch_key());
                    myContestJoinedAdapter.setArguments(args);
                    return myContestJoinedAdapter;
                case 1:
                    Bundle args_myTeams = new Bundle();
                    args_myTeams.putString("match_key", gv.getMatch_key());
                    args_myTeams.putString("from", "live");
                    MyTeamsFragment myTeamsFragment = new MyTeamsFragment("live");
                    myTeamsFragment.setArguments(args_myTeams);
                    return myTeamsFragment;

                case 2:
                    Bundle args_scorecard = new Bundle();
                    args_scorecard.putString("match_key", gv.getMatch_key());
                    ScoreboardFragment scorecardFragment = new ScoreboardFragment();
                    scorecardFragment.setArguments(args_scorecard);
                    return scorecardFragment;

                default:
                    Log.d("fetchStats", "accessed");
                    Bundle args_Stats = new Bundle();
                    args_Stats.putString("match_key", gv.getMatch_key());
                    Log.d("fetchStats", "matchkey1 " + gv.getMatch_key());
                    StatsFragment statsFragment = new StatsFragment();
                    statsFragment.setArguments(args_Stats);
                    return statsFragment;


            }
        }

        @Override
        public int getCount() {
            return 4;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            switch (position) {
                case 0:
                    return "My Contests";
                case 1:
                    return "My Teams";
                case 2:
                    return "Scorecard";
                case 3: // Adding the new item
                    return "Stats"; // Replace this with your desired title
                default:
                    return null;
            }
        }
    }


    /**
     * Scorecard API to set the scorecard card.
     */

    void getScorecard() {
//        progressDialog.show();
        try {
            String url = Constant.base_url + Constant.scoreCard + "?matchkey=" + gv.getMatch_key();
            AppUtils.showLog(TAG, url);
            StringRequest request = new StringRequest(Request.Method.GET, url,
                    new Response.Listener<String>() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onResponse(String response) {
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, response);
                            try {
                                JSONObject jsonObject = new JSONObject(response).getJSONObject("data");
                                team1Score.setText(jsonObject.getString("Team1_Totalruns1") + "/" + jsonObject.getString("Team1_Totalwickets1")
                                        + "(" + jsonObject.getString("Team1_Totalovers1") + ")");

                                Log.d("list", "onResponse: " + jsonObject.getString("Team1_Totalruns1"));

                                team2Score.setText(jsonObject.getString("Team2_Totalruns1") + "/" + jsonObject.getString("Team2_Totalwickets1")
                                        + "(" + jsonObject.getString("Team2_Totalovers1") + ")");

                                if (!jsonObject.getString("Team1_Totalovers2").equals("0") || !jsonObject.getString("Team2_Totalovers2").equals("0")) {
                                    if (!jsonObject.getString("Team1_Totalovers2").equals("0"))
                                        team1Score.append("  &  " + jsonObject.getString("Team1_Totalruns2") + "/" + jsonObject.getString("Team1_Totalwickets2")
                                                + "(" + jsonObject.getString("Team1_Totalovers2") + ")");
                                    if (!jsonObject.getString("Team2_Totalovers2").equals("0"))
                                        team2Score.append("  &  " + jsonObject.getString("Team2_Totalruns2") + "/" + jsonObject.getString("Team1_Totalwickets2")
                                                + "(" + jsonObject.getString("Team2_Totalovers2") + ")");
                                }

                                progressDialog.dismiss();

                                // changes in scorecard card according to the match status
                                if (gv.getMatchStatus().equals("Live")) {
                                    score_status.setText(jsonObject.getString("Winning_Status"));
                                    score_status.setVisibility(View.VISIBLE);
                                    score_status_completed.setVisibility(View.GONE);
                                    wonAmountLL.setVisibility(View.GONE);
                                    currentPlayersLL.setVisibility(View.VISIBLE);
                                } else if (gv.getMatchStatus().equals("Review")) {
                                    currentPlayersLL.setVisibility(View.GONE);
                                    score_status_completed.setVisibility(View.VISIBLE);
                                    score_status.setVisibility(View.VISIBLE);
                                    wonAmountLL.setVisibility(View.GONE);
                                    score_status.setText("");
                                    score_status_completed.setText(jsonObject.getString("Winning_Status"));
                                } else {
                                    currentPlayersLL.setVisibility(View.GONE);
                                    score_status_completed.setVisibility(View.VISIBLE);
                                    score_status.setVisibility(View.GONE);
                                    wonAmountLL.setVisibility(View.VISIBLE);
                                    wonAmount.setText("₹" + jsonObject.getString("Win_amount") + " Won");
                                    score_status_completed.setText(jsonObject.getString("Winning_Status"));
                                }

                                /**
                                 *
                                 *  Check if over information is available in the API.
                                 *  If not exist than hide the scorecard section that shows the current over and batsmen & bowler.
                                 *
                                 **/
                                if (jsonObject.has("overinformation")) {
                                    JSONObject overinformation = jsonObject.getJSONObject("overinformation");
                                    if (overinformation.has("batsman1Name")) {
                                        bat1_name.setText(overinformation.getString("batsman1Name"));
                                        JSONObject batsman1 = overinformation.getJSONObject("strikebatsmen");
                                        bat1_score.setText(batsman1.getString("runs") + "(" + batsman1.getString("balls_faced") + ")");
                                        bat1_name.setVisibility(View.VISIBLE);
                                        bat1_score.setVisibility(View.VISIBLE);
                                    } else {
                                        bat1_name.setVisibility(View.INVISIBLE);
                                        bat1_score.setVisibility(View.INVISIBLE);
                                    }

                                    if (overinformation.has("batsman2Name")) {
                                        bat2_name.setText(overinformation.getString("batsman2Name"));
                                        JSONObject batsman1 = overinformation.getJSONObject("nonstrikebatsmen");
                                        bat2_score.setText(batsman1.getString("runs") + "(" + batsman1.getString("balls_faced") + ")");
                                        bat2_name.setVisibility(View.VISIBLE);
                                        bat2_score.setVisibility(View.VISIBLE);
                                    } else {
                                        bat2_name.setVisibility(View.INVISIBLE);
                                        bat2_score.setVisibility(View.INVISIBLE);
                                    }

                                    if (overinformation.has("bowlername")) {
                                        bowl_name.setText(overinformation.getString("bowlername"));
                                        JSONObject batsman1 = overinformation.getJSONObject("bowler");
                                        bowl_overs.setText(batsman1.getString("wickets") + "/" + batsman1.getString("runs_conceded") + "(" + batsman1.getString("overs") + ")");
                                        bowl_name.setVisibility(View.VISIBLE);
                                        bowl_overs.setVisibility(View.VISIBLE);
                                    } else {
                                        bowl_name.setVisibility(View.INVISIBLE);
                                        bowl_overs.setVisibility(View.INVISIBLE);
                                    }

                                    JSONArray overs = overinformation.getJSONArray("overs");
                                    ArrayList<Score> scores = new ArrayList<>();
                                    for (int i = 0; i < overs.length(); i++) {
                                        Score ob = new Score();
                                        JSONObject job = overs.getJSONObject(i);

                                        ob.setBall(job.getString("ball"));
                                        ob.setScore(job.getString("score"));
                                        ob.setBat_run(job.getInt("bat_run"));
                                        ob.setBye_run(job.getInt("bye_run"));
                                        ob.setLegbye_run(job.getInt("legbye_run"));
                                        ob.setNoball_run(job.getInt("noball_run"));
                                        ob.setWide_run(job.getInt("wide_run"));
                                        ob.setWicket(job.getBoolean("wicket"));

                                        scores.add(ob);
                                    }

                                    int lastBall = 0, runs = 0, wickets = 0;
                                    if (scores.size() > 0) {
                                        lastBall = Integer.parseInt(scores.get(scores.size() - 1).getBall());
                                        for (Score zz : scores) {
                                            runs += zz.getBat_run() + zz.getBye_run() + zz.getLegbye_run() + zz.getNoball_run() + zz.getWide_run();
                                            if (zz.isWicket())
                                                wickets++;
                                        }
                                    }

                                    /**
                                     *
                                     * CHeck if not total 6 balls bowled than add the remaining empty balls
                                     *
                                     * */
                                    if (lastBall != 6) {
                                        for (int i = 6; i > lastBall; i--) {
                                            Score ob = new Score();
                                            ob.setScore("");
                                            ob.setBall(String.valueOf(i));
                                            scores.add(ob);
                                        }
                                    }

                                    overData.setAdapter(new OversScoresAdapter(LiveChallengesActivity.this, scores));

                                } else currentPlayersLL.setVisibility(View.GONE);
                            } catch (Exception error) {
                                AppUtils.showLog(TAG, error.toString());
                                AppUtils.showRetryOption(LiveChallengesActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        getScorecard();
                                    }
                                });
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.toString());
                            if (error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                                session.LogOut();
                                AppUtils.customToast(LiveChallengesActivity.this, "Session timeout");
                                startActivity(new Intent(LiveChallengesActivity.this, LoginActivity.class));
                                finishAffinity();
                            } else
                                AppUtils.showRetryOption(LiveChallengesActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        getScorecard();
                                    }
                                });
                        }
                    }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    HashMap<String, String> header = new HashMap<>();
                    header.put("Authorization", session.getUserAuth());
                    AppUtils.showLog(TAG, header.toString());
                    return header;
                }
            };
            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));
            requestQueue.add(request);
        } catch (Exception e) {
            AppUtils.showLog(TAG, e.getMessage());
            AppUtils.showRetryOption(LiveChallengesActivity.this, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    getScorecard();
                }
            });
        }
    }
}