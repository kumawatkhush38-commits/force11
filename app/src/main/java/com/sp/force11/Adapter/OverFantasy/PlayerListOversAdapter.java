package com.sp.force11.Adapter.OverFantasy;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.sp.force11.Activity.OverFantasy.CreateOversTeamActivity;
import com.sp.force11.Activity.PLayerDetailsActivity;
import com.sp.force11.Pojo.PlayerCounters_adapter;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

import de.hdodenhof.circleimageview.CircleImageView;

public class PlayerListOversAdapter extends BaseAdapter {

    Context context;
    ArrayList<PlayersGetSet> list, list1;
    int maxPlayers, MaxCredits;
    SportsData sportCategory;
    UserSessionManager session;
    GlobalVariables gv;

    ArrayList<PlayerPosition> player_position;

    public PlayerListOversAdapter(Context context, ArrayList<PlayersGetSet> list, ArrayList<PlayersGetSet> list1,
                                  int maxPlayers, ArrayList<PlayerPosition> player_position, int MaxCredits, SportsData sportCategory) {
        this.context = context;
        this.list = list;
        this.list1 = list1;
        this.maxPlayers = maxPlayers;
        this.MaxCredits = MaxCredits;
        this.sportCategory = sportCategory;

        this.player_position = player_position;
        session = new UserSessionManager(context);
        gv = (GlobalVariables) context.getApplicationContext();
    }

    @Override
    public int getCount() {
        return list1.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View convertView, ViewGroup parent) {
        View v;

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        v = inflater.inflate(R.layout.player_list, null);

        CircleImageView playerImage;
        TextView teamName, playerName, selectedBy, lastMatch, point, credit ;
        ImageView select;
        LinearLayout mainLayout;


        playerImage = v.findViewById(R.id.playerImage);
        teamName = v.findViewById(R.id.teamName);
        playerName = v.findViewById(R.id.playerName);
        selectedBy = v.findViewById(R.id.selectedBy);
        lastMatch = v.findViewById(R.id.lastMatch);
        point = v.findViewById(R.id.point);
        credit = v.findViewById(R.id.credit);
        select = v.findViewById(R.id.select);
        mainLayout = v.findViewById(R.id.mainLayout);

        if (list1.get(i).getImage() != null && !list1.get(i).getImage().equals(""))
            Picasso.get().load(list1.get(i).getImage()).into(playerImage);

        teamName.setText(list1.get(i).getTeam_short_name());
        playerName.setText(list1.get(i).getName());
        selectedBy.setText("Sel by " + list1.get(i).getPlayer_selection_percentage() + " %");
        point.setText("" + list1.get(i).getPoints());
        credit.setText("" + list1.get(i).getCredit());

        if (list.get(i).getPlayingstatus() == 1) {
            lastMatch.setText("Announced");
        } else if (list.get(i).getPlayingstatus() == 0) {
            lastMatch.setText("unannounced");
        } else {
            lastMatch.setText("");
        }

        /* Set team background and their text color */
        if (list1.get(i).getTeam().equals("team1")) {
            if (!gv.getTeam1Color().equals("")) {
                teamName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                playerImage.setBorderColor(Color.parseColor(gv.getTeam1Color()));

                if (ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                    teamName.setTextColor(context.getResources().getColor(R.color.white));
                else
                    teamName.setTextColor(context.getResources().getColor(R.color.text_color));
            }
        } else {
            if (!gv.getTeam2Color().equals("")) {
                teamName.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                playerImage.setBorderColor(Color.parseColor(gv.getTeam2Color()));

                if (ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                    teamName.setTextColor(context.getResources().getColor(R.color.white));
                else
                    teamName.setTextColor(context.getResources().getColor(R.color.text_color));
            }
        }

        playerImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int playing_status = list.get(i).getPlayingstatus();
                context.startActivity(
                        new Intent(context, PLayerDetailsActivity.class)
                                .putExtra("playerId", list1.get(i).getPlayerid())
                                .putExtra("categoryName", sportCategory.getCategory())
                                .putExtra("playingStatus", playing_status)
                );
            }
        });

