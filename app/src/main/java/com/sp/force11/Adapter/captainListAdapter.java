package com.sp.force11.Adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.sp.force11.Activity.CaptainActivity;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.GlobalVariables;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class captainListAdapter extends BaseAdapter {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_PLAYER = 1;

    Context context;
    ArrayList<Object> list; // Use Object to hold both Player and String for headers
    ArrayList<PlayersGetSet> list1;
    String category, homeTeamName;
    Button btnContinue;
    GlobalVariables gv;

    public captainListAdapter(Context context, ArrayList<PlayersGetSet> list, ArrayList<PlayersGetSet> list1, String category, String homeTeamName) {
        this.context = context;
        this.list = new ArrayList<>();
        this.list1 = list1;
        this.category = category;
        this.homeTeamName = homeTeamName;

        gv = (GlobalVariables) context.getApplicationContext();
        filterAndSortPlayers(list);
    }

    private void filterAndSortPlayers(ArrayList<PlayersGetSet> players) {
        // Clear existing list
        list.clear();

        // Add headers and players based on their roles
        addPlayersToList("Keepers", players, "keeper");
        addPlayersToList("Batsmen", players, "batsman");
        addPlayersToList("All-Rounders", players, "allrounder");
        addPlayersToList("Bowlers", players, "bowler");

    }

    private void addPlayersToList(String header, ArrayList<PlayersGetSet> players, String role) {
        list.add(header); // Add the header
        for (PlayersGetSet player : players) {
            if (player.getRole().equals(role)) {
                list.add(player); // Add player if they match the role
            }
        }
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View v;

        if (getItemViewType(i) == TYPE_HEADER) {
            v = inflater.inflate(R.layout.captain_list_header_text, viewGroup, false);
            TextView header = v.findViewById(R.id.header_text);
            header.setText((String) list.get(i));
        } else {
            v = inflater.inflate(R.layout.captain_list, null);

            // Initialize views
            TextView c, vc, playerName, team, points, captainPercentage, vicecaptainPercentage, lastMatch, playerRole;
            CircleImageView playerImage;

            c = v.findViewById(R.id.captain);
            vc = v.findViewById(R.id.vicecaptain);
            playerImage = v.findViewById(R.id.playerImage);
            playerName = v.findViewById(R.id.playerName);
            team = v.findViewById(R.id.teamName);
            points = v.findViewById(R.id.points);
            captainPercentage = v.findViewById(R.id.captainPercentage);
            vicecaptainPercentage = v.findViewById(R.id.vicecaptainPercentage);
            lastMatch = v.findViewById(R.id.lastMatch);
            playerRole = v.findViewById(R.id.tv_role); // New TextView for displaying the role

            btnContinue = ((Activity) context).findViewById(R.id.btnContinue);

            // Get player
            PlayersGetSet player = (PlayersGetSet) list.get(i);
            playerName.setText(player.getName());
            points.setText(player.getPosition_new() + " | " + player.getPoints() + " Points");

            // Set the player role in the new TextView
            playerRole.setText(player.getRole()); // Show the player's role

            // Check team and set their background color and text color
            if (player.getTeam().equals("team1")) {
                team.setText(gv.getTeam1_name());
                team.setText(gv.getTeam1_name());
                if(!gv.getTeam1Color().equals("")) {
                    team.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                    playerImage.setBorderColor(Color.parseColor(gv.getTeam1Color()));

                    if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                        team.setTextColor(context.getResources().getColor(R.color.white));
                    else
                        team.setTextColor(context.getResources().getColor(R.color.text_color));
                }
            } else {
                team.setText(gv.getTeam2_name());
                if(!gv.getTeam2Color().equals("")) {
                    team.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                    playerImage.setBorderColor(Color.parseColor(gv.getTeam2Color()));

                    if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                        team.setTextColor(context.getResources().getColor(R.color.white));
                    else
                        team.setTextColor(context.getResources().getColor(R.color.text_color));
                }
            }

            captainPercentage.setText(player.getCaptain_selection_percentage() + "%");
            vicecaptainPercentage.setText(player.getVice_captain_selection_percentage() + "%");
            if (player.getPlayingstatus() == 1) {
                lastMatch.setText("Announced");
                lastMatch.setTextColor(ContextCompat.getColor(context, R.color.green));
            } else if (player.getPlayingstatus() == 0) {
                lastMatch.setText("Unannounced");
                lastMatch.setTextColor(ContextCompat.getColor(context, R.color.red));
            } else {
                lastMatch.setText("");
            }

            if (player.getImage() != null && !player.getImage().equals("")) {
                Picasso.get().load(player.getImage()).into(playerImage);
            }

            // Handle captain/vice-captain selection logic
            boolean isCaptain = false;
            boolean isViceCaptain = false;
            for (PlayersGetSet zz : list1) {
                if (zz.isCaptain() && zz.getP_id().equals(player.getP_id())) {
                    isCaptain = true;
                }
                if (zz.isVicecaptain() && zz.getP_id().equals(player.getP_id())) {
                    isViceCaptain = true;
                }
            }
            c.setText(isCaptain ? "C" : "C");
            c.setBackgroundResource(isCaptain ? R.drawable.captain_selected : R.drawable.captain_deselected);
            c.setTextColor(isCaptain ? context.getColor(R.color.white) : context.getColor(R.color.black));
            vc.setText(isViceCaptain ? "VC" : "VC");
            vc.setBackgroundResource(isViceCaptain ? R.drawable.captain_selected : R.drawable.captain_deselected);
            vc.setTextColor(isViceCaptain ? context.getColor(R.color.white) : context.getColor(R.color.black));

            c.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    for (PlayersGetSet playerToReset : list1) {
                        // Deselect all as captain
                        playerToReset.setCaptain(false);
                    }
                    // Select the clicked player as captain
                    player.setCaptain(true);
                    player.setVicecaptain(false);
                    CaptainActivity.adapter.notifyDataSetChanged();
                    setButtonState();
                }
            });

            vc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    for (PlayersGetSet playerToReset : list1) {
                        // Deselect all as vice-captain
                        playerToReset.setVicecaptain(false);
                    }
                    // Select the clicked player as vice-captain
                    player.setVicecaptain(true);

                    // If this player was a captain, deselect them
                    if (player.isCaptain()) {
                        player.setCaptain(false);
                    }

                    CaptainActivity.adapter.notifyDataSetChanged();
                    setButtonState();
                }
            });

            setButtonState();
        }
        return v;
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(position) instanceof String ? TYPE_HEADER : TYPE_PLAYER;
    }

    @Override
    public int getViewTypeCount() {
        return 2; // Two types of views: header and player
    }

    private void setButtonState() {
        boolean hasCaptain = false;
        boolean hasViceCaptain = false;

        for (PlayersGetSet player : list1) {
            if (player.isCaptain()) {
                hasCaptain = true;
            }
            if (player.isVicecaptain()) {
                hasViceCaptain = true;
            }
        }

        if (hasCaptain && hasViceCaptain) {
            btnContinue.setBackgroundTintList(null);
            btnContinue.setEnabled(true);
            btnContinue.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.line_up_color)));
            btnContinue.setTextColor(context.getColor(R.color.white));
        } else {
            btnContinue.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.light_gray)));
            btnContinue.setEnabled(false);
            btnContinue.setTextColor(context.getColor(R.color.black));
        }
    }
}
