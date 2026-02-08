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
import com.myfirstapp.certificateapp.databinding.ActivityStudentDashboardBinding;

public class StudentDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityStudentDashboardBinding binding;
    private ActionBarDrawerToggle toggle;
    private UserSessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationIcon(R.drawable.ic_menu);
        binding.toolbar.setNavigationOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));

        toggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        binding.navigationView.setNavigationItemSelectedListener(this);

        sessionManager = new UserSessionManager(this);
        dbHelper = DatabaseHelper.getInstance(this);

        populateHeader();
        if (savedInstanceState == null) {
            showFragment(StudentDashboardOverviewFragment.newInstance());
            binding.navigationView.setCheckedItem(R.id.nav_dashboard);
        }
    }

    private void populateHeader() {
        View headerView = binding.navigationView.getHeaderView(0);
        long accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }
        if (headerView != null && accountId != -1) {
            Cursor cursor = dbHelper.getUser(accountId);
            if (cursor != null) {
                try {
                    if (cursor.moveToFirst()) {
                        TextView nameView = headerView.findViewById(R.id.tvHeaderName);
                        TextView emailView = headerView.findViewById(R.id.tvHeaderEmail);
                        if (nameView != null) {
                            nameView.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_FULL_NAME));
                        }
                        if (emailView != null) {
                            emailView.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_EMAIL));
                        }
                    }
                } finally {
                    cursor.close();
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

    public void openInternshipsSection() {
        binding.navigationView.setCheckedItem(R.id.nav_internships);
        showFragment(StudentInternshipsFragment.newInstance());
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_dashboard) {
            showFragment(StudentDashboardOverviewFragment.newInstance());
            return true;
        } else if (itemId == R.id.nav_profile) {
            showFragment(StudentProfileFragment.newInstance());
            return true;
        } else if (itemId == R.id.nav_add_certificate) {
            startActivity(new Intent(this, AddCertificateActivity.class));
        } else if (itemId == R.id.nav_view_certificates) {
            startActivity(new Intent(this, CertificatesListActivity.class));
        } else if (itemId == R.id.nav_internships) {
            showFragment(StudentInternshipsFragment.newInstance());
            return true;
        } else if (itemId == R.id.nav_logout) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            sessionManager.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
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
