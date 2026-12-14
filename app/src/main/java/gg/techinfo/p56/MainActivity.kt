/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/*
Projet Android Vide pour le cours 420-P56-GG

*/

package gg.techinfo.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import gg.techinfo.p56.ui.FilmsApp
import gg.techinfo.p56.ui.films.FilmsViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel
import gg.techinfo.p56.ui.theme.ProjetFinalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProjetFinalTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

                    val filmsViewModel: FilmsViewModel = viewModel(factory = FilmsViewModel.Factory)

                    val profilsViewModel: ProfilsViewModel = viewModel(factory = ProfilsViewModel.Factory)

                    FilmsApp(navController, filmsViewModel, profilsViewModel)
                }
            }
        }
    }
}