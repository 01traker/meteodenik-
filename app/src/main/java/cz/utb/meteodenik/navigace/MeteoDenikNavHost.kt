
package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cz.utb.meteodenik.MestaViewModel
import cz.utb.meteodenik.ui.SeznamMestObrazovka
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.detail.DetailViewModel
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.StareMesto


import androidx.compose.ui.Modifier
@Composable
fun MeteoDenikNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = Seznam
    ) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onOtevritDetail = { mestoId ->
                    navController.navigate(Detail(mestoId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Detail> { backStackEntry ->

            val detailViewModel: DetailViewModel =
                hiltViewModel(backStackEntry)

            val stav = detailViewModel.uiState
                .collectAsStateWithLifecycle()
                .value

            val mesto = stav.mesto?.let {
                StareMesto(
                    id = it.id,
                    nazev = it.nazev,
                    teplota = stav.pocasi?.teplotaC,
                    zemepisnaSirka = it.sirka,
                    zemepisnaDelka = it.delka,
                    pocasi = stav.pocasi
                )
            }

            DetailObrazovka(
                mesto = mesto,
                onZpet = {
                    navController.popBackStack()
                }
            )
        }
    }
}
