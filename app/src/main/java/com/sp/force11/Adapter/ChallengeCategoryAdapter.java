package com.sp.force11.Adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.ChallengeDetailsActivity;
import com.sp.force11.Activity.ChooseTeamActivity;
import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Activity.LoginActivity;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;

public class ChallengeCategoryAdapter extends RecyclerView.Adapter<ChallengeCategoryAdapter.CategoryViewHolder> {

    Context context;
    static ArrayList<ChallengesGetSet> list;
    private boolean isSorted = false; // Track whether the list is sorted
    private List<ChallengesGetSet> filteredList;

    String TAG = ChallengeCategoryAdapter.class.getSimpleName();

    GlobalVariables gv;
    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    RequestQueue requestQueue;

    int TYPE_CATEGORY = 0;
    int TYPE_CONTEST = 1;

    @Override
    public int getItemViewType(int position) {
        if (list.get(position).getType().equals("category"))
            return TYPE_CATEGORY;
        return TYPE_CONTEST;
    }

    public ChallengeCategoryAdapter(Context context, ArrayList<ChallengesGetSet> list) {
        this.context = context;
        this.list = list;

        gv = (GlobalVariables) context.getApplicationContext();
        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_CATEGORY)
            return new CategoryViewHolder_category(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.challenge_category, parent, false));
        else
            return new CategoryViewHolder_contest(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.challenge_single, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder_main, @SuppressLint("RecyclerView") int position) {


       /* if (holder_main.getItemViewType() == TYPE_CATEGORY) {  // Check if type is category or contest
            CategoryViewHolder_category holder = (CategoryViewHolder_category) holder_main;
            holder.title.setText(list.get(position).getCatname());
        } else {
            CategoryViewHolder_contest holder = (CategoryViewHolder_contest) holder_main;*/

        if (holder_main.getItemViewType() == TYPE_CATEGORY) { // Check if type is category
            CategoryViewHolder_category holder = (CategoryViewHolder_category) holder_main;

            // Check if the list is sorted or not
            if (isSorted) {
                holder.title.setVisibility(View.GONE);  // Hide the title when the list is sorted
            } else {
                holder.title.setVisibility(View.VISIBLE);  // Show the title when the list is not sorted
                holder.title.setText(list.get(position).getCatname());  // Set the category name
            }
        } else {
            // Existing logic for TYPE_CONTEST
            CategoryViewHolder_contest holder = (CategoryViewHolder_contest) holder_main;

            if (list.get(position).getDiscounted_price() == null) {
                holder.view_line.setVisibility(View.INVISIBLE);
                holder.discountedPrice.setVisibility(View.INVISIBLE);
            } else {
                holder.discountedPrice.setText(list.get(position).getDiscounted_price());
                holder.view_line.setVisibility(View.VISIBLE);
                holder.discountedPrice.setVisibility(View.VISIBLE);
            }
            if (list.get(position).getConfirmed_flexible() == 1) {
                holder.confirmedContest.setText("Flexible Peize Pool");
            } else if (list.get(position).getConfirmed_challenge() == 1) {
                holder.confirmedContest.setText("Guaranteed Prize Pool");
            } else if (list.get(position).getConfirmed_flexible() == 1 && list.get(position).getConfirmed_challenge() == 1) {
                holder.confirmedContest.setText("Guaranteed | Flexible Peize Pool");
            } else {
                holder.confirmedContest.setText("Prize Pool");
            }
            if (list.get(position).getIs_bonus() == 1) {  // Check if bonus amount is allowed
                holder.bonus.setText(list.get(position).getBonus_percentage() + "% Bonus");
                holder.bonus.setVisibility(View.VISIBLE);
            } else
                holder.bonus.setVisibility(View.GONE);

            if (list.get(position).getMulti_entry() == 0)  // Check if multi entry alowed
                holder.entries.setText("Single Entry");
            else
                holder.entries.setText(list.get(position).getTeam_limit() + " Entries");

            if (list.get(position).getMatchpricecards().size() > 0) {  // Check if price card exists, if yes than set the price card's first entry as first prize
                holder.firstprize.setText("₹" + AppUtils.StringifyNumber(list.get(position).getMatchpricecards().get(0).getPrice()));
            } else
                holder.firstprize.setText("₹" + AppUtils.StringifyNumber(list.get(position).getWin_amount()));

            if (list.get(position).getContest_type().equals("Amount")) {
                holder.teamEnteredPB.setMax(list.get(position).getMaximum_user());
                holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

                holder.teamsLeft.setText((list.get(position).getMaximum_user() - list.get(position).getJoinedusers()) + " Spots left");
                holder.totalTeams.setText("Total " + list.get(position).getMaximum_user() + " Spots");

                double winP = (list.get(position).getTotalwinners() * 100) / list.get(position).getMaximum_user();
                holder.percentageWinner.setText(winP + "% Winners");
            } else {
                holder.teamEnteredPB.setMax(list.get(position).getJoinedusers());
                holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

                holder.teamsLeft.setText(list.get(position).getJoinedusers() + " Spots joined");
                holder.totalTeams.setText("Unlimited Spots");

                holder.percentageWinner.setText(list.get(position).getWinning_percentage() + "% Winners");
            }

            if (list.get(position).isIsselected()) {  // Check if user can join , if no than change entry fee button to invite button
                holder.entryFee.setText("Invite");
            } else {
                holder.entryFee.setText("₹" + AppUtils.StringifyNumber(list.get(position).getEntryfee()));
            }

            if (list.get(position).getWin_amount().equals("0")) {
                holder.prizeAmount.setText("Net Practice");
            } else
                holder.prizeAmount.setText("₹" + AppUtils.StringifyNumber(list.get(position).getWin_amount()));

            AppUtils.showLog(TAG, String.valueOf(list.get(position).getTotalwinners()));
            AppUtils.showLog(TAG, String.valueOf(list.get(position).getMaximum_user()));

            holder.entryFee.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (list.get(position).isIsselected()) {
                        String shareBody = Constant.contestShareMessage
                                .replace("%TeamName%", session.getTeamName())
                                .replace("%Team1%", gv.getTeam1_name())
                                .replace("%Team2%", gv.getTeam2_name())
                                .replace("%AppName%", context.getString(R.string.app_name))
                                .replace("%inviteCode%", list.get(position).getRefercode());

                        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                        sharingIntent.setType("text/plain");

                        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                        context.startActivity(Intent.createChooser(sharingIntent, "Share via"));
                    } else {
                        if (cd.isConnectingToInternet())
                            MyTeams(list.get(position).getMatchchallengeid(), Integer.parseInt(list.get(position).getTeam_limit()));
                        else
                            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                                @Override
                                public void onActionTapped(@NonNull Flashbar flashbar) {
                                    MyTeams(list.get(position).getMatchchallengeid(), Integer.parseInt(list.get(position).getTeam_limit()));
                                }
                            });
                    }
                }
            });

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    gv.setChallenge_id(list.get(position).getMatchchallengeid());
                    context.startActivity(
                            new Intent(context, ChallengeDetailsActivity.class)
                                    .putExtra("datum", list.get(position))
                    );
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }


    class CategoryViewHolder extends RecyclerView.ViewHolder {

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    class CategoryViewHolder_contest extends CategoryViewHolder {

        TextView prizeAmount, bonus, entryFee, teamsLeft, totalTeams, firstprize, percentageWinner, confirmed, entries, confirmedContest, discountedPrice;
        ProgressBar teamEnteredPB;

        View view_line;


        public CategoryViewHolder_contest(@NonNull View v) {
            super(v);

            prizeAmount = v.findViewById(R.id.prizeAmount);
            bonus = v.findViewById(R.id.bonus);
            entryFee = v.findViewById(R.id.entryFee);
            teamsLeft = v.findViewById(R.id.teamsLeft);
            totalTeams = v.findViewById(R.id.totalTeams);
            firstprize = v.findViewById(R.id.firstprize);
            percentageWinner = v.findViewById(R.id.percentageWinner);
            teamEnteredPB = v.findViewById(R.id.teamEnteredPB);
            confirmed = v.findViewById(R.id.confirmed);
            entries = v.findViewById(R.id.entries);
            confirmedContest = v.findViewById(R.id.confirmedContest);
            discountedPrice = v.findViewById(R.id.real_fee);
            view_line = v.findViewById(R.id.view_line);
        }
    }

    class CategoryViewHolder_category extends CategoryViewHolder {

        TextView title;

        public CategoryViewHolder_category(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);

        }
    }

    /**
     * APi to get all teams using challenge id
     */
    void MyTeams(String challenge_id, int max_teams) {
        String TAG = "ChallengeAdapter";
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

                        int count = 0, joined = 0;
                        String teamid = "";
                        for (TeamsGetSet zz : teamList) {
                            if (!zz.isSelected()) {
                                count++;
                                teamid = zz.getJointeamid();
                            } else
                                joined++;
                        }
                        int canJoin = max_teams - joined;

                        AppUtils.showLog(TAG, "Max Teams : " + max_teams);
                        AppUtils.showLog(TAG, "joined : " + joined);
                        AppUtils.showLog(TAG, "Can Join : " + canJoin);


                        if (count == 0) {
                            context.startActivity(
                                    new Intent(context, CreateTeamActivity.class)
                                            .putExtra("teamNumber", teamList.size() + 1)
                                            .putExtra("challenge_id", challenge_id)
                            );
                        } else if (count == 1) {
                            CommonFunctions.CheckBalance(
                                    context,
                                    challenge_id,
                                    teamid,
                                    requestQueue,
                                    session,
                                    TAG,
                                    false
                            );
                        } else {
                            context.startActivity(
                                    new Intent(context, ChooseTeamActivity.class)
                                            .putExtra("challenge_id", challenge_id)
                                            .putParcelableArrayListExtra("teams", teamList)
                                            .putExtra("sportsData", sportsData)
                                            .putExtra("maxTeams", canJoin)
                            );
                        }

                    } else if (response.code() == 401) {
                        AppUtils.customToast(context, "Session timeout...");
                        session.LogOut();
                        context.startActivity(new Intent(context, LoginActivity.class));
                        ((Activity) context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                MyTeams(challenge_id, max_teams);
                            }
                        });
                    }
                } catch (Exception e) {
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            MyTeams(challenge_id, max_teams);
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
                        MyTeams(challenge_id, max_teams);
                    }
                });
            }
        });
    }


    @SuppressLint("NotifyDataSetChanged")
    public void toggleSortByWinAmount() {
        if (list == null || list.isEmpty()) return;

        if (isSorted) {
            // If the list is already sorted, reverse the order (descending order)
            Collections.reverse(list);
            isSorted = true;
        } else {
            // If the list is not sorted, sort it by win amount
            Collections.sort(list, new Comparator<ChallengesGetSet>() {
                @Override
                public int compare(ChallengesGetSet o1, ChallengesGetSet o2) {
                    String winAmount1 = o1.getWin_amount() != null ? o1.getWin_amount() : "0";
                    String winAmount2 = o2.getWin_amount() != null ? o2.getWin_amount() : "0";

                    try {
                        return Integer.compare(Integer.parseInt(winAmount1), Integer.parseInt(winAmount2));
                    } catch (NumberFormatException e) {
                        Log.e("ChallengeAdapter", "Invalid winAmount format", e);
                        return 0;
                    }
                }
            });
            isSorted = true;
        }

        // Notify that the data has changed and update the view
        notifyDataSetChanged();
    }

    // Inside toggleSortByEntryFee()
    @SuppressLint("NotifyDataSetChanged")
    public void toggleSortByEntryFee() {


        if (list == null || list.isEmpty()) return;

        if (isSorted) {
            // If the list is already sorted, reverse the order (or you can implement your own "unsorting" logic)
            Collections.reverse(list);  // Example: reverse to simulate "unsorting"
            isSorted = true;
        } else {

            // If the list is not sorted, sort it by entry fee
            Collections.sort(list, new Comparator<ChallengesGetSet>() {
                @Override
                public int compare(ChallengesGetSet o1, ChallengesGetSet o2) {
                    String entryFee1 = o1.getEntryfee() != null ? o1.getEntryfee() : "0";
                    String entryFee2 = o2.getEntryfee() != null ? o2.getEntryfee() : "0";

                    try {
                        return Integer.compare(Integer.parseInt(entryFee1), Integer.parseInt(entryFee2));
                    } catch (NumberFormatException e) {
                        Log.e("ChallengeAdapter", "Invalid entryFee format", e);
                        return 0;
                    }
                }
            });
            isSorted = true;
        }

        // Notify that the data has changed and update the view
        notifyDataSetChanged();
    }


    @SuppressLint("NotifyDataSetChanged")
    public void toggleSortByWinnerPercentage() {
        if (list == null || list.isEmpty()) return;

        if (isSorted) {
            // Reverse the list if already sorted
            Collections.reverse(list);
            isSorted = true; // Set to false when reversing
        } else {
            // Sort the list by winner percentage in ascending order
            Collections.sort(list, new Comparator<ChallengesGetSet>() {
                @Override
                public int compare(ChallengesGetSet o1, ChallengesGetSet o2) {
                    Double winnerPercentage1 = o1.getWinning_percentage();
                    Double winnerPercentage2 = o2.getWinning_percentage();

                    // Handle null values by treating them as 0.0
                    if (winnerPercentage1 == null) winnerPercentage1 = 0.0;
                    if (winnerPercentage2 == null) winnerPercentage2 = 0.0;

                    return Double.compare(winnerPercentage1, winnerPercentage2);
                }
            });
            isSorted = true; // Set to true when sorted
        }

        // Notify that the data has changed
        notifyDataSetChanged();
    }


    @SuppressLint("NotifyDataSetChanged")
    public void toggleSortByMaximumUser() {
        if (list == null || list.isEmpty()) return;

        if (isSorted) {
            // Reverse the list if already sorted
            Collections.reverse(list);
            isSorted = true;
        } else {
            // Sort the list by maximum user
            Collections.sort(list, new Comparator<ChallengesGetSet>() {
                @Override
                public int compare(ChallengesGetSet o1, ChallengesGetSet o2) {
                    Integer maxUser1 = o1.getMaximum_user();
                    Integer maxUser2 = o2.getMaximum_user();

                    // Handle null values by treating them as 0
                    if (maxUser1 == null) maxUser1 = 0;
                    if (maxUser2 == null) maxUser2 = 0;

                    return Integer.compare(maxUser1, maxUser2);
                }
            });
            isSorted = true;
        }

        // Notify that the data has changed
        notifyDataSetChanged();
    }



}
