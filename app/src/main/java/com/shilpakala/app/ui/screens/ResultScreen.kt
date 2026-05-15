package com.shilpakala.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shilpakala.app.data.ProductData
import com.shilpakala.app.ui.theme.*
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "catalog")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    data: ProductData,
    onHome: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Portfolio", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onHome) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = Orange600)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Row(modifier = Modifier.padding(16.dp).background(Color.White).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { 
                        scope.launch {
                            saveToCatalog(context, data)
                            onHome()
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange600)
                ) {
                    Text("Save to Catalog", fontWeight = FontWeight.Bold)
                }
                
                OutlinedButton(
                    onClick = { shareProduct(context, data) },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Orange600),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Orange600))
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(scrollState)
        ) {
            // Hero Image
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.2f)) {
                AsyncImage(
                    model = data.imageSrc,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Overlay Badge
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).clip(RoundedCornerShape(8.dp)).background(Orange600).padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("₹${data.price}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            // Details Section
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = data.name,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Stone900
                    )
                )
                
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Handcrafted with ", style = MaterialTheme.typography.bodySmall, color = Stone500)
                    Text(text = data.woodType, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Orange600)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Artisan Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Stone50)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("MEET THE ARTISAN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Stone500)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(data.artisanName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Stone800)
                        Text(data.artisanAddress, style = MaterialTheme.typography.bodySmall, color = Stone500)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(data.artisanMobile, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Orange600)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Description
                Text("Product Story", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Stone800)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = data.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 24.sp,
                        color = Stone600
                    )
                )
            }
        }
    }
}

private suspend fun saveToCatalog(context: Context, data: ProductData) {
    val catalogKey = stringPreferencesKey("catalog_items")
    val id = data.id ?: UUID.randomUUID().toString()
    val itemWithId = data.copy(id = id)
    
    context.dataStore.edit { prefs ->
        val currentJson = prefs[catalogKey] ?: "[]"
        val items = Json.decodeFromString<List<ProductData>>(currentJson).toMutableList()
        items.add(0, itemWithId)
        prefs[catalogKey] = Json.encodeToString(items)
    }
}

private fun shareProduct(context: Context, data: ProductData) {
    val shareText = "Check out this beautiful handcrafted piece: ${data.name}\n\nBy Artisan: ${data.artisanName}\nPrice: ₹${data.price}\n\n${data.description}"
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, null)
    context.startActivity(shareIntent)
}
