package com.sp.force11.Fragment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.EditProfileActivity;
import com.sp.force11.Activity.KYCActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.ReferEarnActivity;
import com.sp.force11.Activity.WalletActivity;
import com.sp.force11.Activity.WinnersActivity;
import com.sp.force11.Adapter.SlideBannerAdapter;
import com.sp.force11.Pojo.bannersGetSet;
import com.sp.force11.R;
import com.sp.force11.StaticPages.AboutUsActivity;
import com.sp.force11.StaticPages.HelpSupportActivity;
import com.sp.force11.StaticPages.SettingsActivity;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;

public class HomeFragment extends Fragment {

    private ConnectionDetector cd;
    private GlobalVariables gv;
    private RequestQueue requestQueue;
    private UserSessionManager session;
    private Dialog progressDialog;
    private String TAG = HomeFragment.class.getSimpleName();

    private DrawerLayout drawer;
    private CircleImageView userImage_header, userImage_sidelist;
    private TextView userName_sidelist, mobileNumber;
    private ViewPager viewPager;

    private ViewPager2 vpAdvertisments;
    private TabLayout tab_adv, tabLayout;
    private ImageView wallet;

    private Timer timer;
    private final long DELAY_MS = 2000;
    private final long PERIOD_MS = 2500;

    public HomeFragment() {
        // Required empty public constructor
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment layout
        View rootView = inflater.inflate(R.layout.fragment_home, container, false);
        viewPager = rootView.findViewById(R.id.viewPager);
        // Initialize variables and views
        cd = new ConnectionDetector(getActivity().getApplicationContext());
        gv = (GlobalVariables) getActivity().getApplicationContext();
        requestQueue = Volley.newRequestQueue(getActivity().getApplicationContext());
        session = new UserSessionManager(getActivity().getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(getActivity());

        tab_adv = rootView.findViewById(R.id.tab_adv);
        vpAdvertisments = rootView.findViewById(R.id.vpAdvertisments);
        tabLayout = rootView.findViewById(R.id.tab_layout);
        wallet = rootView.findViewById(R.id.wallet);

        drawer = rootView.findViewById(R.id.drawer);
        userImage_header = rootView.findViewById(R.id.userImage_header);
        userImage_header.setOnClickListener(v -> drawer.openDrawer(GravityCompat.START));

        rootView.findViewById(R.id.notification).setOnClickListener(v -> CommonFunctions.Notification(getActivity()));
        wallet.setOnClickListener(view -> CommonFunctions.ForWallet(getActivity()));



        // Side List Views
        userImage_sidelist = rootView.findViewById(R.id.userImage_sidelist);
        mobileNumber = rootView.findViewById(R.id.mobileNumber);
        userName_sidelist = rootView.findViewById(R.id.userName_sidelist);

        rootView.findViewById(R.id.editProfile).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), EditProfileActivity.class));
        });

        // Other Side List Actions
        setupSideListActions(rootView);
        tabLayout.setupWithViewPager(viewPager);
        viewPager.setAdapter(new TabAdapter(getChildFragmentManager()));
        // Check Internet and Load Banners
        if (cd.isConnectingToInternet()) {
            getmainbanner();
        } else {
            AppUtils.showError_withAction(getActivity(), "No Internet Connection!", flashbar -> getmainbanner());
        }

        return rootView;
    }

    private void setupSideListActions(View rootView) {
        rootView.findViewById(R.id.aboutUs).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), AboutUsActivity.class));
        });

        rootView.findViewById(R.id.addCash_sidelist).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), WalletActivity.class));
        });

        rootView.findViewById(R.id.kyc).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), KYCActivity.class));
        });

        rootView.findViewById(R.id.WinnerLL).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), WinnersActivity.class));
        });

        rootView.findViewById(R.id.referEarn).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), ReferEarnActivity.class));
        });

        rootView.findViewById(R.id.support).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), HelpSupportActivity.class));
        });

        rootView.findViewById(R.id.settings).setOnClickListener(v -> {
            drawer.closeDrawers();
            startActivity(new Intent(getActivity(), SettingsActivity.class));
        });

        rootView.findViewById(R.id.logout).setOnClickListener(v -> {
            drawer.closeDrawers();
            session.LogOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finishAffinity();
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        viewPager.setCurrentItem(gv.getCurrentTabPositionHome());

        if (cd.isConnectingToInternet()) {
            getUserDetails();
            if (gv.isShowPopup()) {
                /*popup_notify();*/
            }
        } else {
            AppUtils.showError_withAction(getActivity(), "No Internet Connection!", flashbar -> getUserDetails());
        }
    }

    private void getUserDetails() {
        progressDialog.show();
        String url = Constant.base_url + Constant.userFullDetails;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject object = new JSONObject(response);
                        if (object.getBoolean("success")) {
                            JSONObject data = object.getJSONObject("data");
                            session.setUserName(data.getString("username"));
                            session.setMobileNumber(data.getString("mobile"));
                            session.setEmailAddress(data.getString("email"));
                            session.setUserDOB(data.getString("dob"));
                            session.setUserImage(data.getString("image"));
                            session.setState(data.getString("state"));
                            session.setTeamName(data.getString("team"));
                            session.setReferCode(data.getString("refer_code"));
                            session.setTotalBalance(data.getString("totalbalance"));
                            session.setPinCode(data.getString("pincode"));
                            Picasso.get().load(session.getUserImage()).into(userImage_header);
                            Picasso.get().load(session.getUserImage()).into(userImage_sidelist);
                            userName_sidelist.setText(session.getTeamName());
                            mobileNumber.setText(session.getMobileNumber());
                        }
                    } catch (JSONException e) {
                        AppUtils.showLog(TAG, e.getMessage());
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, error.getMessage());
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> header = new HashMap<>();
                header.put("Authorization", session.getUserAuth());
                return header;
            }
        };
        requestQueue.add(request);
    }

   /* void popup_notify() {
        String url = Constant.base_url + "popup_notify";
        AppUtils.showLog("Url", url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        AppUtils.showLog(TAG, response);
                        try {
                            JSONObject json = new JSONObject(response);
                            JSONObject jsonObject = json.getJSONObject("data");
                            final Dialog d = new Dialog(requireActivity());
                            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                            d.setCancelable(false);
                            d.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                            d.setContentView(R.layout.popup_noti_dialog);


                            ImageView popupImage = d.findViewById(R.id.popupImage);
                            ImageView btnCancel = d.findViewById(R.id.btnCancel);
                            btnCancel.setOnClickListener(v -> d.dismiss());

                            Picasso.get().load(jsonObject.getString("popup_notify_image")).into(popupImage);

                            gv.setShowPopup(false);
                            d.show();
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(requireActivity(), (dialog, which) -> popup_notify());
                        }
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, error.getMessage());
                    if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        AppUtils.customToast(requireActivity(), "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(requireActivity(), LoginActivity.class));
                        getActivity().finishAffinity();
                    } else {
                        AppUtils.showRetryOption(requireActivity(), (dialog, which) -> popup_notify());
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> header = new HashMap<>();
                header.put("Authorization", session.getUserAuth());
                return header;
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }*/

    void getmainbanner() {
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<bannersGetSet> call = apiInterface.getmainbanner();
        call.enqueue(new Callback<bannersGetSet>() {
            @Override
            public void onResponse(Call<bannersGetSet> call, retrofit2.Response<bannersGetSet> response) {
                progressDialog.dismiss();
                try {
                    if (response.code() == 200) {
                        ArrayList<bannersGetSet> banners = response.body().getData();
                        vpAdvertisments.setAdapter(new SlideBannerAdapter(requireActivity(), banners));

                        new TabLayoutMediator(tab_adv, vpAdvertisments, (tab, position) -> {
                            if (position == 0) {
                                tab.setText("Classic Cricket");
                            }
                        }).attach();

                        final int[] currentPage = {0};
                        final int num_pages = banners.size();

                        final Handler handler = new Handler();
                        final Runnable Update = new Runnable() {
                            public void run() {
                                if (currentPage[0] == num_pages) {
                                    currentPage[0] = 0;
                                }
                                vpAdvertisments.setCurrentItem(currentPage[0]++, true);
                            }
                        };

                        timer = new Timer();
                        timer.schedule(new TimerTask() {
                            @Override
                            public void run() {
                                handler.post(Update);
                            }
                        }, DELAY_MS, PERIOD_MS);

                        for (int i = 0; i < tab_adv.getTabCount(); i++) {
                            View tab = ((ViewGroup) tab_adv.getChildAt(0)).getChildAt(i);
                            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) tab.getLayoutParams();
                            p.setMargins(6, 0, 6, 0);
                            tab.requestLayout();
                        }

                    } else if (response.code() == 401) {
                        AppUtils.customToast(requireActivity(), "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(requireActivity(), LoginActivity.class));
                        getActivity().finishAffinity();
                    } else {
                        AppUtils.showRetryOption(requireActivity(), (dialog, which) -> getmainbanner());
                    }
                } catch (Exception e) {
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(requireActivity(), (dialog, which) -> getmainbanner());
                }
            }

            @Override
            public void onFailure(Call<bannersGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showRetryOption(requireActivity(), (dialog, which) -> getmainbanner());
            }
        });
    }

    private static class TabAdapter extends FragmentPagerAdapter {

        public TabAdapter(@NonNull FragmentManager fm) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            if (position == 0)
                return new HomeClassicFragment();

            return null;
        }

        @Override
        public int getCount() {
            return 1; // Number of tabs or fragments
        }


        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            if (position == 0) {
                return "Classic Cricket";
            }
            return null;
        }
    }


    /*class TabAdapter extends FragmentStatePagerAdapter {

        public TabAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @ Override
        public Fragment getItem(int position) {
            if (position == 0) {
                return new HomeClassicFragment();
            } else {
                return new HomeQuickFragment();
            }
        }

        @Override
        public int getCount() {
            return 2;  // Classic and Quick tabs
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            if (position == 0) {
                return "Classic Cricket";
            } else {
                return "Quick Cricket";
            }
        }
    }*/
}