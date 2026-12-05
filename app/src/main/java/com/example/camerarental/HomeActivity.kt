package com.example.camerarental

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var tvBadge: TextView
    private lateinit var etSearch: EditText

    // Later steps change these lines to the real screens, e.g. CatalogueActivity::class.java
    private val catalogueTarget: Class<*> = PlaceholderActivity::class.java
    private val bookingsTarget: Class<*> = PlaceholderActivity::class.java
    private val currencyTarget: Class<*> = PlaceholderActivity::class.java
    private val notificationsTarget: Class<*> = PlaceholderActivity::class.java
    private val contactTarget: Class<*> = PlaceholderActivity::class.java
    private val profileTarget: Class<*> = PlaceholderActivity::class.java
    private val detailsTarget: Class<*> = PlaceholderActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Protected screen: no session means back to Login
        session = SessionManager(this)
        if (!session.isLoggedIn()) {
            goToLogin()
            return
        }

        setContentView(R.layout.activity_home)
        db = DatabaseHelper(this)

        tvBadge = findViewById(R.id.tvBadge)
        etSearch = findViewById(R.id.etSearch)

        // Welcome message with the logged-in user's name
        findViewById<TextView>(R.id.tvWelcome).text = session.getUserName()

        setUpSearch()
        setUpCategories()
        loadFeatured()
        setUpMenu()
    }

    override fun onResume() {
        super.onResume()
        if (::tvBadge.isInitialized) updateBadge()
    }

    // Shows the number of unread notifications on the bell
    private fun updateBadge() {
        val unread = db.countUnreadNotifications(session.getUserId())
        if (unread > 0) {
            tvBadge.text = if (unread > 9) "9+" else unread.toString()
            tvBadge.visibility = android.view.View.VISIBLE
        } else {
            tvBadge.visibility = android.view.View.GONE
        }
    }

    private fun setUpSearch() {
        findViewById<Button>(R.id.btnSearch).setOnClickListener { doSearch() }
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                doSearch()
                true
            } else false
        }
    }

    private fun doSearch() {
        val text = etSearch.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Please enter a camera name to search.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, catalogueTarget)
        intent.putExtra(PlaceholderActivity.EXTRA_TITLE, "Camera Catalogue")
        intent.putExtra(Constants.EXTRA_SEARCH, text)
        startActivity(intent)
    }

    // Each chip sends a keyword that matches the category column in SQLite
    private fun setUpCategories() {
        openCategory(R.id.chipDslr, "DSLR")
        openCategory(R.id.chipMirrorless, "Mirrorless")
        openCategory(R.id.chipCompact, "Compact")
        openCategory(R.id.chipLens, "Lens")
        openCategory(R.id.chipAccessory, "Accessory")
    }

    private fun openCategory(chipId: Int, keyword: String) {
        findViewById<TextView>(chipId).setOnClickListener {
            val intent = Intent(this, catalogueTarget)
            intent.putExtra(PlaceholderActivity.EXTRA_TITLE, "Camera Catalogue")
            intent.putExtra(Constants.EXTRA_CATEGORY, keyword)
            startActivity(intent)
        }
    }

    // Featured cameras come from the database
    private fun loadFeatured() {
        val container = findViewById<LinearLayout>(R.id.featuredContainer)
        container.removeAllViews()
        for (camera in db.getFeaturedCameras()) {
            val card = LayoutInflater.from(this).inflate(R.layout.item_featured, container, false)
            card.findViewById<ImageView>(R.id.ivFeatured).setImageResource(camera.getImageResId(this))
            card.findViewById<TextView>(R.id.tvFeaturedName).text = camera.name
            card.findViewById<TextView>(R.id.tvFeaturedPrice).text =
                CurrencyHelper.formatMyr(camera.dailyPrice) + "/day"
            card.setOnClickListener {
                val intent = Intent(this, detailsTarget)
                intent.putExtra(PlaceholderActivity.EXTRA_TITLE, camera.name)
                intent.putExtra(Constants.EXTRA_CAMERA_ID, camera.id)
                startActivity(intent)
            }
            container.addView(card)
        }
    }

    private fun setUpMenu() {
        findViewById<android.view.View>(R.id.tileCatalogue).setOnClickListener {
            open(catalogueTarget, "Camera Catalogue")
        }
        findViewById<android.view.View>(R.id.tileBookings).setOnClickListener {
            open(bookingsTarget, "My Bookings")
        }
        findViewById<android.view.View>(R.id.tileCurrency).setOnClickListener {
            open(currencyTarget, "Currency Exchange")
        }
        findViewById<android.view.View>(R.id.tileNotifications).setOnClickListener {
            open(notificationsTarget, "Notifications")
        }
        findViewById<android.view.View>(R.id.ivNotification).setOnClickListener {
            open(notificationsTarget, "Notifications")
        }
        findViewById<android.view.View>(R.id.tileContact).setOnClickListener {
            open(contactTarget, "Contact Us")
        }
        findViewById<android.view.View>(R.id.tileProfile).setOnClickListener {
            open(profileTarget, "Profile")
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            session.logout()
            Toast.makeText(this, "You have been logged out.", Toast.LENGTH_SHORT).show()
            goToLogin()
        }
    }

    private fun open(target: Class<*>, title: String) {
        val intent = Intent(this, target)
        intent.putExtra(PlaceholderActivity.EXTRA_TITLE, title)
        startActivity(intent)
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}