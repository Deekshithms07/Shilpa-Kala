package com.shilpakala.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shilpakala.app.ui.screens.*
import com.shilpakala.app.ui.theme.ShilpaKalaTheme
import com.shilpakala.app.data.ProductData
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShilpaKalaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var capturedImageUri by remember { mutableStateOf<String?>(null) }
    var currentProductData by remember { mutableStateOf<ProductData?>(null) }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onFinish = {
                navController.navigate("home") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("home") {
            HomeScreen(
                onStartCamera = { navController.navigate("camera") },
                onOpenCatalog = { navController.navigate("catalog") },
                onUploadImage = { uri ->
                    capturedImageUri = uri
                    navController.navigate("edit")
                }
            )
        }
        composable("camera") {
            CameraScreen(
                onCapture = { uri ->
                    capturedImageUri = uri
                    navController.navigate("edit")
                },
                onCancel = { navController.popBackStack() }
            )
        }
        composable("edit") {
            capturedImageUri?.let { uri ->
                EditorScreen(
                    initialImageUri = uri,
                    onSave = { data ->
                        currentProductData = data
                        navController.navigate("result")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("result") {
            currentProductData?.let { data ->
                ResultScreen(
                    data = data,
                    onHome = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onBack = {
                        if (data.id != null) {
                            navController.navigate("catalog") {
                                popUpTo("catalog") { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                )
            }
        }
        composable("catalog") {
            CatalogScreen(
                onBack = { navController.popBackStack() },
                onViewItem = { item ->
                    currentProductData = item
                    navController.navigate("result")
                }
            )
        }
    }
}
