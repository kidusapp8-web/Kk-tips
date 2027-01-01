package com.kktips.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kktips.app.data.Category
import com.kktips.app.data.Favorites
import com.kktips.app.data.NewsItem
import com.kktips.app.data.Repository

private val Teal = Color(0xFF0F766E)

@Composable
fun AppRoot(favorites: Favorites) {
    var tab by remember { mutableStateOf(0) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val news by Repository.newsFlow().collectAsState(initial = emptyList())
    val categories by Repository.categoriesFlow().collectAsState(initial = emptyList())

    val background = Brush.verticalGradient(
        listOf(Color(0xFFE9EEFF), Color(0xFFF3EEFF), Color(0xFFE6F7F3))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .statusBarsPadding()
    ) {
        // Top bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(40.dp),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    searching = !searching
                    if (!searching) query = ""
                }) {
                    Icon(if (searching) Icons.Filled.Close else Icons.Filled.Search, "Search")
                }
                if (searching) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
)
                    )
                } else {
                    Text(
                        when (tab) {
                            0 -> "KK Tips"
                            1 -> "Category"
                            else -> "Favorite"
                        },
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Content
        Box(modifier = Modifier.weight(1f)) {
            val filtered = news.filter {
                query.isBlank() ||
                    it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
            when (tab) {
                0 -> NewsList(filtered, favorites)
                1 -> {
                    if (selectedCategory == null) {
                        CategoryGrid(categories) { selectedCategory = it.name }
                    } else {
                        Column {
                            TextButton(onClick = { selectedCategory = null }) {
                                Text("< Back to categories", color = Teal)
                            }
                            NewsList(
                                filtered.filter { it.category == selectedCategory },
                                favorites
                            )
                        }
                    }
                }
                else -> {
                    val favs = filtered.filter { favorites.isFav(it.id) }
                    if (favs.isEmpty()) EmptyFavorites() else NewsList(favs, favorites)
                }
            }
        }

        // Ad banner
        AdBanner()

        // Bottom tabs
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(36.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TabItem("Recent", tab == 0, if (tab == 0) Icons.Filled.Home else Icons.Outlined.Home) {
                    tab = 0; selectedCategory = null
                }
                TabItem("Category", tab == 1, if (tab == 1) Icons.Filled.GridView else Icons.Outlined.GridView) {
                    tab = 1; selectedCategory = null
                }
                TabItem("Favorite", tab == 2, if (tab == 2) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder) {
                    tab = 2; selectedCategory = null
                }
            }
        }
    }
}

@Composable
private fun RowScope.TabItem(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(if (selected) Color(0xFFBFEEE5) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = if (selected) Teal else Color.DarkGray)
        Text(label, fontSize = 14.sp, color = if (selected) Teal else Color.DarkGray)
    }
}

@Composable
private fun NewsList(list: List<NewsItem>, favorites: Favorites) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(list, key = { it.id }) { item -> NewsCard(item, favorites) }
    }
}
@Composable
private fun CategoryGrid(list: List<Category>, onClick: (Category) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize().padding(12.dp)
    ) {
        gridItems(list) { cat ->
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
                    .clickable { onClick(cat) },
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = cat.imageUrl,
                    contentDescription = cat.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier.padding(8.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xEEFFFFFF)
                ) {
                    Text(
                        cat.name,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.FavoriteBorder,
            null,
            modifier = Modifier.size(120.dp),
            tint = Color.Gray
        )
        Spacer(Modifier.height(16.dp))
        Text("Whoops!", fontSize = 24.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Your favorite list is empty because you don't add any news in the favorite menu.",
            textAlign = TextAlign.Center,
            color = Color.DarkGray
        )
    }
}
