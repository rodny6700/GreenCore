package com.greencore.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.greencore.data.Preferencias

@Composable
fun AccountScreen(onCerrarSesion: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    val correoUsuario = auth.currentUser?.email ?: "Sin correo"

    var nombre by remember { mutableStateOf(auth.currentUser?.displayName ?: "") }
    var editandoNombre by remember { mutableStateOf(false) }
    var mensajeGuardado by remember { mutableStateOf<String?>(null) }
    var fotoUri by remember { mutableStateOf(auth.currentUser?.photoUrl) }
    var mostrarSelectorFuente by remember { mutableStateOf(false) }
    var nombreInvernadero by remember { mutableStateOf(Preferencias.obtenerNombreInvernadero(context)) }
    var editandoInvernadero by remember { mutableStateOf(false) }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = CropImageContract()
    ) { resultado ->
        if (resultado.isSuccessful) {
            val uriRecortada = resultado.uriContent
            if (uriRecortada != null) {
                fotoUri = uriRecortada

                val cambios = UserProfileChangeRequest.Builder()
                    .setPhotoUri(uriRecortada)
                    .build()

                auth.currentUser?.updateProfile(cambios)
            }
        }
    }

    val selectorGaleria = rememberLauncherForActivityResult(
        contract = PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectorImagen.launch(
                CropImageContractOptions(
                    uri = uri,
                    cropImageOptions = CropImageOptions(
                        cropShape = CropImageView.CropShape.OVAL,
                        fixAspectRatio = true,
                        aspectRatioX = 1,
                        aspectRatioY = 1,
                        toolbarColor = android.graphics.Color.parseColor("#1A1A1A"),
                        toolbarBackButtonColor = android.graphics.Color.WHITE,
                        toolbarTintColor = android.graphics.Color.WHITE,
                        activityBackgroundColor = android.graphics.Color.parseColor("#1A1A1A"),
                        activityMenuTextColor = android.graphics.Color.WHITE,
                        activityMenuIconColor = android.graphics.Color.WHITE
                    )
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { mostrarSelectorFuente = true },
            contentAlignment = Alignment.Center
        ) {
            if (fotoUri != null) {
                AsyncImage(
                    model = fotoUri,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Text(
            text = "presiona para cambiar foto",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (editandoNombre) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val cambios = UserProfileChangeRequest.Builder()
                        .setDisplayName(nombre)
                        .build()

                    auth.currentUser?.updateProfile(cambios)
                        ?.addOnSuccessListener {
                            mensajeGuardado = "Nombre actualizado"
                            editandoNombre = false
                        }
                        ?.addOnFailureListener {
                            mensajeGuardado = "No se pudo actualizar el nombre"
                        }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = nombre.ifBlank { "Sin nombre" },
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = { editandoNombre = true },
                    modifier = Modifier.align(Alignment.Center).offset(x = 90.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar nombre")
                }
            }
        }

        Text(
            text = correoUsuario,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (editandoInvernadero) {
            OutlinedTextField(
                value = nombreInvernadero,
                onValueChange = { nombreInvernadero = it },
                label = { Text("Nombre del invernadero") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    Preferencias.guardarNombreInvernadero(context, nombreInvernadero)
                    editandoInvernadero = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = nombreInvernadero.ifBlank { "Sin nombre de invernadero" },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = { editandoInvernadero = true },
                    modifier = Modifier.align(Alignment.Center).offset(x = 70.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar nombre del invernadero")
                }
            }
        }

        if (mensajeGuardado != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = mensajeGuardado ?: "")
        }

        Spacer(modifier = Modifier.weight(1f))

        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickableCerrarSesion(auth, onCerrarSesion),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cerrar sesión", style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (mostrarSelectorFuente) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorFuente = false },
            title = { Text("Seleccionar fuente") },
            text = {
                Column {
                    Text(
                        text = "Galería",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                mostrarSelectorFuente = false
                                selectorGaleria.launch(
                                    PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(vertical = 12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarSelectorFuente = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun Modifier.clickableCerrarSesion(
    auth: FirebaseAuth,
    onCerrarSesion: () -> Unit
): Modifier = this.then(
    Modifier.clickable {
        auth.signOut()
        onCerrarSesion()
    }
)