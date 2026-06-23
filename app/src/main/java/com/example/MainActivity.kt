package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SawaariAppContainer
import com.example.viewmodel.SawaariViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Dynamically initialize Firebase if credentials are set in the environment variables / secrets
    try {
      val customApiKey = BuildConfig.FIREBASE_API_KEY
      val customAppId = BuildConfig.FIREBASE_APP_ID
      val customProjectId = BuildConfig.FIREBASE_PROJECT_ID
      val customDbUrl = BuildConfig.FIREBASE_DATABASE_URL

      val isCustomConfigSet = customApiKey.isNotBlank() && !customApiKey.contains("PLACEHOLDER") &&
          customAppId.isNotBlank() && !customAppId.contains("PLACEHOLDER") &&
          customProjectId.isNotBlank() && !customProjectId.contains("PLACEHOLDER")

      if (isCustomConfigSet) {
        val builder = com.google.firebase.FirebaseOptions.Builder()
          .setApiKey(customApiKey)
          .setApplicationId(customAppId)
          .setProjectId(customProjectId)

        if (customDbUrl.isNotBlank() && !customDbUrl.contains("PLACEHOLDER")) {
          builder.setDatabaseUrl(customDbUrl)
        }

        val options = builder.build()
        if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
          com.google.firebase.FirebaseApp.initializeApp(this, options)
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }

    setContent {
      val viewModel: SawaariViewModel = viewModel()
      Surface(modifier = Modifier.fillMaxSize()) {
        SawaariAppContainer(viewModel = viewModel)
      }
    }
  }
}