        // If player is selected than show button to deselect & vice versa
        if (list1.get(i).isSelected()) {
            mainLayout.setBackground(new ColorDrawable(context.getColor(R.color.color_d_dark)));
            select.setImageResource(R.drawable.ic_minus_circle);
        } else {
            mainLayout.setBackground(new ColorDrawable(context.getColor(R.color.black_bg)));
            select.setImageResource(R.drawable.ic_add_circle);

            if (canPlayerBeEnabled(i)) {
                mainLayout.setForeground(null);
                mainLayout.setEnabled(true);
            } else {
                mainLayout.setForeground(new ColorDrawable(context.getColor(R.color.disable_color)));
                mainLayout.setEnabled(false);
            }
        }

        int totalCount = 0, team1Count = 0, team2Count = 0, creditUsed = 0;
        ArrayList<PlayerCounters_adapter> counter = new ArrayList<>();

        // Loop to set count for every type.
        for (PlayerPosition zz : player_position) {
            PlayerCounters_adapter ob = new PlayerCounters_adapter();
            ob.setCount(0);
            ob.setKey(zz.getCode());
            ob.setName(zz.getName());
            counter.add(ob);
        }

        for (PlayersGetSet zz : list) {
            if (zz.isSelected()) {
                totalCount++;
                creditUsed += zz.getCredit();
                if (zz.getTeam().equals("team1"))
                    team1Count++;
                else
                    team2Count++;

                for (int k = 0; k < counter.size(); k++) {
                    if (zz.getRole().equals(counter.get(k).getKey()))
                        counter.get(k).setCount(counter.get(k).getCount() + 1);
                }
            }
        }

        for (int j = 0; j < player_position.size(); j++) {
            CreateOversTeamActivity.tab_layout.getTabAt(j).setText(counter.get(j).getName() + " (" + counter.get(j).getCount() + ")");
        }

