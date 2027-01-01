/**
 *
 * Copyright 2019-2025 Bharath Vishal G.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 **/

package com.bharathvishal.sensorlistusingwearablerecyclerview.Activities

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.wear.ambient.AmbientModeSupport
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScrollProgress
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.bharathvishal.sensorlistusingwearablerecyclerview.Utilities.InfoUtilities
import com.bharathvishal.sensorlistusingwearablerecyclerview.theme.Material3AppTheme
import com.bharathvishal.wearablerecyclerviewsample.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

class MainActivityCompose : AppCompatActivity(), AmbientModeSupport.AmbientCallbackProvider {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Material3AppTheme {
                SensorListApp()
            }
        }

        AmbientModeSupport.attach(this)
    }

    override fun getAmbientCallback(): AmbientModeSupport.AmbientCallback =
        object : AmbientModeSupport.AmbientCallback() {}
}

private data class SensorItem(val name: String, val vendor: String)

@Composable
private fun SensorListApp() {
    val context = LocalContext.current.applicationContext

    //null while the sensors are loading
    val sensors by produceState<List<SensorItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.Default) {
            InfoUtilities.getSensorDetails(context).map { SensorItem(it.name, it.vendor) }
        }
    }

    AppScaffold {
        SensorListScreen(sensors)
    }
}

@Composable
private fun SensorListScreen(
    sensors: List<SensorItem>?,
    listState: TransformingLazyColumnState = rememberTransformingLazyColumnState()
) {
    ScreenScaffold(
        scrollIndicator = {
            //Leave the indicator out of scrolling screenshots
            if (!LocalScrollCaptureInProgress.current) {
                ScrollIndicator(
                    state = listState,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    ) { contentPadding ->
        if (sensors == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val layoutDirection = LocalLayoutDirection.current

            SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
                val header = subcompose("header") { SensorListHeader() }
                    .first()
                    .measure(constraints.copy(minHeight = 0))
                val headerHeight = header.height.toDp()

                val cards = subcompose("cards") {
                    SensorCardList(
                        sensors = sensors,
                        listState = listState,
                        contentPadding = PaddingValues(
                            start = contentPadding.calculateStartPadding(layoutDirection),
                            top = headerHeight,
                            end = contentPadding.calculateEndPadding(layoutDirection),
                            bottom = contentPadding.calculateBottomPadding()
                        )
                    )
                }.first().measure(constraints)

                layout(constraints.maxWidth, constraints.maxHeight) {
                    cards.place(0, 0)
                    //Drawn over the cards, so they fade out as they scroll behind it
                    header.place(0, 0)
                }
            }
        }
    }
}

@Composable
private fun SensorCardList(
    sensors: List<SensorItem>,
    listState: TransformingLazyColumnState,
    contentPadding: PaddingValues
) {
    val transformationSpec = rememberTransformationSpec()

    TransformingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding
    ) {
        if (sensors.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.no_sensors_on_your_wearable_device),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(sensors) { sensor ->
            TitleCard(
                title = {
                    Text(
                        text = sensor.name,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val scale = centerZoomScale(scrollProgress)
                        scaleX = scale
                        scaleY = scale
                    }
                    .transformedHeight(this, transformationSpec)
                    .minimumVerticalContentPadding(
                        top = 0.dp,
                        bottom = CardDefaults.minimumVerticalListContentPadding
                    )
                    .heightIn(min = 1.dp),
                transformation = SurfaceTransformation(transformationSpec)
            ) {
                Text(
                    text = sensor.vendor,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

//Scale of the cards at the top and bottom edges of the screen
private const val EDGE_CARD_SCALE = 0.8f

//Full size in the middle of the screen, shrinking evenly to EDGE_CARD_SCALE at the edges
private fun centerZoomScale(progress: TransformingLazyColumnItemScrollProgress): Float {
    val cardCenter = (progress.topOffsetFraction + progress.bottomOffsetFraction) / 2f
    //The position isn't known until the card has been placed
    if (cardCenter.isNaN()) return 1f
    val distanceFromCenter = (abs(cardCenter - 0.5f) * 2f).coerceIn(0f, 1f)
    return lerp(1f, EDGE_CARD_SCALE, distanceFromCenter)
}

@Composable
private fun SensorListHeader() {
    val background = MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to background,
                    0.56f to background,
                    0.77f to background.copy(alpha = 0.9f),
                    1f to background.copy(alpha = 0f)
                )
            )
            .padding(top = 26.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.sensor_info_frg),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = stringResource(R.string.sensor_list),
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@WearPreviewDevices
@Composable
private fun SensorListScrolledPreview() {
    Material3AppTheme(dynamicColor = false) {
        AppScaffold {
            SensorListScreen(
                sensors = List(10) { SensorItem("Sensor ${it + 1}", "Sample vendor") },
                listState = rememberTransformingLazyColumnState(initialAnchorItemIndex = 4)
            )
        }
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun SensorListPreview() {
    Material3AppTheme(dynamicColor = false) {
        AppScaffold {
            SensorListScreen(
                listOf(
                    SensorItem("Accelerometer", "Sample vendor"),
                    SensorItem("Gyroscope", "Sample vendor"),
                    SensorItem("Heart rate sensor", "Sample vendor")
                )
            )
        }
    }
}
