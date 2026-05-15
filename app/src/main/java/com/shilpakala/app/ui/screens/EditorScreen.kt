package com.shilpakala.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shilpakala.app.data.ProductData
import com.shilpakala.app.ui.theme.*
import kotlinx.coroutines.launch
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialImageUri: String,
    onSave: (ProductData) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var artisanName by remember { mutableStateOf("") }
    var artisanMobile by remember { mutableStateOf("") }
    var artisanAddress by remember { mutableStateOf("") }
    var woodType by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Product Details", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        if (name.isNotEmpty()) {
                            onSave(ProductData(
                                imageSrc = initialImageUri,
                                name = name,
                                artisanName = artisanName,
                                artisanMobile = artisanMobile,
                                artisanAddress = artisanAddress,
                                woodType = woodType,
                                price = price,
                                description = description
                            ))
                        }
                    }, enabled = name.isNotEmpty()) {
                        Icon(Icons.Default.Check, contentDescription = "Save", tint = if (name.isNotEmpty()) Orange600 else Stone400)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp).background(Color.White)) {
                Button(
                    onClick = {
                        if (name.isNotEmpty()) {
                            onSave(ProductData(
                                imageSrc = initialImageUri,
                                name = name,
                                artisanName = artisanName,
                                artisanMobile = artisanMobile,
                                artisanAddress = artisanAddress,
                                woodType = woodType,
                                price = price,
                                description = description
                            ))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange600),
                    enabled = name.isNotEmpty()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Professional Layout", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Stone50)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview Image
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                AsyncImage(
                    model = initialImageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    contentScale = ContentScale.Crop
                )
            }

            // Form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorField(label = "Product Name*", value = name, onValueChange = { name = it }, placeholder = "e.g. Sandalwood Ganesha")
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        EditorField(label = "Material", value = woodType, onValueChange = { woodType = it }, placeholder = "e.g. Teak Wood")
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        EditorField(label = "Price (₹)", value = price, onValueChange = { price = it }, placeholder = "2500", keyboardType = KeyboardType.Number)
                    }
                }

                EditorField(label = "Artisan Name", value = artisanName, onValueChange = { artisanName = it }, placeholder = "e.g. Ramakrishna")
                EditorField(label = "Mobile Number", value = artisanMobile, onValueChange = { artisanMobile = it }, placeholder = "e.g. +91 9876543210", keyboardType = KeyboardType.Phone)
                EditorField(label = "Address", value = artisanAddress, onValueChange = { artisanAddress = it }, placeholder = "e.g. Channapatna, Karnataka", isTextArea = true)
                
                Spacer(Modifier.height(8.dp))
                Divider(color = Stone100)
                Spacer(Modifier.height(8.dp))

                // AI Section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Catalog AI Description", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Stone500)
                    Button(
                        onClick = { 
                            scope.launch {
                                generateAiDescription(name, woodType, price, artisanName, artisanAddress) { 
                                    description = it
                                    isGenerating = false
                                }
                            }
                            isGenerating = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Orange50, contentColor = Orange600),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                        enabled = !isGenerating && name.isNotEmpty()
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Orange600)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Curator ✨", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("The AI will curate a description here...", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Stone50,
                        unfocusedContainerColor = Stone50,
                        focusedBorderColor = Orange500,
                        unfocusedBorderColor = Stone200
                    )
                )
            }
        }
    }
}

@Composable
fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTextArea: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Stone500)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = !isTextArea,
            minLines = if (isTextArea) 2 else 1,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Stone50,
                unfocusedContainerColor = Stone50,
                focusedBorderColor = Orange500,
                unfocusedBorderColor = Stone200
            )
        )
    }
}

private suspend fun generateAiDescription(
    name: String,
    woodType: String,
    price: String,
    artisanName: String,
    address: String,
    onResult: (String) -> Unit
) {
    val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    val apiKey = "AIzaSyCHwxYoLvVwuKZ1tTwX2gd05rM4xISP9Sw"
    val prompt = "Generate a high-quality product description for $name made of $woodType by artisan $artisanName from $address. Price is ₹$price. Include Title, Short Description, Features and a Tagline."

    try {
        val response: HttpResponse = client.post("https://generativelanguage.googleapis.com/v1/models/gemini-1.5-flash:generateContent?key=$apiKey") {
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject {
                putJsonArray("contents") {
                    addJsonObject {
                        putJsonArray("parts") {
                            addJsonObject {
                                put("text", prompt)
                            }
                        }
                    }
                }
            })
        }
        val body = response.bodyAsText()
        val json = Json.parseToJsonElement(body).jsonObject
        val text = json["candidates"]?.jsonArray?.get(0)?.jsonObject?.get("content")?.jsonObject?.get("parts")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
        onResult(text ?: "$name - A beautifully handcrafted piece.")
    } catch (e: Exception) {
        onResult("$name - A beautifully handcrafted piece made with traditional techniques.")
    } finally {
        client.close()
    }
}
