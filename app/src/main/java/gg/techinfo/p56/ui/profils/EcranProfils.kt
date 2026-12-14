package gg.techinfo.p56.ui.profils

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.data.local.Profil
import gg.techinfo.p56.util.decodeBase64ToBitmap

@Composable
fun EcranProfils(
    viewModel: ProfilsViewModel,
    onAjouter: () -> Unit,
    onModifier: (Profil) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profils by viewModel.profils.collectAsStateWithLifecycle()
    ProfilsContenu(profils, onAjouter, onModifier, onSupprimer = viewModel::supprimer, modifier = modifier)
}

@Composable
fun ProfilsContenu(
    profils: List<Profil>,
    onAjouter: () -> Unit,
    onModifier: (Profil) -> Unit,
    onSupprimer: (Profil) -> Unit,
    modifier: Modifier = Modifier,
) {
    // On mémorise seulement l'id (un Int se sauvegarde à la rotation, pas un Profil)
    var idASupprimer by rememberSaveable { mutableStateOf<Int?>(null) }
    val profilASupprimer = profils.firstOrNull { it.id == idASupprimer }

    Box(modifier.fillMaxSize()) {
        if (profils.isEmpty()) {
            Column(
                Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Aucun profil enregistré.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAjouter) { Text("Créer un profil") }
            }
        } else {
            // Adaptive : 1 colonne sur téléphone, 2 ou 3 sur tablette / paysage
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(profils, key = { it.id }) { profil ->
                    CarteProfil(profil, onModifier = { onModifier(profil) }, onSupprimer = { idASupprimer = profil.id })
                }
            }
        }

        FloatingActionButton(
            onClick = onAjouter,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Ajouter un profil")
        }
    }

    if (profilASupprimer != null) {
        AlertDialog(
            onDismissRequest = { idASupprimer = null },
            title = { Text("Supprimer ce profil ?") },
            text = { Text("Le profil « ${profilASupprimer.nom} » sera effacé définitivement.") },
            confirmButton = {
                TextButton(onClick = {
                    onSupprimer(profilASupprimer)
                    idASupprimer = null
                }) { Text("Supprimer") }
            },
            dismissButton = { TextButton(onClick = { idASupprimer = null }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun CarteProfil(profil: Profil, onModifier: () -> Unit, onSupprimer: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PhotoProfil(profil.photo, taille = 64.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(profil.nom, style = MaterialTheme.typography.titleMedium)
                Text(profil.rolesEnTexte, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onModifier) {
                Icon(Icons.Filled.Edit, contentDescription = "Modifier ${profil.nom}")
            }
            IconButton(onClick = onSupprimer) {
                Icon(Icons.Filled.Delete, contentDescription = "Supprimer ${profil.nom}")
            }
        }
    }
}

/** Photo ronde décodée depuis le Base64 ; une icône de personne si la photo est absente ou illisible. */
@Composable
fun PhotoProfil(photo: String, taille: Dp, modifier: Modifier = Modifier) {
    val bitmap = remember(photo) { decodeBase64ToBitmap(photo) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Photo du profil",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(taille).clip(CircleShape),
        )
    } else {
        Box(
            modifier.size(taille).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = "Aucune photo",
                modifier = Modifier.size(taille / 2),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}