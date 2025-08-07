package com.bavya.learninghub.ui.course

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.bavya.learninghub.R
import com.bavya.learninghub.models.CourseCatalogListItem
import com.bavya.learninghub.models.CourseScreenUiState
import com.bavya.learninghub.models.DayDisplayListItem
import com.bavya.learninghub.models.UnitHeaderListItem
import com.bavya.learninghub.ui.theme.LearningHubTheme
import com.bavya.learninghub.ui.theme.appSpecificColors
import com.bavya.learninghub.utils.formatUnitString

@Composable
fun CourseScreen(
    viewModel: CourseScreenViewModel = hiltViewModel(),
    // Navigation callback from NavHost
    onNavigateToTranscription: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = Unit) {
        viewModel.loadCourseData()
    }
    Scaffold { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = uiState) {
                is CourseScreenUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is CourseScreenUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error: ${state.message}",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is CourseScreenUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Course Header
                        item {
                            CourseHeader(
                                backgroundImageUrl = state.backgroundImageUrl,
                                profileImageUrl = state.profileImageUrl,
                                title = state.courseTitle,
                                subtitle = state.courseSubTitle
                            )
                        }

                        items(
                            items = state.catalogItems,
                            key = { listItem ->
                                when (listItem) {
                                    is CourseCatalogListItem.UnitHeader -> "unit_${listItem.item.unitId}"
                                    is CourseCatalogListItem.DayItem -> "day_${listItem.item.unitId}_${listItem.item.originalId}"
                                }
                            }
                        ) { catalogItem ->
                            when (catalogItem) {
                                is CourseCatalogListItem.UnitHeader -> {
                                    CourseUnitHeader(courseUnit = catalogItem.item)
                                }

                                is CourseCatalogListItem.DayItem -> {
                                    val day = catalogItem.item
                                    CourseItemRow(
                                        dayItemDisplay = day,
                                        isSelected = (day.unitId == state.selectedUnitId && day.originalId == state.selectedDayOriginalId),
                                        onItemClick = { clickedDay ->
                                            viewModel.onDaySelected(
                                                clickedDay.unitId,
                                                clickedDay.originalId
                                            )
                                            onNavigateToTranscription()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun CourseHeader(
    backgroundImageUrl: String,
    profileImageUrl: String,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context = LocalContext.current)
                .data(backgroundImageUrl)
                .crossfade(true)
                .placeholder(R.drawable.course_default_header_background_vector)
                .error(R.drawable.ic_broken_image)
                .build(),
            contentDescription = "Course header page background",
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .padding(top = 150.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(profileImageUrl)
                    .crossfade(true)
                    .error(R.drawable.ic_broken_image)
                    .placeholder(R.drawable.profile_placeholder)
                    .transformations(CircleCropTransformation())
                    .build(),
                contentDescription = "Course header instructor profile picture",
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(CircleShape)
                    .size(100.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,

                )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = appSpecificColors.subtleText
            )
        }
    }

}

@Composable
fun CourseUnitHeader(
    courseUnit: UnitHeaderListItem
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.course_unit_default_icon),
            contentDescription = "Unit header icon",
            tint = appSpecificColors.subtleText,
            modifier = Modifier
                .padding(top = 8.dp)
                .size(40.dp)

        )
        Spacer(modifier = Modifier.height(8.dp))
        val unitId = formatUnitString(courseUnit.unitId)
        Text(
            text = unitId,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = appSpecificColors.subtleText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = courseUnit.unitTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = appSpecificColors.subtleText,
        )
    }
}

