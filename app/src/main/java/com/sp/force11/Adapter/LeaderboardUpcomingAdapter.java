package com.sp.force11.Adapter;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.ChooseTeamActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.PreviewActivity;
import com.sp.force11.Pojo.LeaderboardGetSet;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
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

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;

public class LeaderboardUpcomingAdapter extends RecyclerView.Adapter<LeaderboardUpcomingAdapter.LeaderboardViewHolder>{

    Context context;
    ArrayList<LeaderboardGetSet> list;
    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    GlobalVariables gv;
    String TAG = LeaderboardUpcomingAdapter.class.getSimpleName();

    public LeaderboardUpcomingAdapter(Context context, ArrayList<LeaderboardGetSet> list) {
        this.context = context;
        this.list = list;

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LeaderboardViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.leaderboard_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int pos) {
        int position = holder.getAdapterPosition();
        if(!list.get(position).getImage().equals(""))
            Picasso.get().load(list.get(position).getImage()).into(holder.userImage);

        holder.teamName.setText(list.get(position).getTeam());
        holder.teamNumber.setText("T"+list.get(position).getTeamnumber());

        if(list.get(position).getTeam().equals(session.getTeamName())) {
            holder.switchTeam.setVisibility(View.VISIBLE);
        } else {
            holder.switchTeam.setVisibility(View.GONE);
        }

        holder.switchTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cd.isConnectingToInternet())
                    MyTeams(gv.getChallenge_id(), 1,list.get(position).getJoinleaugeid());
                else
                    AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            MyTeams(gv.getChallenge_id(), 1,list.get(position).getJoinleaugeid());
                        }
                    });
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(list.get(position).getTeam().equals(session.getTeamName())){
                   if(cd.isConnectingToInternet()){
                       ViewTeam(list.get(position).getJointeamid(),list.get(position).getTeamnumber());
                   } else
                       AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                           @Override
                           public void onClick(DialogInterface dialog, int which) {
                               ViewTeam(list.get(position).getJointeamid(),list.get(position).getTeamnumber());
                           }
                       });
                } else
                    AppUtils.showError(context,"You can view other user team only after the match is live");
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class LeaderboardViewHolder extends RecyclerView.ViewHolder {

        CircleImageView userImage;
        TextView teamName,teamNumber;
        ImageView switchTeam;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            userImage = itemView.findViewById(R.id.userImage);
            teamName = itemView.findViewById(R.id.teamName);
            teamNumber = itemView.findViewById(R.id.teamNumber);
            switchTeam = itemView.findViewById(R.id.switchTeam);
        }
    }

    void ViewTeam(String teamID, int teamNumber){
        progressDialog.show();
        String url = Constant.base_url+Constant.viewteam+"?matchkey="+gv.getMatch_key()+"&jointeamid="+teamID+"&teamnumber="+teamNumber;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try{
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG,response);

                            JSONObject jsonObject = new JSONObject(response);
                            JSONArray data = jsonObject.getJSONArray("data");
                            ArrayList<PlayersGetSet> list = new ArrayList<>();

                            for(int i=0; i<data.length(); i++){
                                JSONObject job = data.getJSONObject(i);
                                PlayersGetSet ob = new PlayersGetSet();

                                ob.setTeam(job.getString("team"));
                                ob.setPoints(job.getDouble("points"));
                                ob.setPosition_new(job.getString("role"));
                                ob.setRole(job.getString("role"));
                                ob.setCredit(job.getDouble("credit"));
                                ob.setP_id(job.getString("id"));
                                ob.setPlayerid(job.getString("id"));
                                ob.setName(job.getString("name"));
                                ob.setPlayingstatus(job.getInt("playingstatus"));
                                ob.setImage(job.getString("image"));
                                if(job.getInt("captain") == 1)
                                   ob.setCaptain(true);
                                else
                                   ob.setCaptain(false);
                                if(job.getInt("vicecaptain") == 1)
                                   ob.setVicecaptain(true);
                                else
                                   ob.setVicecaptain(false);
                                ob.setPoints(job.getDouble("points"));

                                list.add(ob);
                            }

                            JSONObject sport_category = jsonObject.getJSONObject("sport_category");
                            JSONArray player_positions = sport_category.getJSONArray("player_positions");

                            ArrayList<PlayerPosition> sportsData = new ArrayList();

                            for(int i = 0; i<player_positions.length(); i++){
                                PlayerPosition ob = new PlayerPosition();
                                JSONObject job = player_positions.getJSONObject(i);

                                ob.setCode(job.getString("code"));
                                ob.setId(job.getInt("id"));
                                ob.setSport_category_id(job.getInt("sport_category_id"));
                                ob.setName(job.getString("name"));
                                ob.setFull_name(job.getString("full_name"));
                                ob.setMin_players_per_team(job.getInt("min_players_per_team"));
                                ob.setMax_players_per_team(job.getInt("max_players_per_team"));

                                sportsData.add(ob);
                            }

                            context.startActivity(
                                    new Intent(context, PreviewActivity.class)
                                            .putParcelableArrayListExtra("selectedPlayers",list)
                                            .putParcelableArrayListExtra("player_position",sportsData)
                                            .putExtra("teamNumber",teamNumber)
                                            .putExtra("totalPlayers",sport_category.getInt("max_players"))
                                            .putExtra("maxCredit",sport_category.getInt("max_credits"))
                            );

                        } catch (Exception error){
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    ViewTeam(teamID, teamNumber);
                                }
                            });
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, error.getMessage());
                        AppUtils.showLog(TAG, error.toString());

                        if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                            AppUtils.customToast(context, "Session timeout...");
                            session.LogOut();
                            context.startActivity(new Intent(context, LoginActivity.class));
                            ((Activity)context).finishAffinity();
                        } else
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    ViewTeam(teamID, teamNumber);
                                }
                            });
                    }
                }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String , String> map = new HashMap<>();
                map.put("Authorization" , session.getUserAuth());
                AppUtils.showLog(TAG,"" + map);
                return map;
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS));
        requestQueue.add(request);
    }

    void MyTeams(String challenge_id, int max_teams, String leagueID) {
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<TeamsGetSet> call = apiInterface.getMyTeams(session.getUserAuth(), gv.getMatch_key(), challenge_id);
        call.enqueue(new Callback<TeamsGetSet>() {
            @Override
            public void onResponse(Call<TeamsGetSet> call, retrofit2.Response<TeamsGetSet> response) {
                progressDialog.dismiss();
                try {
                    if (response.code() == 200) {
                        ArrayList<TeamsGetSet> teamList = response.body().getData();
                        SportsData sportsData = response.body().getSport_category();

                        context.startActivity(
                                new Intent(context, ChooseTeamActivity.class)
                                        .putExtra("challenge_id", challenge_id)
                                        .putParcelableArrayListExtra("teams", teamList)
                                        .putExtra("sportsData", sportsData)
                                        .putExtra("maxTeams", max_teams)
                                        .putExtra("leagueID",leagueID)
                                        .putExtra("switchTeam",true)
                        );
                    } else if (response.code() == 401) {
                        AppUtils.customToast(context, "Session timeout...");
                        session.LogOut();
                        context.startActivity(new Intent(context, LoginActivity.class));
                        ((Activity) context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                MyTeams(challenge_id, max_teams, leagueID);
                            }
                        });
                    }
                } catch (Exception e) {
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            MyTeams(challenge_id, max_teams, leagueID);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<TeamsGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showLog(TAG, t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MyTeams(challenge_id, max_teams, leagueID);
                    }
                });
            }
        });
    }

}
