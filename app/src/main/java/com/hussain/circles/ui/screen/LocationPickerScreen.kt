package com.hussain.circles.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerScreen(
    onLocationSelected: (name: String, lat: Double, lng: Double) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var predictions by remember { mutableStateOf<List<AutocompletePrediction>>(emptyList()) }
    var markerVisible by remember { mutableStateOf(false) }
    val markerState = rememberMarkerState()
    var selectedName by remember { mutableStateOf("") }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(20.0, 0.0), 2f)
    }

    val placesClient = remember {
        runCatching { Places.createClient(context) }.getOrNull()
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            flyToCurrentLocation(context, scope, cameraPositionState, markerState) { name ->
                selectedName = name; searchQuery = name; markerVisible = true
            }
        }
    }

    fun searchPlaces(query: String) {
        val client = placesClient ?: return
        if (query.length < 2) { predictions = emptyList(); return }
        runCatching {
            val req = FindAutocompletePredictionsRequest.builder().setQuery(query).build()
            client.findAutocompletePredictions(req)
                .addOnSuccessListener { predictions = it.autocompletePredictions }
                .addOnFailureListener { predictions = emptyList() }
        }
    }

    fun pickPrediction(pred: AutocompletePrediction) {
        val client = placesClient ?: return
        val req = FetchPlaceRequest.newInstance(pred.placeId, listOf(Place.Field.LAT_LNG, Place.Field.NAME))
        client.fetchPlace(req).addOnSuccessListener { resp ->
            val latLng = resp.place.latLng ?: return@addOnSuccessListener
            markerState.position = latLng
            markerVisible = true
            selectedName = resp.place.name ?: pred.getPrimaryText(null).toString()
            searchQuery = selectedName
            predictions = emptyList()
            scope.launch { cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(latLng, 15f)) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pick Location") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                actions = {
                    if (markerVisible) {
                        TextButton(onClick = {
                            val pos = markerState.position
                            onLocationSelected(
                                selectedName.ifEmpty { "%.5f, %.5f".format(pos.latitude, pos.longitude) },
                                pos.latitude,
                                pos.longitude
                            )
                        }) { Text("Confirm") }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapLongClick = { latLng ->
                    markerState.position = latLng
                    markerVisible = true
                    predictions = emptyList()
                    scope.launch {
                        selectedName = reverseGeocode(context, latLng.latitude, latLng.longitude)
                        searchQuery = selectedName
                    }
                }
            ) {
                if (markerVisible) {
                    Marker(
                        state = markerState,
                        draggable = true,
                        onDragEnd = { _ ->
                            scope.launch {
                                val pos = markerState.position
                                selectedName = reverseGeocode(context, pos.latitude, pos.longitude)
                                searchQuery = selectedName
                            }
                        }
                    )
                }
            }

            // Search bar overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it; searchPlaces(it) },
                    placeholder = { Text("Search for a place…") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = ""; predictions = emptyList() }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                if (predictions.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        predictions.take(5).forEach { pred ->
                            ListItem(
                                headlineContent = {
                                    Text(pred.getPrimaryText(null).toString(), fontWeight = FontWeight.Medium)
                                },
                                supportingContent = {
                                    Text(pred.getSecondaryText(null).toString(), maxLines = 1)
                                },
                                leadingContent = { Icon(Icons.Default.LocationOn, null) },
                                modifier = Modifier.clickable { pickPrediction(pred) }
                            )
                            HorizontalDivider()
                        }
                    }
                }

                if (!markerVisible) {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                        )
                    ) {
                        Text(
                            "Search for a place above, or long-press on the map to drop a pin.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // My location FAB
            FloatingActionButton(
                onClick = {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        flyToCurrentLocation(context, scope, cameraPositionState, markerState) { name ->
                            selectedName = name; searchQuery = name; markerVisible = true
                        }
                    } else {
                        locationPermLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.MyLocation, "My location", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun flyToCurrentLocation(
    context: Context,
    scope: kotlinx.coroutines.CoroutineScope,
    cameraPositionState: CameraPositionState,
    markerState: MarkerState,
    onName: (String) -> Unit
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.lastLocation.addOnSuccessListener { location ->
        location ?: return@addOnSuccessListener
        val latLng = LatLng(location.latitude, location.longitude)
        markerState.position = latLng
        scope.launch {
            onName(reverseGeocode(context, location.latitude, location.longitude))
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
        }
    }
}

private suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String =
    withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            cont.resume(
                                addresses.firstOrNull()?.getAddressLine(0)
                                    ?: "%.5f, %.5f".format(lat, lng)
                            )
                        }
                        override fun onError(msg: String?) {
                            cont.resume("%.5f, %.5f".format(lat, lng))
                        }
                    })
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)
                    ?.firstOrNull()?.getAddressLine(0)
                    ?: "%.5f, %.5f".format(lat, lng)
            }
        }.getOrDefault("%.5f, %.5f".format(lat, lng))
    }
