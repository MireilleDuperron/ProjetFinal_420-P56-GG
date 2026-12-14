package gg.techinfo.p56.ui.profils

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.data.local.Role
import gg.techinfo.p56.util.chargerBitmap
import gg.techinfo.p56.util.encodeJpegToBase64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun EcranFormulaireProfil(
    viewModel: ProfilFormViewModel,
    onTermine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formulaire by viewModel.formulaire.collectAsStateWithLifecycle()
    FormulaireProfilContenu(
        formulaire = formulaire,
        onNom = viewModel::modifierNom,
        onRole = viewModel::basculerRole,
        onPhoto = viewModel::definirPhoto,
        onSauvegarder = { viewModel.sauvegarder(onTermine) },
        onAnnuler = onTermine,
        modifier = modifier,
    )
}

@Composable
fun FormulaireProfilContenu(
    formulaire: FormulaireProfil,
    onNom: (String) -> Unit,
    onRole: (Role) -> Unit,
    onPhoto: (String) -> Unit,
    onSauvegarder: () -> Unit,
    onAnnuler: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contexte = LocalContext.current
    val portee = rememberCoroutineScope()

    // Appareil photo : TakePicturePreview ne demande aucune permission (comme l'exemple du professeur)
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) portee.launch(Dispatchers.Default) { onPhoto(encodeJpegToBase64(bitmap)) }
    }
    // Galerie : sélecteur de photos du système, sans permission non plus
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            portee.launch(Dispatchers.IO) {
                chargerBitmap(contexte, uri)?.let { onPhoto(encodeJpegToBase64(it)) }
            }
        }
    }

    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PhotoProfil(formulaire.photo, taille = 140.dp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { camera.launch(null) }) { Text("Prendre une photo") }
                OutlinedButton(onClick = {
                    galerie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galerie") }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = formulaire.nom,
                onValueChange = onNom,
                label = { Text("Nom") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            Text("Rôles", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
            Role.values().forEach { role ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = role in formulaire.roles,
                            role = androidx.compose.ui.semantics.Role.Checkbox,
                            onValueChange = { onRole(role) },
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = role in formulaire.roles, onCheckedChange = null)
                    Text(role.libelle, Modifier.padding(start = 12.dp))
                }
            }

            if (!formulaire.estValide) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Un nom, une photo et au moins un rôle sont obligatoires.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                OutlinedButton(onClick = onAnnuler) { Text("Annuler") }
                Button(onClick = onSauvegarder, enabled = formulaire.estValide) { Text("Sauvegarder") }
            }
        }
    }
}