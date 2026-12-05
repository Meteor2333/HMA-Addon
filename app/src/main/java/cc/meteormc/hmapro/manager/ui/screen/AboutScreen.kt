package cc.meteormc.hmapro.manager.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessStarted
import cc.meteormc.hmapro.R
import cc.meteormc.hmapro.manager.ui.component.aurora.AuroraBackground
import cc.meteormc.hmapro.manager.ui.component.button.BackButton
import cc.meteormc.hmapro.manager.ui.nav.Route
import cc.meteormc.hmapro.manager.ui.util.LocalHMAVersion
import cc.meteormc.hmapro.manager.ui.util.LocalNavigator
import cc.meteormc.hmapro.manager.ui.util.PaddingValuesSides
import cc.meteormc.hmapro.manager.ui.util.copy
import cc.meteormc.hmapro.manager.ui.util.findResource
import cc.meteormc.hmapro.manager.ui.util.isDarkMode
import cc.meteormc.hmapro.manager.ui.util.only
import cc.meteormc.hmapro.manager.ui.util.stringResourceBy
import cc.meteormc.hmapro.manager.ui.util.stringResourceFromModule
import cc.meteormc.hmapro.manager.ui.util.then
import cc.meteormc.hmapro.manager.ui.util.useBlur
import cc.meteormc.hmapro.manager.ui.util.verticalScrollEffect
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AboutScreen() {
    var scrollProgress by remember { mutableFloatStateOf(0f) }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SmallTopAppBar(
                title = stringResourceBy("title_about"),
                color = MiuixTheme.colorScheme.surface.copy(
                    alpha = if (scrollProgress != 1f) 0f else 1f
                ),
                navigationIcon = { BackButton() }
            )
        }
    ) { paddingValues ->
        AboutContent(
            padding = paddingValues,
            onProgressChange = { scrollProgress = it }
        )
    }
}

