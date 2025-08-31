package com.sticker_picker

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.core.net.toUri

// DataStore para salvar últimas imagens
val Context.dataStore by preferencesDataStore("user_images")

// Objeto para armazenar as chaves do DataStore de forma segura
private object PreferencesKeys {
    val SELECTED_URIS = stringSetPreferencesKey("selected_uris")
}

class MainActivity : ComponentActivity() {

    // Lista de imagens default (coloque na pasta res/drawable)
    private val defaultImages = listOf(
        R.drawable.img_1,
        R.drawable.img_2,
        R.drawable.img_3,
        R.drawable.img_4,
        R.drawable.img_5,
        R.drawable.img_6,
        R.drawable.img_7,
        R.drawable.img_8,
        R.drawable.img_9,
        R.drawable.img_10
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var number by remember { mutableStateOf("3") }
            // Correção: Inicialize com uma lista vazia
            var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
            var sortedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
            var viewingUri by remember { mutableStateOf<Uri?>(null) }

            val scope = rememberCoroutineScope()
            val context = this

            // Tentar carregar últimas imagens salvas
            LaunchedEffect(Unit) {
                val savedUris = loadSelectedUris(context).map { it.toUri() }
                // Correção: Se a lista salva não estiver vazia, use-a. Caso contrário, use as imagens padrão.
                if (savedUris.isNotEmpty()) {
                    selectedUris = savedUris
                } else {
                    selectedUris = defaultImages.map { uriFromDrawable(it) }
                }
            }

            // Photo Picker para Android 13+
            val pickMultipleMedia = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(50)
            ) { uris ->
                if (uris.isNotEmpty()) {
                    selectedUris = uris
                    scope.launch { saveSelectedUris(context, uris.map { it.toString() }) }
                }
            }

            // Permissão para Android <= 12
            val requestPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    val uris = loadAllImages()
                    selectedUris = uris
                    scope.launch { saveSelectedUris(context, uris.map { it.toString() }) }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Número de fotos a sortear") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // --- Linha de botões com a nova adição ---
                Row {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                pickMultipleMedia.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                if (ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.READ_EXTERNAL_STORAGE
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    val uris = loadAllImages()
                                    selectedUris = uris
                                    scope.launch { saveSelectedUris(context, uris.map { it.toString() }) }
                                } else {
                                    requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Selecionar")
                    }

                    Button(
                        onClick = {
                            val n = number.toIntOrNull() ?: 0
                            sortedUris = selectedUris.shuffled().take(n)
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Sortear")
                    }

                    // --- NOVO BOTÃO ---
                    Button(
                        onClick = {
                            // 1. Volta para a lista de imagens padrão
                            selectedUris = defaultImages.map { uriFromDrawable(it) }
                            // 2. Limpa a lista de imagens sorteadas
                            sortedUris = emptyList()
                            // 3. Limpa a seleção salva no DataStore
                            scope.launch { saveSelectedUris(context, emptyList()) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary) // Cor diferente para destaque
                    ) {
                        Text("Limpar")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Imagens Selecionadas (${selectedUris.size}):")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    items(selectedUris) { uri ->
                        Image(
                            painter = rememberAsyncImagePainter(uri),
                            contentDescription = "Imagem selecionada",
                            modifier = Modifier
                                .size(100.dp)
                                .padding(end = 4.dp)
                                .clickable { viewingUri = uri },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn {
                        items(sortedUris) { uri ->
                            Image(
                                painter = rememberAsyncImagePainter(uri),
                                contentDescription = "Imagem sorteada",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(vertical = 4.dp)
                                    .clickable { viewingUri = uri }
                            )
                        }
                    }
                }
            }

            if (viewingUri != null) {
                Dialog(
                    onDismissRequest = { viewingUri = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(modifier = Modifier.fillMaxSize().clickable { viewingUri = null }) {
                        Image(
                            painter = rememberAsyncImagePainter(viewingUri),
                            contentDescription = "Imagem em tela cheia",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }

    private fun uriFromDrawable(resId: Int): Uri {
        return "android.resource://${packageName}/$resId".toUri()
    }

    private fun loadAllImages(): List<Uri> {
        val uris = mutableListOf<Uri>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media._ID)

        contentResolver.query(
            collection, projection, null, null, null
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id
                )
                uris.add(contentUri)
            }
        }
        return uris
    }

    private suspend fun saveSelectedUris(context: Context, uris: List<String>) {
        context.dataStore.edit { prefs ->
            // Se a lista de uris for vazia, remove a chave. Caso contrário, salva.
            if (uris.isEmpty()) {
                prefs.remove(PreferencesKeys.SELECTED_URIS)
            } else {
                prefs[PreferencesKeys.SELECTED_URIS] = uris.toSet()
            }
        }
    }

    private suspend fun loadSelectedUris(context: Context): List<String> {
        val prefs = context.dataStore.data.first()
        return prefs[PreferencesKeys.SELECTED_URIS]?.toList() ?: emptyList()
    }
}