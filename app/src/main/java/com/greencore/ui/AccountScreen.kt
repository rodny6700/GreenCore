package com.greencore.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

@Composable
fun AccountScreen(onCerrarSesion: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    val correoUsuario = auth.currentUser?.email ?: "Sin correo"

    var nombre by remember { mutableStateOf(auth.currentUser?.displayName ?: "") }
    var editandoNombre by remember { mutableStateOf(false) }
    var mensajeGuardado by remember { mutableStateOf<String?>(null) }
    var fotoUri by remember { mutableStateOf(auth.currentUser?.photoUrl) }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uriSeleccionada: Uri? ->
        if (uriSeleccionada != null) {
            context.contentResolver.takePersistableUriPermission(
                uriSeleccionada,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            fotoUri = uriSeleccionada

            val cambios = UserProfileChangeRequest.Builder()
                .setPhotoUri(uriSeleccionada)
                .build()

            auth.currentUser?.updateProfile(cambios)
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
                .clickable { selectorImagen.launch("image/*") },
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
            text = "Toca para cambiar foto",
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = nombre.ifBlank { "Sin nombre" },
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { editandoNombre = true }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar nombre")
                }
            }
        }

        Text(
            text = correoUsuario,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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