@Composable
private fun AboutContent(
    padding: PaddingValues,
    onProgressChange: (Float) -> Unit
) {
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    var headerHeight by remember { mutableIntStateOf(0) }
    val scrollProgress by remember {
        derivedStateOf {
            if (headerHeight <= 0) {
                0f
            } else {
                val index = listState.firstVisibleItemIndex
                val offset = listState.firstVisibleItemScrollOffset
                val height = headerHeight - with(density) { padding.calculateTopPadding().toPx() }
                if (index > 0) 1f
                else (offset.toFloat() / height).coerceIn(0f, 1f)
            }
        }
    }

    LaunchedEffect(scrollProgress) {
        onProgressChange(scrollProgress)
    }

    val useBlur = useBlur()
    val backdrop = rememberLayerBackdrop()
    val context = LocalContext.current
    val version = LocalHMAVersion.current
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val windowInfo = LocalWindowInfo.current
    val ratio = windowInfo.containerSize.height / 800f
    val icon = remember {
        context.findResource("ic_launcher", "mipmap") { resources, id ->
            resources.getDrawable(id, null)
        }
    }

    AuroraBackground(
        isDarkTheme = isDarkMode(),
        dynamicBackground = true,
        modifier = Modifier.fillMaxSize(),
        bgModifier = Modifier.then { if (useBlur) layerBackdrop(backdrop) else this },
        effectBackground = true,
        alpha = { 1f - scrollProgress }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(1f - scrollProgress)
                .onSizeChanged { size -> headerHeight = size.height }
                .padding(
                    padding.only(PaddingValuesSides.Top) + PaddingValues(top = (32 * ratio).dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = rememberDrawablePainter(icon),
                contentDescription = null,
                modifier = Modifier.size(128.dp)
            )

            Spacer(modifier = Modifier.height((18 * ratio).dp))

            Column(
                modifier = Modifier.graphicsLayer {
                    translationY = -((24 * ratio).dp.toPx() * scrollProgress)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier
                        .textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            colors = BlurDefaults.blurColors(
                                blendColors = if (isDarkMode()) {
                                    listOf(
                                        BlendColorEntry(
                                            color = Color(0xe6a1a1a1),
                                            mode = BlurBlendMode.ColorDodge
                                        ),
                                        BlendColorEntry(
                                            color = Color(0x4de6e6e6),
                                            mode =  BlurBlendMode.LinearLight
                                        ),
                                        BlendColorEntry(
                                            color = Color(0xff1af500),
                                            mode =  BlurBlendMode.Lab
                                        )
                                    )
                                } else {
                                    listOf(
                                        BlendColorEntry(
                                            color = Color(0xcc4a4a4a),
                                            mode = BlurBlendMode.ColorBurn
                                        ),
                                        BlendColorEntry(
                                            color = Color(0xff4f4f4f),
                                            mode =  BlurBlendMode.LinearLight
                                        ),
                                        BlendColorEntry(
                                            color = Color(0xff1af200),
                                            mode =  BlurBlendMode.Lab
                                        )
                                    )
                                }
                            ),
                            contentBlendMode = BlendMode.DstIn,
                            enabled = useBlur
                        ),
                    text = stringResourceBy("app_name"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.8f),
                    text = "v${version.fullName}",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(120.dp))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .verticalScrollEffect(),
            contentPadding = padding.copy(top = with(density) { headerHeight.toDp() })
        ) {
            item {
                AboutCard(
                    backdrop = backdrop,
                    title = stringResourceFromModule(R.string.title_description),
                    insideMargin = BasicComponentDefaults.InsideMargin,
                    useBlur = useBlur
                ) {
                    Text(
                        text = stringResourceBy("about_description"),
                        fontSize = 16.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                AboutCard(
                    backdrop = backdrop,
                    title = stringResourceBy("about_how_to_use_title"),
                    insideMargin = BasicComponentDefaults.InsideMargin,
                    useBlur = useBlur
                ) {
                    val line1 = stringResourceBy("about_how_to_use_description_1")
                    val line2 = stringResourceBy("about_how_to_use_description_2")
                    Text(
                        text = "$line1\n\n$line2",
                        fontSize = 16.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                AboutCard(
                    backdrop = backdrop,
                    title = stringResourceBy("title_about"),
                    useBlur = useBlur
                ) {
                    ArrowPreference(
                        title = stringResourceFromModule(R.string.view_source_code),
                        onClick = { uriHandler.openUri("https://github.com/Dr-TSNG/Hide-My-Applist") }
                    )
                    ArrowPreference(
                        title = stringResourceFromModule(R.string.join_telegram),
                        onClick = { uriHandler.openUri("https://t.me/HideMyApplist") }
                    )
                    ArrowPreference(
                        title = stringResourceBy("about_open_source"),
                        onClick = dropUnlessStarted { navigator.navigate(Route.OpenSourceLicenses) }
                    )
                    ArrowPreference(
                        title = stringResourceBy("about_developer"),
                        onClick = dropUnlessStarted { navigator.navigate(Route.Developers) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Text(
                    text = buildAnnotatedString {
                        append("Powered by ")

                        val start = length
                        append(stringResourceFromModule(R.string.app_name))
                        addLink(
                            url = LinkAnnotation.Url(
                                url = "https://github.com/Meteor2333/HMA-Addon",
                                styles = TextLinkStyles(
                                    style = SpanStyle(textDecoration = TextDecoration.Underline)
                                )
                            ),
                            start = start,
                            end = length
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            item {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun AboutCard(
    backdrop: Backdrop,
    title: String,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    useBlur: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    SmallTitle(title)
    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .textureBlur(
                backdrop = backdrop,
                shape = RoundedCornerShape(CardDefaults.CornerRadius),
                blurRadius = BlurDefaults.MaxBlurRadius,
                colors = BlurColors(
                    blendColors = if (isDarkMode()) {
                        listOf(
                            BlendColorEntry(Color(0x4DA9A9A9), BlurBlendMode.Luminosity),
                            BlendColorEntry(Color(0x1A9C9C9C), BlurBlendMode.PlusDarker)
                        )
                    } else {
                        listOf(
                            BlendColorEntry(Color(0x340034F9), BlurBlendMode.Overlay),
                            BlendColorEntry(Color(0xB3FFFFFF), BlurBlendMode.HardLight)
                        )
                    }
                ),
                enabled = useBlur
            ),
        insideMargin = insideMargin,
        colors = if (!useBlur) {
            CardDefaults.defaultColors()
        } else {
            CardDefaults.defaultColors(
                color = Color.Transparent
            )
        },
        content = content
    )
}