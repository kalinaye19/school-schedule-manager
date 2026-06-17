package com.example.schoolschedulemanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.example.schoolschedulemanager.fragments.SearchFragment;
import com.example.schoolschedulemanager.fragments.SettingsFragment;

import com.example.schoolschedulemanager.fragments.ProfileFragment;
import com.example.schoolschedulemanager.utils.SecurityUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import com.example.schoolschedulemanager.fragments.HomeFragment;
import com.example.schoolschedulemanager.fragments.MaterialsFragment;
import com.example.schoolschedulemanager.fragments.ScheduleListFragment;
import com.example.schoolschedulemanager.fragments.AssignmentsFragment;
import com.example.schoolschedulemanager.fragments.ExamsFragment;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private BottomNavigationView bottomNav;
    private FloatingActionButton fabAdd;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Turn on screen and show over lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        setContentView(R.layout.activity_main);
        // Optional: Use new back dispatcher for Android 13+
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish(); // or super.onBackPressed()
                }
            }
        });
        // Initialize toolbar and drawer
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Setup hamburger icon
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Set user info in drawer header
        updateDrawerHeader();

        // Request notification permission for Android 13+
        requestNotificationPermission();

        // Setup Bottom Navigation
        bottomNav = findViewById(R.id.bottom_nav);
        fabAdd = findViewById(R.id.fab_add_schedule);

        // Load HomeFragment on startup
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            replaceFragment(new HomeFragment());
            updateFab(R.id.nav_home);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            updateFab(itemId);

            if (itemId == R.id.nav_home) {
                replaceFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_materials) {
                replaceFragment(new MaterialsFragment());
                return true;
            } else if (itemId == R.id.nav_schedule) {
                replaceFragment(new ScheduleListFragment());
                return true;
            } else if (itemId == R.id.nav_assignments) {
                replaceFragment(new AssignmentsFragment());
                return true;
            } else if (itemId == R.id.nav_exams) {
                replaceFragment(new ExamsFragment());
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDrawerHeader();
    }

    private void updateDrawerHeader() {
        SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(this);
        String username = prefs.getString("username", "Student Name");
        String email = prefs.getString("email", "student@university.edu");

        View headerView = navigationView.getHeaderView(0);
        TextView tvUserName = headerView.findViewById(R.id.tv_user_name);


        if (tvUserName != null) tvUserName.setText(username);


    }

    private void updateFab(int itemId) {
        if (itemId == R.id.nav_home || itemId == R.id.nav_schedule) {
            fabAdd.show();
            fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddScheduleActivity.class)));
        } else if (itemId == R.id.nav_assignments) {
            fabAdd.show();
            fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddAssignmentActivity.class)));
        } else if (itemId == R.id.nav_materials) {
            fabAdd.show();
            fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddMaterialActivity.class)));
        } else if (itemId == R.id.nav_exams) {
            fabAdd.show();
            fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddExamActivity.class)));
        } else {
            fabAdd.hide();
        }
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    // Navigation Drawer Item Selection
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            replaceFragment(new HomeFragment());
            updateFab(R.id.nav_home);
        } else if (id == R.id.nav_search_filter) {
            replaceFragment(new SearchFragment());
            // Deselect bottom navigation items
            bottomNav.getMenu().findItem(R.id.nav_home).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_materials).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_schedule).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_assignments).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_exams).setChecked(false);
            fabAdd.hide();
        } else if (id == R.id.nav_settings) {
            // Open SettingsFragment
            replaceFragment(new SettingsFragment());
            // Deselect bottom navigation items
            bottomNav.getMenu().findItem(R.id.nav_home).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_materials).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_schedule).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_assignments).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_exams).setChecked(false);
            // Hide FAB in Settings fragment
            fabAdd.hide();
        } else if (id == R.id.nav_about) {
            Toast.makeText(this, "About App", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_account) {
            // Open ProfileFragment when Account is clicked
            replaceFragment(new ProfileFragment());
            // Deselect bottom navigation items since Profile is not in bottom nav
            bottomNav.getMenu().findItem(R.id.nav_home).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_materials).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_schedule).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_assignments).setChecked(false);
            bottomNav.getMenu().findItem(R.id.nav_exams).setChecked(false);
            // Hide FAB in Profile fragment
            fabAdd.hide();
        } else if (id == R.id.nav_logout) {
            SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(this);
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

}