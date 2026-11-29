package ca.gbc.comp3074.mirpour_jamshaid.webservicecontacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme

import ca.gbc.comp3074.mirpour_jamshaid.webservicecontacts.ui.theme.ContactApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ContactApp()
            }
        }
    }
}