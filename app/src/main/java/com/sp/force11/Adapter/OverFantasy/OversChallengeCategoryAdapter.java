package com.sp.force11.Adapter.OverFantasy;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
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
import com.sp.force11.Activity.OverFantasy.ChallengeOversDetailsActivity;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.Overs.Questions;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

public class OversChallengeCategoryAdapter extends RecyclerView.Adapter<OversChallengeCategoryAdapter.CategoryViewHolder> {

    Context context;
    ArrayList<ChallengesGetSet> list;
    ArrayList<Questions> questions_list;

    GlobalVariables gv;
    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    String TAG = OversChallengeCategoryAdapter.class.getSimpleName();

    int TYPE_CATEGORY = 0;
    int TYPE_CONTEST = 1;

    @Override
    public int getItemViewType(int position) {
        if (list.get(position).getType().equals("category"))
            return TYPE_CATEGORY;
        return TYPE_CONTEST;
    }

    public OversChallengeCategoryAdapter(Context context, ArrayList<ChallengesGetSet> list, ArrayList<Questions> questions_list) {
        this.context = context;
        this.list = list;
        this.questions_list = questions_list;

        gv = (GlobalVariables) context.getApplicationContext();
        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_CATEGORY) // if of type category than show view of category
            return new CategoryViewHolder_category(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.challenge_category, parent, false));
        else // if of type contest than show view of contest
            return new CategoryViewHolder_contest(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.challenge_single, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder_main, int position) {
        if (holder_main.getItemViewType() == TYPE_CATEGORY) {// if of type category than show title of category
            CategoryViewHolder_category holder = (CategoryViewHolder_category) holder_main;
            holder.title.setText(list.get(position).getCatname());
        } else {
            CategoryViewHolder_contest holder = (CategoryViewHolder_contest) holder_main;
            if (list.get(position).getIs_bonus() == 1) {  // check if bonus is allowed
                holder.bonus.setText(list.get(position).getBonus_percentage() + "% Bonus");
                holder.bonus.setVisibility(View.VISIBLE);
            } else
                holder.bonus.setVisibility(View.GONE);

            if (list.get(position).getMulti_entry() == 0)  // CHeck if multiple entries allowed
                holder.entries.setText("Single Entry");
            else
                holder.entries.setText(list.get(position).getTeam_limit() + " Entries");

            if (list.get(position).getMatchpricecards().size() > 0) {// If price card exists than, price cards 1st prize/ price
                holder.firstprize.setText("₹" + AppUtils.StringifyNumber(list.get(position).getMatchpricecards().get(0).getPrice()));
            } else
                holder.firstprize.setText("₹" + AppUtils.StringifyNumber(list.get(position).getWin_amount()));

            if (list.get(position).getContest_type().equals("Amount")) {
                holder.teamEnteredPB.setMax(list.get(position).getMaximum_user());
                holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

                holder.teamsLeft.setText((list.get(position).getMaximum_user() - list.get(position).getJoinedusers()) + " Spots left");
                holder.totalTeams.setText("Total " + list.get(position).getMaximum_user() + " Spots");
            } else {
                holder.teamEnteredPB.setMax(list.get(position).getJoinedusers());
                holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

                holder.teamsLeft.setText(list.get(position).getJoinedusers() + " Spots joined");
                holder.totalTeams.setText("Unlimited Spots");
            }

            if (list.get(position).isIsselected()) {  // CHeck if user can join more contest if not than change entry fee to invite button
                holder.entryFee.setText("Invite");
            } else {
                holder.entryFee.setText("₹" + AppUtils.StringifyNumber(list.get(position).getEntryfee()));
            }

            if (list.get(position).getWin_amount().equals("0")) {
                holder.prizeAmount.setText("Net Practice");
            } else
                holder.prizeAmount.setText("₹" + AppUtils.StringifyNumber(list.get(position).getWin_amount()));

            holder.entryFee.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (list.get(position).isIsselected()) {  // If invite button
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
                    } else {  // if join contest button
                        if (cd.isConnectingToInternet()) {
                            gv.setChallenge_id(list.get(position).getMatchOverContestid());
                            CommonFunctions.CheckBalance_overFantasy(context,list.get(position).getMatchOverContestid(),questions_list,TAG);
                        } else
                            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                                @Override
                                public void onActionTapped(@NonNull Flashbar flashbar) {
                                    gv.setChallenge_id(list.get(position).getMatchOverContestid());
                                    CommonFunctions.CheckBalance_overFantasy(context,list.get(position).getMatchOverContestid(),questions_list,TAG);
                                }
                            });
                    }
                }
            });

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    gv.setChallenge_id(list.get(position).getMatchOverContestid());
                    context.startActivity(
                            new Intent(context, ChallengeOversDetailsActivity.class)
                                    .putExtra("datum", list.get(position))
                                    .putParcelableArrayListExtra("questions",questions_list)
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

        TextView prizeAmount, bonus, entryFee, teamsLeft, totalTeams, firstprize, percentageWinner, confirmed, entries;
        ProgressBar teamEnteredPB;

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
        }
    }

    class CategoryViewHolder_category extends CategoryViewHolder {

        TextView title;

        public CategoryViewHolder_category(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
        }
    }
}
