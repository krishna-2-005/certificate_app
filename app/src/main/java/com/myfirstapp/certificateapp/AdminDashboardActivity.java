package com.myfirstapp.certificateapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;
import com.myfirstapp.certificateapp.databinding.ActivityAdminDashboardBinding;

public class AdminDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityAdminDashboardBinding binding;
    private ActionBarDrawerToggle toggle;
    private UserSessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationIcon(R.drawable.ic_menu);
        binding.toolbar.setNavigationOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.admin_dashboard_title);
        }

        toggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        binding.navigationView.setNavigationItemSelectedListener(this);

        sessionManager = new UserSessionManager(this);
        dbHelper = DatabaseHelper.getInstance(this);

        populateHeader();

        if (savedInstanceState == null) {
            showFragment(new AdminDashboardFragment());
            binding.navigationView.setCheckedItem(R.id.nav_admin_dashboard);
        }
    }

    private void populateHeader() {
        View headerView = binding.navigationView.getHeaderView(0);
        if (headerView == null) {
            return;
        }

        long accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("ADMIN");
        }

        if (accountId == -1) {
            return;
        }

        try (Cursor cursor = dbHelper.getAccountById(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                TextView nameView = headerView.findViewById(R.id.tvAdminName);
                TextView emailView = headerView.findViewById(R.id.tvAdminEmail);
                if (nameView != null) {
                    nameView.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_ACCOUNT_FULL_NAME));
                }
                if (emailView != null) {
                    emailView.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_ACCOUNT_USER_ID));
                }
            }
        }
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
        binding.drawerLayout.closeDrawer(GravityCompat.START);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_admin_dashboard) {
            showFragment(new AdminDashboardFragment());
            return true;
        } else if (id == R.id.nav_admin_students) {
            showFragment(new AdminStudentsFragment());
            return true;
        } else if (id == R.id.nav_admin_certifications) {
            showFragment(new AdminCertificatesFragment());
            return true;
        } else if (id == R.id.nav_admin_internships) {
            showFragment(new AdminInternshipsFragment());
            return true;
        } else if (id == R.id.nav_admin_counsellors) {
            showFragment(new AdminCounsellorsFragment());
            return true;
        } else if (id == R.id.nav_admin_settings) {
            showFragment(new AdminSettingsFragment());
            return true;
        } else if (id == R.id.nav_admin_logout) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            sessionManager.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
