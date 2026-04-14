package com.bloodbank.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bloodbank.app.admin.AdminAnalyticsFragment;
import com.bloodbank.app.admin.AdminDashboardFragment;
import com.bloodbank.app.admin.AdminDonorsFragment;
import com.bloodbank.app.admin.AdminRequestsFragment;
import com.bloodbank.app.fragment.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        BottomNavigationView bottomNav = findViewById(R.id.admin_bottom_navigation);
        loadFragment(new AdminDashboardFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_admin_dashboard) fragment = new AdminDashboardFragment();
            else if (id == R.id.nav_admin_donors) fragment = new AdminDonorsFragment();
            else if (id == R.id.nav_admin_requests) fragment = new AdminRequestsFragment();
            else if (id == R.id.nav_admin_analytics) fragment = new AdminAnalyticsFragment();
            else if (id == R.id.nav_profile) fragment = new ProfileFragment();

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.admin_fragment_container, fragment);
        ft.commit();
    }
}
