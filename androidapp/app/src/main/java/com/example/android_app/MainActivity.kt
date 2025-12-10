package com.example.android_app

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.android_app.presentation.company.jobposting.JobPostingScreen
import com.example.android_app.ui.theme.AndroidappTheme
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This is good for initial testing, you can keep or remove it
        try {
            Firebase.auth
            Log.d("FirebaseTest", "✅ Firebase initialized successfully!")
        } catch (e: Exception) {
            Log.e("FirebaseTest", "❌ Firebase initialization failed: ${e.message}")
        }

        enableEdgeToEdge()
        setContent {
            AndroidappTheme {
                val context = LocalContext.current
                
                // Use a Surface for better background color handling
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    JobPostingScreen(
                        onPause = {
                            Log.d("MainActivity", "Pause button clicked - Saving draft")
                            Toast.makeText(
                                context,
                                "💾 Job draft saved! You can continue later.",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        onDiscard = {
                            Log.d("MainActivity", "Discard button clicked")
                            Toast.makeText(
                                context,
                                "🗑️ Job posting discarded",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onPost = {
                            Log.d("MainActivity", "Post button clicked - Publishing job")
                            Toast.makeText(
                                context,
                                "🎉 Job posted successfully! Candidates can now apply.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )
                }
            }
        }
    }
}