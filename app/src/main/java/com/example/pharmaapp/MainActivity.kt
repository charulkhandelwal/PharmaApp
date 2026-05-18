package com.example.pharmaapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.pharmaapp.Activity.SignInActivity
import com.example.pharmaapp.fragment.*
import com.example.pharmaapp.model.ProfileResponse
import com.example.pharmaapp.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)
        bottomNav = findViewById(R.id.bottomNav)
        toolbar = findViewById(R.id.toolbar)


        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        setSupportActionBar(toolbar)
        val toggle = ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        updateNavHeader()
        fetchProfileDataInBackground()
        styleSignOutButton()


        if (savedInstanceState == null) {
            loadFragment(DashboardFragment(), "Pharmacy Dashboard")
            bottomNav.selectedItemId = R.id.bottom_home
            navView.setCheckedItem(R.id.nav_dashboard)
        }


        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    loadFragment(DashboardFragment(), "Pharmacy Dashboard")
                    bottomNav.selectedItemId = R.id.bottom_home
                }
                R.id.nav_orders -> {
                    loadFragment(OrdersFragment(), "Orders List")
                    uncheckBottomNav()
                }
                R.id.nav_medicines -> {
                    loadFragment(MedicinesFragment(), "Shop Medicines")
                    uncheckBottomNav()
                }
                R.id.nav_restricted -> {
                    loadFragment(RestrictedFragment(), "Restricted Drugs")
                    uncheckBottomNav()
                }
                R.id.nav_signout -> showLogoutConfirmationDialog()
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // BOTTOM NAVIGATION LOGIC
        bottomNav.setOnItemSelectedListener { item ->
            uncheckSideNav()
            when (item.itemId) {
                R.id.bottom_home -> {
                    loadFragment(DashboardFragment(), "Pharmacy Dashboard")
                    navView.setCheckedItem(R.id.nav_dashboard)
                    true
                }
                R.id.bottom_profile -> {
                    loadFragment(ProfileFragment(), "My Profile")
                    true
                }
                R.id.bottom_settings -> {
                    loadFragment(SettingsFragment(), "App Settings")
                    true
                }
                else -> false
            }
        }


        bottomNav.setOnItemReselectedListener { item ->
            if (item.itemId == R.id.bottom_home) {
                loadFragment(DashboardFragment(), "Pharmacy Dashboard")
                navView.setCheckedItem(R.id.nav_dashboard)
            }
        }
    }

    private fun loadFragment(fragment: Fragment, title: String) {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.frameContainer)

        if (currentFragment != null && currentFragment::class == fragment::class) {
            return
        }

        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.frameContainer, fragment)
            .commit()

        supportActionBar?.title = title
    }

    private fun uncheckBottomNav() {
        bottomNav.menu.setGroupCheckable(0, true, false)
        for (i in 0 until bottomNav.menu.size()) {
            bottomNav.menu.getItem(i).isChecked = false
        }
        bottomNav.menu.setGroupCheckable(0, true, true)
    }

    private fun uncheckSideNav() {
        val size = navView.menu.size()
        for (i in 0 until size) {
            navView.menu.getItem(i).isChecked = false
        }
    }

    private fun styleSignOutButton() {
        val signOutItem = navView.menu.findItem(R.id.nav_signout)
        signOutItem?.let {
            val spanString = SpannableString(it.title)
            spanString.setSpan(ForegroundColorSpan(Color.parseColor("#EF4444")), 0, spanString.length, 0)
            it.title = spanString
            navView.itemIconTintList = null
            it.icon?.setTint(Color.parseColor("#EF4444"))
        }
    }

    private fun showLogoutConfirmationDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Sign Out")
            .setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Yes, Sign Out") { _, _ -> performLogout() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        sessionManager.clearSession()
        startActivity(Intent(this, SignInActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    fun updateNavHeader() {
        val headerView = navView.getHeaderView(0)
        val ivHeaderProfilePic: ImageView = headerView.findViewById(R.id.ivHeaderProfilePic)
        val tvHeaderPharmacyName: TextView = headerView.findViewById(R.id.tvHeaderPharmacyName)
        tvHeaderPharmacyName.text = sessionManager.getUserName() ?: "Pharmacy"
        val url = sessionManager.getProfilePic()
        if (!url.isNullOrEmpty() && !isFinishing && !isDestroyed) {
            Glide.with(this).load(url).diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.profile).into(ivHeaderProfilePic)
        }
    }

    private fun fetchProfileDataInBackground() {
        ApiClient.getClient(this).getProfile().enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (!isFinishing && response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.results
                    sessionManager.saveUserProfile(data.name, data.profilePic)
                    updateNavHeader()
                }
            }
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.e("API", "Error: ${t.message}")
            }
        })
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}