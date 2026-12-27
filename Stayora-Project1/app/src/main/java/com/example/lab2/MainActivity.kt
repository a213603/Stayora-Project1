package com.example.lab2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.annotation.DrawableRes
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lab2.ui.theme.Lab2Theme

private val Pink = Color(0xFFC987A4)
private val DarkPink = Color(0xFF75465F)
private val LightPink = Color(0xFFF4DCE5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Lab2Theme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val stayoraViewModel: StayoraViewModel = viewModel()

                val showBottomBar = stayoraViewModel.isLoggedIn &&
                        currentRoute != "login" && currentRoute != "register"

                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (showBottomBar) Modifier.padding(bottom = 72.dp)
                                else Modifier
                            )
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = stayoraViewModel,
                                onLoginSuccess = {
                                    navController.navigate("explore") {
                                        popUpTo("login") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onRegisterClick = {
                                    navController.navigate("register")
                                }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                viewModel = stayoraViewModel,
                                onRegisterSuccess = {
                                    navController.navigate("explore") {
                                        popUpTo("login") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onLoginClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("explore") {
                            Greeting(
                                name = "Stayora",
                                viewModel = stayoraViewModel,
                                onViewAllClick = { city ->
                                    navController.navigate("cityListings/$city")
                                }
                            )
                        }

                        composable("transport") {
                            TransportScreen()
                        }

                        composable("cityListings/{city}") { backStackEntry ->
                            val city = backStackEntry.arguments?.getString("city") ?: "Melaka"
                            CityListingsScreen(
                                city = city,
                                viewModel = stayoraViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable("priceCalculator") {
                            PriceCalculatorScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("saved") {
                            SavedScreen(
                                viewModel = stayoraViewModel,
                                onExploreClick = {
                                    navController.navigate("explore") {
                                        popUpTo("explore") { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                viewModel = stayoraViewModel,
                                onLogoutClick = {
                                    stayoraViewModel.logout()
                                    navController.navigate("login") {
                                        popUpTo("explore") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }

                    if (showBottomBar) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color(0xFFFDF7F8))
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(
                                Triple("⌕", "Explore", "explore"),
                                Triple("♧", "Transport", "transport"),
                                Triple("▤", "Calculator", "priceCalculator"),
                                Triple("♡", "Saved", "saved"),
                                Triple("♙", "Profile", "profile")
                            ).forEach { (symbol, label, route) ->
                                Column(
                                    modifier = Modifier.clickable {
                                        if (currentRoute != route) {
                                            navController.navigate(route) {
                                                popUpTo("explore") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = symbol,
                                        fontSize = 23.sp,
                                        color = if (currentRoute == route) DarkPink else Color.Gray
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        color = if (currentRoute == route) DarkPink else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// EXPLORE SCREEN
// --------------------------------------------------

@Composable
fun Greeting(
    name: String,
    viewModel: StayoraViewModel,
    modifier: Modifier = Modifier,
    onViewAllClick: (String) -> Unit = {}
) {
    var searchText by remember { mutableStateOf("") }
    var searchedLocation by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DarkPink
            )

            Text(
                text = "A213603",
                fontSize = 12.sp,
                color = DarkPink
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = {
                Text(
                    "⌕  Find your perfect stay...",
                    color = DarkPink
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LightPink,
                unfocusedContainerColor = LightPink,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = DarkPink,
                focusedTextColor = DarkPink,
                unfocusedTextColor = DarkPink
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                searchedLocation = searchText.trim()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Pink,
                contentColor = Color.White
            )
        ) {
            Text("Search Stays")
        }

        if (searchedLocation.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing stays in $searchedLocation",
                    color = DarkPink,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "← Back to Home",
                    color = Pink,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        searchText = ""
                        searchedLocation = ""
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))


        Spacer(modifier = Modifier.height(12.dp))

        Spacer(modifier = Modifier.height(16.dp))

        if (
            searchedLocation.isNotBlank() &&
            !listOf("Melaka", "Cyberjaya", "Putrajaya").any {
                it.contains(searchedLocation, ignoreCase = true)
            }
        ) {
            Text(
                text = "No stays found in $searchedLocation.",
                fontSize = 16.sp,
                color = DarkPink
            )
        }

        if (
            searchedLocation.isBlank() ||
            "Melaka".contains(searchedLocation, ignoreCase = true)
        ) {
            StaySection(
                title = "Stays in Melaka",
                viewModel = viewModel,
                onSeeAllClick = { onViewAllClick("Melaka") },
                stays = listOf(
                    StayInfo(
                        "Apartment in Melaka",
                        "320",
                        "4.9",
                        "Cozy apartment with WiFi, air conditioning and parking.",
                        R.drawable.melakaapartment,
                        nearestStation = "Melaka Sentral Bus Terminal",
                        transportType = "Bus",
                        distanceKm = "0.8 km",
                        walkingMinutes = "10 min"
                    ),
                    StayInfo(
                        "Villa in Melaka",
                        "410",
                        "4.8",
                        "Private villa with swimming pool and spacious living area.",
                        R.drawable.melakavilla,
                        true,
                        nearestStation = "Melaka Sentral Bus Terminal",
                        transportType = "Bus",
                        distanceKm = "1.2 km",
                        walkingMinutes = "15 min"
                    )
                )
            )
        }

        if (
            searchedLocation.isBlank() ||
            "Cyberjaya".contains(searchedLocation, ignoreCase = true)
        ) {
            StaySection(
                title = "Explore Cyberjaya",
                viewModel = viewModel,
                onSeeAllClick = { onViewAllClick("Cyberjaya") },
                stays = listOf(
                    StayInfo(
                        "Loft in Cyberjaya",
                        "290",
                        "4.7",
                        "Modern loft with comfortable workspace and WiFi.",
                        R.drawable.cyberjayaloft,
                        true,
                        nearestStation = "Cyberjaya City Centre MRT",
                        transportType = "MRT",
                        distanceKm = "0.7 km",
                        walkingMinutes = "9 min"
                    ),
                    StayInfo(
                        "Studio in Cyberjaya",
                        "305",
                        "4.9",
                        "Minimalist studio perfect for a relaxing city stay.",
                        R.drawable.cyberjayastudio,
                        nearestStation = "Cyberjaya City Centre MRT",
                        transportType = "MRT",
                        distanceKm = "1.0 km",
                        walkingMinutes = "12 min"
                    )
                )
            )
        }

        if (
            searchedLocation.isBlank() ||
            "Putrajaya".contains(searchedLocation, ignoreCase = true)
        ) {
            StaySection(
                title = "Stay in Putrajaya",
                viewModel = viewModel,
                onSeeAllClick = { onViewAllClick("Putrajaya") },
                stays = listOf(
                    StayInfo(
                        "Apartment in Putrajaya",
                        "350",
                        "4.8",
                        "Comfortable apartment near Putrajaya attractions.",
                        R.drawable.putrajayaapartment,
                        nearestStation = "Putrajaya Sentral MRT",
                        transportType = "MRT",
                        distanceKm = "0.6 km",
                        walkingMinutes = "8 min"
                    ),
                    StayInfo(
                        "Suite in Putrajaya",
                        "390",
                        "4.9",
                        "Elegant suite with modern facilities and city views.",
                        R.drawable.putrajayasuite,
                        nearestStation = "Putrajaya Sentral MRT",
                        transportType = "MRT",
                        distanceKm = "0.9 km",
                        walkingMinutes = "11 min"
                    )
                )
            )
        }
    }
}

// --------------------------------------------------
// CITY LISTINGS SCREEN
// --------------------------------------------------

@Composable
fun CityListingsScreen(
    city: String,
    viewModel: StayoraViewModel,
    onBackClick: () -> Unit
) {
    val cityStays = getSampleStaysForCity(city)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontSize = 30.sp,
                color = DarkPink,
                modifier = Modifier
                    .clickable { onBackClick() }
                    .padding(end = 12.dp)
            )
            Column {
                Text(
                    text = "Stays in $city",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )
                Text(
                    text = "${cityStays.size} places to explore",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        cityStays.chunked(2).forEach { rowStays ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowStays.forEach { stay ->
                    StayCard(
                        stay = stay,
                        viewModel = viewModel,
                        title = stay.title,
                        price = "RM ${stay.price}",
                        rating = stay.rating,
                        description = stay.description,
                        imageRes = stay.imageRes,
                        modifier = Modifier.weight(1f),
                        guestFavorite = stay.guestFavorite,
                        nearestStation = stay.nearestStation,
                        transportType = stay.transportType,
                        distanceKm = stay.distanceKm,
                        walkingMinutes = stay.walkingMinutes
                    )
                }
                if (rowStays.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Text(
            text = "Note: All additional listings are sample/demo entries. You can replace their images and details with your own content.",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

fun getSampleStaysForCity(city: String): List<StayInfo> = when (city) {
    "Melaka" -> listOf(
        StayInfo(
            "Apartment in Melaka", "320", "4.9",
            "Cozy apartment with WiFi, air conditioning and parking.",
            R.drawable.melakaapartment,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "0.8 km", walkingMinutes = "10 min"
        ),
        StayInfo(
            "Villa in Melaka", "410", "4.8",
            "Private villa with swimming pool and spacious living area.",
            R.drawable.melakavilla, true,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "1.2 km", walkingMinutes = "15 min"
        ),
        StayInfo(
            "Family Stay in Melaka", "280", "4.7",
            "Sample family accommodation with a comfortable living area.",
            R.drawable.melakaapartment,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "1.0 km", walkingMinutes = "12 min"
        ),
        StayInfo(
            "Garden Home in Melaka", "365", "4.8",
            "Sample home-style stay suitable for a small group.",
            R.drawable.melakavilla,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "1.4 km", walkingMinutes = "17 min"
        ),
        StayInfo(
            "Heritage Stay in Melaka", "295", "4.7",
            "Sample heritage-inspired accommodation in Melaka.",
            R.drawable.melakaapartment,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "1.3 km", walkingMinutes = "16 min"
        ),
        StayInfo(
            "Seaside Villa in Melaka", "450", "4.9",
            "Sample villa listing with a spacious family setting.",
            R.drawable.melakavilla,
            nearestStation = "Melaka Sentral Bus Terminal",
            transportType = "Bus", distanceKm = "1.5 km", walkingMinutes = "18 min"
        )
    )

    "Cyberjaya" -> listOf(
        StayInfo(
            "Loft in Cyberjaya", "290", "4.7",
            "Modern loft with comfortable workspace and WiFi.",
            R.drawable.cyberjayaloft, true,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "0.7 km", walkingMinutes = "9 min"
        ),
        StayInfo(
            "Studio in Cyberjaya", "305", "4.9",
            "Minimalist studio perfect for a relaxing city stay.",
            R.drawable.cyberjayastudio,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "1.0 km", walkingMinutes = "12 min"
        ),
        StayInfo(
            "Modern Apartment in Cyberjaya", "340", "4.8",
            "Sample modern apartment with a practical layout.",
            R.drawable.cyberjayaloft,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "0.9 km", walkingMinutes = "11 min"
        ),
        StayInfo(
            "Cozy Home in Cyberjaya", "375", "4.9",
            "Sample home-style accommodation for a relaxing stay.",
            R.drawable.cyberjayastudio,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "1.1 km", walkingMinutes = "13 min"
        ),
        StayInfo(
            "Sky Residence in Cyberjaya", "395", "4.8",
            "Sample high-rise residence with a modern interior.",
            R.drawable.cyberjayaloft,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "1.2 km", walkingMinutes = "14 min"
        ),
        StayInfo(
            "Family Apartment in Cyberjaya", "360", "4.7",
            "Sample apartment listing for a family stay.",
            R.drawable.cyberjayastudio,
            nearestStation = "Cyberjaya City Centre MRT",
            transportType = "MRT", distanceKm = "1.0 km", walkingMinutes = "12 min"
        )
    )

    else -> listOf(
        StayInfo(
            "Apartment in Putrajaya", "350", "4.8",
            "Comfortable apartment near Putrajaya attractions.",
            R.drawable.putrajayaapartment,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "0.6 km", walkingMinutes = "8 min"
        ),
        StayInfo(
            "Suite in Putrajaya", "390", "4.9",
            "Elegant suite with modern facilities and city views.",
            R.drawable.putrajayasuite,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "0.9 km", walkingMinutes = "11 min"
        ),
        StayInfo(
            "City Apartment in Putrajaya", "330", "4.7",
            "Sample apartment with convenient access around the city.",
            R.drawable.putrajayaapartment,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "0.8 km", walkingMinutes = "10 min"
        ),
        StayInfo(
            "Comfort Suite in Putrajaya", "420", "4.9",
            "Sample suite with a comfortable and spacious interior.",
            R.drawable.putrajayasuite,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "1.1 km", walkingMinutes = "14 min"
        ),
        StayInfo(
            "Lakeview Apartment in Putrajaya", "370", "4.8",
            "Sample apartment listing with a relaxing city atmosphere.",
            R.drawable.putrajayaapartment,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "1.0 km", walkingMinutes = "12 min"
        ),
        StayInfo(
            "Premium Stay in Putrajaya", "440", "4.9",
            "Sample premium suite with a spacious interior.",
            R.drawable.putrajayasuite,
            nearestStation = "Putrajaya Sentral MRT",
            transportType = "MRT", distanceKm = "1.2 km", walkingMinutes = "15 min"
        )
    )
}

fun getAllSampleStays(): List<StayInfo> =
    listOf("Melaka", "Cyberjaya", "Putrajaya").flatMap { city ->
        getSampleStaysForCity(city)
    }

data class StayInfo(
    val title: String,
    val price: String,
    val rating: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val guestFavorite: Boolean = false,
    val nearestStation: String = "Not provided",
    val transportType: String = "Not provided",
    val distanceKm: String = "Not provided",
    val walkingMinutes: String = "Not provided"
)

@Composable
fun StaySection(
    title: String,
    viewModel: StayoraViewModel,
    stays: List<StayInfo>,
    onSeeAllClick: () -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPink
            )

            Text(
                text = "→",
                fontSize = 24.sp,
                color = DarkPink,
                modifier = Modifier
                    .clickable { onSeeAllClick() }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stays.forEach { stay ->
                StayCard(
                    stay = stay,
                    viewModel = viewModel,
                    title = stay.title,
                    price = "RM ${stay.price}",
                    rating = stay.rating,
                    description = stay.description,
                    imageRes = stay.imageRes,
                    modifier = Modifier.weight(1f),
                    guestFavorite = stay.guestFavorite,
                    nearestStation = stay.nearestStation,
                    transportType = stay.transportType,
                    distanceKm = stay.distanceKm,
                    walkingMinutes = stay.walkingMinutes
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun StayCard(
    stay: StayInfo,
    viewModel: StayoraViewModel,
    title: String,
    price: String,
    rating: String,
    description: String,
    @DrawableRes imageRes: Int,
    modifier: Modifier = Modifier,
    guestFavorite: Boolean = false,
    nearestStation: String,
    transportType: String,
    distanceKm: String,
    walkingMinutes: String
) {
    var showDetails by remember { mutableStateOf(false) }
    var showBookingDetails by remember { mutableStateOf(false) }
    var numberOfNights by remember { mutableStateOf("1") }

    Card(
        modifier = modifier.clickable { showDetails = true },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                if (guestFavorite) {
                    Text(
                        text = "Guest favorite",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "$price · ★ $rating",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Tap to view details",
                fontSize = 10.sp,
                color = Pink
            )
        }
    }

    if (showDetails) {
        Dialog(onDismissRequest = { showDetails = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 650.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    if (!showBookingDetails) {
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "$price per night  ·  ★ $rating",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "About this stay",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )
                        Text(
                            text = description,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = LightPink)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Public Transport Access",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Nearest station / stop", nearestStation)
                        DetailRow("Transport type", transportType)
                        DetailRow("Estimated distance", distanceKm)
                        DetailRow("Walking time", walkingMinutes)

                        Spacer(modifier = Modifier.height(18.dp))

                        val isSaved = viewModel.savedAccommodations.any { it.title == stay.title }

                        Button(
                            onClick = {
                                viewModel.toggleSavedAccommodation(stay)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSaved) DarkPink else Pink
                            )
                        ) {
                            Text(if (isSaved) "♥ Saved to My List" else "♡ Save this stay")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                showBookingDetails = true
                                numberOfNights = "1"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPink)
                        ) {
                            Text("View Booking Details")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showDetails = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Close", color = DarkPink)
                        }
                    } else {
                        val nights = numberOfNights.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        val pricePerNight = stay.price.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 0.0
                        val totalPrice = pricePerNight * nights

                        Text(
                            text = "Booking Details",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Review your selected accommodation before making a booking.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = DarkPink)
                        DetailRow("Price per night", price)
                        DetailRow("Rating", "★ $rating")

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = LightPink)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Stay Duration",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = numberOfNights,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 3) {
                                    numberOfNights = input
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Number of nights") },
                            placeholder = { Text("Enter number of nights") }
                        )
                        Text(
                            text = "Enter at least 1 night.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = LightPink)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Estimated Total",
                                    fontSize = 14.sp,
                                    color = DarkPink
                                )
                                Text(
                                    text = "RM ${"%.2f".format(totalPrice)}",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPink
                                )
                                Text(
                                    text = "RM ${"%.2f".format(pricePerNight)} × $nights night(s)",
                                    fontSize = 12.sp,
                                    color = DarkPink
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Public Transport Access",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DetailRow("Nearest station / stop", nearestStation)
                        DetailRow("Transport type", transportType)
                        DetailRow("Estimated distance", distanceKm)
                        DetailRow("Walking time", walkingMinutes)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This is a booking summary only. No reservation or payment will be made in this app.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { showBookingDetails = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to Accommodation Details", color = DarkPink)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showDetails = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DarkPink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// --------------------------------------------------
// PRICE CALCULATOR SCREEN
// --------------------------------------------------

@Composable
fun PriceCalculatorScreen(
    onBackClick: () -> Unit
) {
    val accommodationPrices = getAllSampleStays().map { it.title to it.price.toInt() }

    var selectedStay by remember { mutableStateOf(accommodationPrices.first()) }
    var nightsText by remember { mutableStateOf("1") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val nights = nightsText.toIntOrNull()
    val totalPrice = if (nights != null && nights > 0) {
        selectedStay.second * nights
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Price Calculator",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPink
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Estimate your accommodation cost based on the number of nights.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Select Accommodation",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DarkPink
                        )
                    ) {
                        Text(
                            text = selectedStay.first,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )
                        Text("⌄")
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        accommodationPrices.forEach { stay ->
                            DropdownMenuItem(
                                text = {
                                    Text("${stay.first} — RM ${stay.second}/night")
                                },
                                onClick = {
                                    selectedStay = stay
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Price per Night",
                    fontSize = 14.sp,
                    color = DarkPink
                )

                Text(
                    text = "RM ${selectedStay.second}",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Number of Nights",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nightsText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 3) {
                            nightsText = input
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Enter number of nights") },
                    placeholder = { Text("e.g. 3") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalDivider(color = Pink)

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Estimated Total",
                    fontSize = 16.sp,
                    color = DarkPink
                )

                Text(
                    text = if (totalPrice != null) {
                        "RM ${"%,d".format(totalPrice)}"
                    } else {
                        "Enter a valid number of nights"
                    },
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                if (totalPrice != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "RM ${selectedStay.second} × $nights night(s)",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                selectedStay = accommodationPrices.first()
                nightsText = "1"
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Pink)
        ) {
            Text("Reset Calculator")
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back", color = DarkPink)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Note: This is an estimated accommodation cost. Additional fees, taxes or discounts are not included.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

// --------------------------------------------------
// SAVED STAYS SCREEN
// --------------------------------------------------

@Composable
fun SavedScreen(
    viewModel: StayoraViewModel,
    onExploreClick: () -> Unit
) {
    val savedStays = viewModel.savedAccommodations

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "My Saved Stays",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPink
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Hello, ${viewModel.userProfile.name.ifBlank { "Guest" }}!",
            fontSize = 16.sp,
            color = DarkPink
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Your favourite places, all in one list.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (savedStays.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = LightPink)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "♡",
                        fontSize = 58.sp,
                        color = DarkPink
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No saved stays yet",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPink
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Explore accommodations and tap the save button to keep your favourites here.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = DarkPink
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onExploreClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Pink)
                    ) {
                        Text("Explore Stays")
                    }
                }
            }
        } else {
            Text(
                text = "${savedStays.size} saved accommodation(s)",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(14.dp))

            savedStays.forEach { stay ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                        ) {
                            Image(
                                painter = painterResource(stay.imageRes),
                                contentDescription = stay.title,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )

                            if (stay.guestFavorite) {
                                Text(
                                    text = "Guest favorite",
                                    fontSize = 11.sp,
                                    color = DarkPink,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(9.dp)
                                        .background(
                                            LightPink,
                                            RoundedCornerShape(20.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stay.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "RM ${stay.price} per night  ·  ★ ${stay.rating}",
                            fontSize = 14.sp,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stay.description,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Pink.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "PUBLIC TRANSPORT ACCESS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        DetailRow("Nearest station / stop", stay.nearestStation)
                        DetailRow("Transport type", stay.transportType)
                        DetailRow("Estimated distance", stay.distanceKm)
                        DetailRow("Walking time", stay.walkingMinutes)

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { viewModel.toggleSavedAccommodation(stay) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DarkPink
                            )
                        ) {
                            Text("Remove from Saved")
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// PUBLIC TRANSPORT SCREEN
// --------------------------------------------------

@Composable
fun TransportScreen() {
    val transportStays = getAllSampleStays()

    var searchText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All") }

    val filteredStays = transportStays.filter { stay ->
        val matchesSearch = searchText.isBlank() ||
                stay.title.contains(searchText, ignoreCase = true) ||
                stay.nearestStation.contains(searchText, ignoreCase = true)

        val matchesType = selectedType == "All" ||
                stay.transportType.equals(selectedType, ignoreCase = true)

        matchesSearch && matchesType
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Public Transport",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPink
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Explore accommodation with nearby public transport access.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            label = { Text("Search location or station") },
            leadingIcon = { Text("⌕", fontSize = 20.sp, color = DarkPink) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Transport Type",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkPink
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "MRT", "Bus").forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "${filteredStays.size} accommodation(s) found",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredStays.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LightPink)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No matching transport information found.", color = DarkPink)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Try another location or transport type.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            filteredStays.forEach { stay ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Image(
                            painter = painterResource(stay.imageRes),
                            contentDescription = stay.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(13.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stay.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Text(
                            text = "RM ${stay.price} per night  ·  ★ ${stay.rating}",
                            fontSize = 13.sp,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "PUBLIC TRANSPORT ACCESS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPink
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Nearest station / stop: ${stay.nearestStation}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Transport type: ${stay.transportType}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Estimated distance: ${stay.distanceKm}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Estimated walking time: ${stay.walkingMinutes}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Note: Transport details and walking times are sample estimates for demonstration purposes.",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

// --------------------------------------------------
// PROFILE SCREEN
// --------------------------------------------------

@Composable
fun ProfileScreen(
    viewModel: StayoraViewModel,
    onLogoutClick: () -> Unit
) {
    var name by remember(viewModel.userProfile.name) {
        mutableStateOf(viewModel.userProfile.name)
    }

    var email by remember(viewModel.userProfile.email) {
        mutableStateOf(viewModel.userProfile.email)
    }

    var showSavedMessage by remember { mutableStateOf(false) }

    val displayName = viewModel.userProfile.name.ifBlank { "Traveller" }
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "T"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "My Profile",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPink,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Profile avatar
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(LightPink, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPink
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = displayName,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPink
        )

        Text(
            text = viewModel.userProfile.email,
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Personal information form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Personal Information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Keep your account details up to date.",
                    fontSize = 13.sp,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showSavedMessage = false
                    },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        showSavedMessage = false
                    },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && email.isNotBlank()) {
                            viewModel.updateProfile(name.trim(), email.trim())
                            showSavedMessage = true
                        } else {
                            showSavedMessage = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Pink)
                ) {
                    Text("Save Changes")
                }

                if (showSavedMessage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Profile updated successfully!",
                        fontSize = 13.sp,
                        color = DarkPink
                    )
                } else if (name.isBlank() || email.isBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Name and email cannot be empty.",
                        fontSize = 12.sp,
                        color = DarkPink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // App information
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "About Stayora",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPink
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Stayora helps travellers explore accommodation options and check estimated access to nearby public transport.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Travel smarter. Stay connected.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkPink
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkPink)
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
