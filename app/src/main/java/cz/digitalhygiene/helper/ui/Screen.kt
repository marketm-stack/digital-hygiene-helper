package cz.digitalhygiene.helper.ui

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object BlockRules : Screen("block_rules")
    object Suggestions : Screen("suggestions")
}
