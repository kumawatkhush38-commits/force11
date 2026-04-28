package com.sp.force11.Fragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Activity.FragmentManagerActivity;
import com.sp.force11.Activity.ReferEarnActivity;
import com.sp.force11.R;
import com.sp.force11.StaticPages.FantasyPointsSystemActivity;
import com.sp.force11.StaticPages.HelpSupportActivity;
import com.sp.force11.StaticPages.HowToPlayActivity;
import com.sp.force11.StaticPages.PrivacyPolicyActivity;
import com.sp.force11.StaticPages.TermsConditionActivity;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;

public class MoreFragment extends Fragment {

    private TextView title;
    private RequestQueue referenceQueue;
    private UserSessionManager session;
    private ProgressDialog progressDialog;
    private ConnectionDetector cd;
    private String TAG = MoreFragment.class.getSimpleName();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_more, container, false);

        title = view.findViewById(R.id.title);
        session = new UserSessionManager(getContext());
        referenceQueue = Volley.newRequestQueue(getContext());
        progressDialog = new AppUtils().getProgressDialog(getContext());
        cd = new ConnectionDetector(getContext());

       /* view.findViewById(R.id.back).setOnClickListener(v->{
            Intent intent = new Intent(v.getContext(), FragmentManagerActivity.class);
            v.getContext().startActivity(intent);

        });*/

        view.findViewById(R.id.back).setOnClickListener(v->{
            Intent intent = new Intent(v.getContext(), FragmentManagerActivity.class);
            v.getContext().startActivity(intent);

        });

        title.setText("More");

        /*ImageView moreIcon = view.findViewById(R.id.moreIcon);
        moreIcon.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.red)));
        TextView moreText = view.findViewById(R.id.moreText);
        moreText.setTextColor(getResources().getColor(R.color.red));*/

        view.findViewById(R.id.referEarnLL).setOnClickListener(v ->
                startActivity(new Intent(getContext(), ReferEarnActivity.class))
        );

        view.findViewById(R.id.howToPlay).setOnClickListener(v ->
                startActivity(new Intent(getContext(), HowToPlayActivity.class))
        );

        view.findViewById(R.id.privacyPolicy).setOnClickListener(v ->
                startActivity(new Intent(getContext(), PrivacyPolicyActivity.class))
        );

        view.findViewById(R.id.terms).setOnClickListener(v ->
                startActivity(new Intent(getContext(), TermsConditionActivity.class))
        );

        view.findViewById(R.id.pointsSystem).setOnClickListener(v ->
                startActivity(new Intent(getContext(), FantasyPointsSystemActivity.class))
        );

        view.findViewById(R.id.support).setOnClickListener(v ->
                startActivity(new Intent(getContext(), HelpSupportActivity.class))
        );

        return view;
    }


}