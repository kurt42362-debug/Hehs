package com.ansiklopedi.turkiye.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNav(vm: LibraryViewModel) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") { HomeScreen(vm, nav) }
        composable("category/{id}") { CategoryScreen(vm, nav, it.arguments!!.getString("id")!!) }
        composable("book/{id}") { BookDetailScreen(vm, nav, it.arguments!!.getString("id")!!) }
        composable(
            "reader/{id}/{ch}/{p}",
            arguments = listOf(
                navArgument("ch") { type = NavType.IntType },
                navArgument("p") { type = NavType.IntType },
            ),
        ) { e ->
            val a = e.arguments!!
            ReaderScreen(vm, a.getString("id")!!, a.getInt("ch"), a.getInt("p"), nav)
        }
        composable(
            "search?book={book}",
            arguments = listOf(navArgument("book") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) { SearchScreen(vm, nav, it.arguments?.getString("book")) }
    }
}
