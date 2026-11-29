package ca.gbc.comp3074.mirpour_jamshaid.webservicecontacts.ui.theme

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import ca.gbc.comp3074.mirpour_jamshaid.webservicecontacts.model.User
import ca.gbc.comp3074.mirpour_jamshaid.webservicecontacts.network.RetrofitInstance

// Represents the three possible loading states
sealed interface UsersUiState {
    data object Loading : UsersUiState

    data class Success(
        val users: List<User>
    ) : UsersUiState

    data class Error(
        val message: String
    ) : UsersUiState
}

// Main navigation
@Composable
fun ContactApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "contacts"
    ) {
        composable("contacts") {
            ContactListScreen(
                onContactClick = { userId ->
                    navController.navigate("details/$userId")
                }
            )
        }

        composable("details/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments
                ?.getString("userId")
                ?.toIntOrNull()

            ContactDetailsScreen(
                userId = userId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

// Screen 1: Contact list
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    onContactClick: (Int) -> Unit
) {
    var uiState by remember {
        mutableStateOf<UsersUiState>(UsersUiState.Loading)
    }

    LaunchedEffect(Unit) {
        uiState = try {
            val users = RetrofitInstance.api.getUsers()
            UsersUiState.Success(users)
        } catch (e: Exception) {
            UsersUiState.Error(
                e.localizedMessage ?: "Unable to load contacts."
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts") }
            )
        }
    ) { paddingValues ->

        when (val state = uiState) {

            UsersUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(Modifier.height(12.dp))

                        Text("Loading contacts...")
                    }
                }
            }

            is UsersUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: ${state.message}"
                    )
                }
            }

            is UsersUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    items(
                        items = state.users,
                        key = { it.id }
                    ) { user ->
                        ContactRow(
                            user = user,
                            onClick = {
                                onContactClick(user.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

// Individual contact row
@Composable
fun ContactRow(
    user: User,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = user.name,
                fontWeight = FontWeight.SemiBold
            )
        },
        supportingContent = {
            Text(user.email)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )

    HorizontalDivider()
}

// Screen 2: Contact details
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(
    userId: Int?,
    onBack: () -> Unit
) {
    var user by remember(userId) {
        mutableStateOf<User?>(null)
    }

    var errorMessage by remember(userId) {
        mutableStateOf<String?>(null)
    }

    var loading by remember(userId) {
        mutableStateOf(true)
    }

    LaunchedEffect(userId) {
        if (userId == null) {
            errorMessage = "Invalid user ID."
            loading = false
            return@LaunchedEffect
        }

        try {
            user = RetrofitInstance.api.getUser(userId)
        } catch (e: Exception) {
            errorMessage =
                e.localizedMessage ?: "Unable to load contact."
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Contact Details")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Text(
                    text = "Error: $errorMessage",
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(24.dp)
                )
            }

            user != null -> {
                ContactDetails(
                    user = user!!,
                    modifier = Modifier
                        .padding(paddingValues)
                )
            }
        }
    }
}

// Displays complete user information
@Composable
fun ContactDetails(
    user: User,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineMedium
        )

        HorizontalDivider()

        Text(
            "Personal Information",
            style = MaterialTheme.typography.titleMedium
        )

        DetailRow("ID", user.id.toString())
        DetailRow("Name", user.name)
        DetailRow("Username", user.username)
        DetailRow("Email", user.email)

        Text(
            text = "Phone",
            fontWeight = FontWeight.Bold
        )

        Text(
            text = user.phone,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                dialPhoneNumber(
                    context = context,
                    phoneNumber = user.phone
                )
            }
        )

        DetailRow("Website", user.website)

        HorizontalDivider()

        Text(
            "Address",
            style = MaterialTheme.typography.titleMedium
        )

        DetailRow("Street", user.address.street)
        DetailRow("Suite", user.address.suite)
        DetailRow("City", user.address.city)
        DetailRow("Zip Code", user.address.zipcode)
        DetailRow("Latitude", user.address.geo.lat)
        DetailRow("Longitude", user.address.geo.lng)

        HorizontalDivider()

        Text(
            "Company",
            style = MaterialTheme.typography.titleMedium
        )

        DetailRow("Company Name", user.company.name)
        DetailRow("Catch Phrase", user.company.catchPhrase)
        DetailRow("Business", user.company.bs)
    }
}

// Reusable label and value component
@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value
        )
    }
}

// Open phone dialer without placing a call
fun dialPhoneNumber(
    context: Context,
    phoneNumber: String
) {
    val phoneUri = Uri.fromParts("tel", phoneNumber, null)

    val intent = Intent(
        Intent.ACTION_DIAL,
        phoneUri
    )

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No phone dialer available on this device.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
