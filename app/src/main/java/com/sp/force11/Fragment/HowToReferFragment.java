package com.sp.force11.Fragment;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

public class HowToReferFragment extends Fragment {

    Context context;
    UserSessionManager session;

    TextView referCode;

    public HowToReferFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_how_to_refer, container, false);
        context = getActivity();

        session = new UserSessionManager(context);

        referCode = v.findViewById(R.id.referCode);
        referCode.setText(session.getReferCode());

        referCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                clipboard.setText(session.getReferCode());
                AppUtils.customToast(context, "Copied to clipboard");
            }
        });

        v.findViewById(R.id.shareCode).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReferFriend();
            }
        });

        v.findViewById(R.id.btnReferNow).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReferFriend();
            }
        });

        return v;
    }

    void ReferFriend(){
        String shareBody = Constant.AppReferText.replace("%REFERCODE%",session.getReferCode());

        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        sharingIntent.setType("text/plain");

        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(sharingIntent, "Share via"));
    }
}