        // Show progress for each selection
        CreateOversTeamActivity.counterll.removeAllViews();
        for (int k = 0; k < maxPlayers; k++) {
            RelativeLayout ll = new RelativeLayout(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            params.weight = 1.0f;
            params.setMargins(pxFromDp(3.0f, context), 0, pxFromDp(3.0f, context), 0);
            params.gravity = Gravity.CENTER;
            ll.setLayoutParams(params);
            ImageView im = new ImageView(context);
            LinearLayout.LayoutParams params_imageView = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            im.setLayoutParams(params_imageView);

            if (k == 0) {
                if (k < totalCount)
                    im.setImageDrawable(context.getDrawable(R.drawable.star_selected_left));
                else
                    im.setImageDrawable(context.getDrawable(R.drawable.star_deselcted_left));
            } else if (k == (maxPlayers - 1)) {
                if (k < totalCount)
                    im.setImageDrawable(context.getDrawable(R.drawable.star_selected_right));
                else
                    im.setImageDrawable(context.getDrawable(R.drawable.star_deselcted_right));
            } else {
                if (k < totalCount)
                    im.setImageDrawable(context.getDrawable(R.drawable.star_selected));
                else
                    im.setImageDrawable(context.getDrawable(R.drawable.star_deselcted));
            }
            ll.addView(im);

            TextView tv = new TextView(context);
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
            lp1.gravity = Gravity.CENTER;
            tv.setLayoutParams(lp1);
            tv.setText(String.valueOf(k + 1));
            tv.setTextSize(11);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(context.getResources().getColor(R.color.black));
            if (k <= totalCount - 1)
                ll.addView(tv);

            CreateOversTeamActivity.counterll.addView(ll);
        }

        CreateOversTeamActivity.leftPlayers.setText(String.valueOf(totalCount));
        CreateOversTeamActivity.leftAmount.setText(String.valueOf(MaxCredits - creditUsed));

        if (totalCount == maxPlayers) {
            CreateOversTeamActivity.btnContinue.setBackgroundTintList(null);
            CreateOversTeamActivity.btnContinue.setEnabled(true);
            CreateOversTeamActivity.btnContinue.setTextColor(context.getColor(R.color.white));
        } else {
            CreateOversTeamActivity.btnContinue.setTextColor(context.getColor(R.color.black));
            CreateOversTeamActivity.btnContinue.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.colorAccent_disabled)));
            CreateOversTeamActivity.btnContinue.setEnabled(false);
        }

        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (list1.get(i).isSelected())
                    list1.get(i).setSelected(false);
                else {
                    if (canPlayerBeSelected(i))
                        list1.get(i).setSelected(true);
                    else
                        list1.get(i).setSelected(false);
                }
                notifyDataSetChanged();
            }
        });

        return v;
    }

    boolean canPlayerBeEnabled(int pos) {  // pos is position
        int totalCount = 0, team1Count = 0, team2Count = 0, creditUsed = 0;

        for (PlayersGetSet zz : list) {
            if (zz.isSelected()) {
                totalCount++;
                creditUsed += zz.getCredit();
                if (zz.getTeam().equals("team1"))
                    team1Count++;
                else
                    team2Count++;
            }
        }

        int list1_size = 0;
        for (PlayersGetSet zz : list1) {
            if (zz.isSelected())
                list1_size++;
        }

        int playersToBeSelected = maxPlayers - totalCount;
        //Check for maximum players
        if (playersToBeSelected == 0) {
            return false;
        }
        //check for credit left
        if (MaxCredits - creditUsed < list1.get(pos).getCredit()) {
            return false;
        }

        int minPlayersToBeSelected = 0;
        HashMap<String, Integer> positionsToBeSelected = new HashMap<>();

        for (int i = 0; i < sportCategory.getPlayer_positions().size(); i++) {
            String position = sportCategory.getPlayer_positions().get(i).getCode();
            //if maximum allowed players in a position has been selected
            //then mark all other players of this position as unselectable
            if (list1_size == sportCategory.getPlayer_positions().get(i).getMax_players_per_team()) {
                if (list1.get(i).getRole().equals(position)) {
                    return false;
                }
            }

            int list2_size = 0;
            for (PlayersGetSet zz : list) {
                if (zz.isSelected() && zz.getRole().equals(position))
                    list2_size++;
            }

            //if any position is yet to meet minimum players crietria then add the remaining slots
            //to be filled as minPlayersToBeSelected
            if (list2_size < sportCategory.getPlayer_positions().get(i).getMin_players_per_team()) {
                int diff = sportCategory.getPlayer_positions().get(i).getMin_players_per_team() - list2_size;
                positionsToBeSelected.put(player_position.get(i).getCode(), diff);
                minPlayersToBeSelected += diff;
            }
        }

        //adding one player in any position will lead to other positions being unfilled
        if (playersToBeSelected <= minPlayersToBeSelected) {
            if (!positionsToBeSelected.containsKey(list1.get(pos).getRole())) {
                return false;
            }
        }
        //check for min players per teams
        int maxPlayersPerTeam = sportCategory.getMax_players() - sportCategory.getMin_players_per_team();
        if (team1Count == maxPlayersPerTeam) {
            if (list1.get(pos).getTeam().equals("team1")) {
                return false;
            }
        } else if (team2Count == maxPlayersPerTeam) {
            if (list1.get(pos).getTeam().equals("team2")) {
                return false;
            }
        }

        return true;
    }


    /**
     * Check if player can be selected in team. depending on the condition set from backend
     */
    private boolean canPlayerBeSelected(int pos) {  // pos is position
        int totalCount = 0, team1Count = 0, team2Count = 0, creditUsed = 0;
        ArrayList<PlayerCounters_adapter> counter = new ArrayList<>();

        /* set players type */
        for (PlayerPosition zz : player_position) {
            PlayerCounters_adapter ob = new PlayerCounters_adapter();

            ob.setCount(0);
            ob.setKey(zz.getCode());
            ob.setName(zz.getName());
            ob.setMin(zz.getMin_players_per_team());
            ob.setMax(zz.getMax_players_per_team());

            counter.add(ob);
        }

        // Check Counts
        for (PlayersGetSet zz : list) {
            if (zz.isSelected()) {
                totalCount++;
                creditUsed += zz.getCredit();
                if (zz.getTeam().equals("team1"))
                    team1Count++;
                else
                    team2Count++;

                for (int k = 0; k < counter.size(); k++) {
                    if (zz.getRole().equals(counter.get(k).getKey()))
                        counter.get(k).setCount(counter.get(k).getCount() + 1);
                }
            }
        }

        int list1_size = 0;
        for (PlayersGetSet zz : list1) {
            if (zz.isSelected())
                list1_size++;
        }

        int playersToBeSelected = maxPlayers - totalCount;
        //Check for maximum players
        if (playersToBeSelected == 0) {
            AppUtils.customToast(context, "Maximum players limit reached");
            return false;
        }
        //check for credit left
        if (MaxCredits - creditUsed < list1.get(pos).getCredit()) {
            AppUtils.customToast(context, "No Credit Left!!");
            return false;
        }

        int minPlayersToBeSelected = 0;
        HashMap<String, Integer> positionsToBeSelected = new HashMap<>();

        for (int i = 0; i < sportCategory.getPlayer_positions().size(); i++) {
            String position = sportCategory.getPlayer_positions().get(i).getCode();
            //if maximum allowed players in a position has been selected
            //then mark all other players of this position as unselectable
            if (list1_size == sportCategory.getPlayer_positions().get(i).getMax_players_per_team()) {
                if (list1.get(i).getRole().equals(position)) {
                    AppUtils.customToast(context, "You can't select more than "
                            + sportCategory.getPlayer_positions().get(i).getMax_players_per_team() + " "
                            + sportCategory.getPlayer_positions().get(i).getFull_name()
                    );
                    return false;
                }
            }

            int list2_size = 0;
            for (PlayersGetSet zz : list) {
                if (zz.isSelected() && zz.getRole().equals(position))
                    list2_size++;
            }

            //if any position is yet to meet minimum players crietria then add the remaining slots
            //to be filled as minPlayersToBeSelected
            if (list2_size < sportCategory.getPlayer_positions().get(i).getMin_players_per_team()) {
                int diff = sportCategory.getPlayer_positions().get(i).getMin_players_per_team() - list2_size;
                positionsToBeSelected.put(player_position.get(i).getCode(), diff);
                minPlayersToBeSelected += diff;
            }
        }

        //adding one player in any position will lead to other positions being unfilled
        if (playersToBeSelected <= minPlayersToBeSelected) {
            if (!positionsToBeSelected.containsKey(list1.get(pos).getRole())) {
                AppUtils.customToast(context, "Please select minimum " + positionsToBeSelected.entrySet().iterator().next().getValue() + " " + positionsToBeSelected.entrySet().iterator().next().getKey() + " first");
                return false;
            }
        }
        //check for min players per teams
        int maxPlayersPerTeam = sportCategory.getMax_players() - sportCategory.getMin_players_per_team();
        if (team1Count == maxPlayersPerTeam) {
            if (list1.get(pos).getTeam().equals("team1")) {
                AppUtils.customToast(context, "You can select maximum " + maxPlayersPerTeam + " players from a team");
                return false;
            }
        } else if (team2Count == maxPlayersPerTeam) {
            if (list1.get(pos).getTeam().equals("team2")) {
                AppUtils.customToast(context, "You can select maximum " + maxPlayersPerTeam + " players from a team");
                return false;
            }
        }
        return true;
    }

    public static int pxFromDp(final float dp, final Context context) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }

}
