
package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cz.utb.meteodenik.MestaViewModel
import cz.utb.meteodenik.ui.SeznamMestObrazovka
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.detail.DetailViewModel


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

            //val destinace = backStackEntry.toRoute<Detail>()

            val detailViewModel: DetailViewModel =
                viewModel(backStackEntry)

            val seznamEntry = remember(backStackEntry) {
                navController.getBackStackEntry<Seznam>()
            }

            val mestaViewModel: MestaViewModel =
                viewModel(seznamEntry)

            val uiState = mestaViewModel.uiState.collectAsStateWithLifecycle()

            val mesto = uiState.value.mesta.firstOrNull {
                it.id == detailViewModel.mestoId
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