@Composable
fun CourseItemRow(
    dayItemDisplay: DayDisplayListItem,
    isSelected: Boolean,
    onItemClick: (DayDisplayListItem) -> Unit
) {
    val dayTextColor = if (isSelected) Color.Blue else appSpecificColors.subtleText
    val lineColor = MaterialTheme.colorScheme.outlineVariant

    var dayNumberTextBottomY by remember { mutableStateOf(0f) }
    var dayNumberTextCenterX by remember { mutableStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top,
    ) {
        // Day XX Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(end = 16.dp)
                .fillMaxHeight()
                .drawBehind {
                    if (dayItemDisplay.hasNextDayInUnit && dayNumberTextBottomY > 0f) {
                        val lineStartX = dayNumberTextCenterX
                        val lineStartY = dayNumberTextBottomY + 2.dp.toPx()
                        val lineEndY = size.height - 1.dp.toPx()

                        if (lineEndY > lineStartY) {
                            drawLine(
                                color = lineColor,
                                start = Offset(lineStartX, lineStartY),
                                end = Offset(lineStartX, lineEndY),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
        )  {
            Text(
                text = "DAY",
                color = dayTextColor,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold

                ),
                modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                text = dayItemDisplay.dayNumberFormatted,
                color = dayTextColor,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.onGloballyPositioned { layoutCoordinates ->
                    val boundsInColumn = layoutCoordinates.boundsInParent()
                    dayNumberTextBottomY = boundsInColumn.bottom
                    dayNumberTextCenterX = boundsInColumn.center.x
                }
            )
        }

        // Course Unit Card
        CourseUnitCard(
            item = dayItemDisplay,
            onItemClick = onItemClick
        )
    }
}

@Composable
fun CourseUnitCard(
    item: DayDisplayListItem,
    onItemClick: (DayDisplayListItem) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick(item) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = appSpecificColors.cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Image on the left
            val imageSize = 75.dp
            val outlinePadding = 5.dp
            val outlineWidth = 2.dp
            val totalSizeWithOutline = imageSize + (outlinePadding * 2) + (outlineWidth * 2)

            Box(
                modifier = Modifier
                    .size(totalSizeWithOutline)
                    .border(
                        width = outlineWidth,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context = LocalContext.current)
                        .data(item.imageUrl)
                        .crossfade(true)
                        .transformations(CircleCropTransformation())
                        .placeholder(R.drawable.profile_placeholder)
                        .error(R.drawable.ic_broken_image)
                        .build(),
                    contentDescription = "Day thumbnail",
                    modifier = Modifier
                        .size(imageSize)
                        .clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .padding(start = 16.dp),

                ) {
                Text(
                    text = item.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    color = appSpecificColors.subtleText,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CourseHeaderPreview() {
    LearningHubTheme {
        CourseHeader(
            title = "바로 써먹는 여행영어 (필수)",
            profileImageUrl = "https://d34af8cfq8hdgo.cloudfront.net/images/courses/thumbnailImageUrl/te_1_thumbnailImage.jpg",
            backgroundImageUrl = "https://d34af8cfq8hdgo.cloudfront.net/images/courses/headerImageUrl/basics_0_headerImage.png",
            subtitle = "with Aurdey & Lana",
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CourseUnitHeaderPreview() {
    LearningHubTheme {
        CourseUnitHeader(
            courseUnit = UnitHeaderListItem(
                unitId = "unit_0",
                unitUserFriendlyId = "Unit 0",
                unitTitle = "기본 문장구조 (1탄)"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CourseItemRowPreview() {
    LearningHubTheme {
        CourseItemRow(
            dayItemDisplay = DayDisplayListItem(
                unitId = "unit_0",
                originalId = "day_0",
                dayNumberFormatted = "01",
                title = "로컬 맛집 추천해주실래요?",
                imageUrl = "https://d34af8cfq8hdgo.cloudfront.net/images/courses/TE1/TE1_D0_imageUrl.jpg",
                subtitle = "Could you recommend a good restaurant with local vibes?",
                hasNextDayInUnit = false
            ),
            isSelected = false,
            onItemClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CourseUnitCardPreview() {
    LearningHubTheme {
        CourseUnitCard(
            item = DayDisplayListItem(
                unitId = "unit_0",
                originalId = "day_0",
                dayNumberFormatted = "01",
                title = "로컬 맛집 추천해주실래요?",
                imageUrl = "https://d34af8cfq8hdgo.cloudfront.net/images/courses/TE1/TE1_D0_imageUrl.jpg",
                subtitle = "Could you recommend a good restaurant with local vibes?",
                hasNextDayInUnit = false
            ),
            onItemClick = {}
        )
    }
}
