package com.sp.force11.Activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.sp.force11.Fragment.HomeFragment;
import com.sp.force11.Fragment.MoreFragment;
import com.sp.force11.Fragment.MyMatchFragment;
import com.sp.force11.Fragment.WalletFragment;
import com.sp.force11.R;

import java.util.HashMap;
import java.util.Map;

import me.ertugrul.lib.SuperBottomBar;

public class FragmentManagerActivity extends AppCompatActivity {

    private final Map<Integer, Fragment> fragmentMap = new HashMap<>();
    private FragmentManager fragmentManager;
    private Fragment currentFragment;
    private SuperBottomBar bottomBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragment_manager);

        fragmentManager = getSupportFragmentManager();
        bottomBar = findViewById(R.id.bottom_navigation2);

        initializeFragmentMap();

        // Set default fragment
        if (savedInstanceState == null) {
            setFragment(R.id.nav_home_u);
        }

        // Listener for item selection
        bottomBar.setOnItemSelected(position -> {
            int menuId = getMenuIdFromPosition(position);
            if (menuId != -1) {
                setFragment(menuId);
            }
            return null;
        });

        // Listener for item reselection
        bottomBar.setOnItemReselected(position -> {
            // Handle reselection if needed
            return null;
        });
    }

    private void initializeFragmentMap() {
        fragmentMap.put(R.id.nav_home_u, new HomeFragment());
        fragmentMap.put(R.id.nav_matches_u, new MyMatchFragment());
        fragmentMap.put(R.id.nav_wallet_u, new WalletFragment());
        fragmentMap.put(R.id.nav_more_u, new MoreFragment());
    }

    private void setFragment(int menuId) {
        Fragment selectedFragment = fragmentMap.get(menuId);
        if (selectedFragment != null && (currentFragment == null || !selectedFragment.equals(currentFragment))) {
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.replace(R.id.fragment_container2, selectedFragment);
            transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE);
            transaction.commit();
            currentFragment = selectedFragment;
        }
    }

    private int getMenuIdFromPosition(int position) {
        switch (position) {
            case 0: return R.id.nav_home_u;
            case 1: return R.id.nav_matches_u;
            case 2: return R.id.nav_wallet_u;
            case 3: return R.id.nav_more_u;
            default: return -1;
        }
    }


    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container2); // Replace with your actual container ID

        if (currentFragment instanceof MoreFragment) {
            // Replace MoreFragment with HomeFragment
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container2, new HomeFragment()) // Replace with your actual container ID
                    .commit();
        } else {
            super.onBackPressed(); // Let the system handle default back navigation
        }
    }

}
