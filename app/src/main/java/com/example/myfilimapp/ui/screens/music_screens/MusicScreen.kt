package com.example.myfilimapp.ui.screens.music_screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.myfilimapp.R
import com.example.myfilimapp.model.request.AudioItem
import com.example.myfilimapp.navigation.NavigationScreen
import com.example.myfilimapp.ui.components.CommonText
import com.example.myfilimapp.ui.state.AudioUiState
import com.example.myfilimapp.utility.AppFonts
import com.example.myfilimapp.utility.Utils.Companion.formatTime
import com.example.myfilimapp.viewmodel.PlaybackViewModel

@Composable
fun MusicScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val viewModel: PlaybackViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is AudioUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is AudioUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = state.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = viewModel::refresh) { Text("Retry") }
                }
            }
        }

        is AudioUiState.Success -> {
            LazyColumn(Modifier.fillMaxSize(),contentPadding = PaddingValues(16.dp)) {
                itemsIndexed(state.items, key = { _, item -> item.assetPath }) { index, audio ->
                    AudioRow(
                        audio,
                        onPlay = { uri->
                            navController.navigate(
                                NavigationScreen.MusicPlayerScreen.createRoute(uri,index.toString())
                            ) {
                                popUpTo(NavigationScreen.HomeScreen.route) { inclusive = false }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AudioRow(
    audio: AudioItem,
    onPlay: (String) -> Unit = {},
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{
                onPlay(audio.assetPath)
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

            SubcomposeAsyncImage(
                model = audio.artwork,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            ) {
                when (painter.state) {

                    is AsyncImagePainter.State.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    is AsyncImagePainter.State.Error -> {
                        Image(
                            painter = painterResource(R.drawable.placeholder_moveout),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    else -> {
                        SubcomposeAsyncImageContent()
                    }
                }
            }




        Spacer(modifier = Modifier.width(12.dp))

        Column {
            CommonText(
                text = audio.title,
                 fontSize = 12.sp,
                 fontFamily = AppFonts.fontInterRegular
            )

            CommonText(
                text = audio.artist,
                fontSize = 12.sp,
                fontFamily = AppFonts.fontInterRegular
            )

            CommonText(
                text = audio.durationMs.formatTime(),
                fontSize = 12.sp,
                fontFamily = AppFonts.fontInterRegular
            )
        }
    }
}
