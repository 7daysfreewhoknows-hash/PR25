package com.example.pr25.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.pr25.R
import com.example.pr25.ui.theme.Pr25Theme
import kotlin.math.min

@Composable
fun PaintScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),

    // Изображение кота
    @DrawableRes catImageRes: Int = R.drawable.cat_for_drawing,
) {

    val context = LocalContext.current

    // Загружаем изображение кота
    val catImage = remember(catImageRes) {
        ImageBitmap.imageResource(
            context.resources,
            catImageRes
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .safeDrawingPadding()
            .testTag("paint_canvas")
    ) {

        // Размеры Canvas
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Меньшая сторона экрана
        // нужна для адаптивных размеров
        val shortSide = min(
            canvasWidth,
            canvasHeight
        )

        // Проверка ориентации экрана
        val isPortrait =
            canvasHeight > canvasWidth

        // Безопасный отступ от краев
        val safeEdge =
            shortSide *
                    if (isPortrait) 0.06f
                    else 0.045f

        // ФОН

        drawRect(
            color = Color.White,
            size = Size(
                canvasWidth,
                canvasHeight
            )
        )

        // СОЛНЦЕ

        // Размер солнца
        val sunRadius =
            shortSide *
                    if (isPortrait) 0.105f
                    else 0.1f

        // Позиция солнца
        val sunCenter = Offset(
            x = canvasWidth -
                    safeEdge -
                    sunRadius,

            y = safeEdge +
                    sunRadius
        )

        drawCircle(
            color = Color(0xFFFFD84D),
            radius = sunRadius,
            center = sunCenter
        )

        // ЛУЖАЙКА

        // Верхняя граница травы
        val meadowTop =
            canvasHeight *
                    if (isPortrait) 0.72f
                    else 0.6f

        drawRect(
            color = Color(0xFF43A047),

            topLeft = Offset(
                0f,
                meadowTop
            ),

            size = Size(
                canvasWidth,
                canvasHeight - meadowTop
            )
        )

        // КОТ

        // Ширина кота
        val catTargetWidth =
            canvasWidth *
                    if (isPortrait) 0.36f
                    else 0.26f

        // Высота кота
        // с сохранением пропорций
        val catTargetHeight =
            catTargetWidth *
                    catImage.height.toFloat() /
                    catImage.width.toFloat()

        // Ограничиваем высоту кота,
        // чтобы он не вылезал
        val maxCatHeight =
            if (isPortrait) {

                meadowTop -
                        canvasHeight * 0.42f

            } else {

                canvasHeight * 0.44f
            }

        // Итоговый размер кота
        val catSize = Size(
            width = catTargetWidth,

            height = min(
                catTargetHeight,
                maxCatHeight
            )
        )

        // Уровень земли для кота
        val catGroundY =
            meadowTop +
                    shortSide *
                    if (isPortrait) 0.035f
                    else 0.045f

        // Координаты кота
        val catOffset = Offset(

            // В portrait кот справа
            // В landscape ближе к центру
            x =
                if (isPortrait) {

                    canvasWidth -
                            safeEdge -
                            catSize.width

                } else {

                    canvasWidth * 0.6f
                },

            // Ставим кота лапами на траву
            y = catGroundY -
                    catSize.height
        )

        // Рисуем кота
        drawImage(
            image = catImage,

            srcOffset = IntOffset.Zero,

            srcSize = IntSize(
                catImage.width,
                catImage.height
            ),

            dstOffset = IntOffset(
                catOffset.x.toInt(),
                catOffset.y.toInt()
            ),

            dstSize = IntSize(
                catSize.width.toInt(),
                catSize.height.toInt()
            )
        )

        // ТЕКСТ

        // Размеры текста
        val blueTextSize =
            shortSide *
                    if (isPortrait) 0.041f
                    else 0.052f

        val grayTextSize =
            shortSide *
                    if (isPortrait) 0.043f
                    else 0.048f

        // Синий текст
        val bluePaint = textPaint(
            color = Color(0xFF1565C0),

            textSize = blueTextSize,

            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        )

        // Серый текст
        val grayPaint = textPaint(
            color = Color(0xFF6E6E6E),

            textSize = grayTextSize,

            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.ITALIC
            )
        )

        // ТЕКСТ НА ЛУЖАЙКЕ

        val blueTextOffset =
            if (isPortrait) {

                Offset(
                    safeEdge,
                    meadowTop +
                            shortSide * 0.085f
                )

            } else {

                Offset(
                    safeEdge * 1.35f,
                    meadowTop +
                            shortSide * 0.12f
                )
            }

        drawIntoCanvas { canvas ->

            canvas.nativeCanvas.drawText(
                "Лужайка только для котов",

                blueTextOffset.x,
                blueTextOffset.y,

                bluePaint
            )
        }

        // ЛУЧИК СОЛНЦА

        // Точка вращения текста
        val rayPivot =
            if (isPortrait) {

                Offset(
                    sunCenter.x -
                            sunRadius * 0.25f,

                    sunCenter.y +
                            sunRadius * 0.55f
                )

            } else {

                Offset(
                    sunCenter.x -
                            sunRadius * 0.35f,

                    sunCenter.y +
                            sunRadius * 0.65f
                )
            }

        // Позиция текста
        val rayTextOffset =
            if (isPortrait) {

                Offset(
                    canvasWidth -
                            safeEdge -
                            shortSide * 0.43f,

                    sunCenter.y +
                            sunRadius * 1.35f
                )

            } else {

                Offset(
                    canvasWidth -
                            safeEdge -
                            shortSide * 0.39f,

                    sunCenter.y +
                            sunRadius * 1.55f
                )
            }

        // Поворачиваем текст
        rotate(
            degrees = -15f,
            pivot = rayPivot
        ) {

            drawIntoCanvas { canvas ->

                canvas.nativeCanvas.drawText(
                    "Лучик солнца!",

                    rayTextOffset.x,
                    rayTextOffset.y,

                    grayPaint
                )
            }
        }
    }
}

// Создание Paint для текста
private fun textPaint(
    color: Color,
    textSize: Float,
    typeface: Typeface,
): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {

    this.color = color.toArgb()
    this.textSize = textSize
    this.typeface = typeface
}

// Preview portrait
@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 640
)
@Composable
private fun PaintScreenPortraitPreview() {

    Pr25Theme {
        PaintScreen()
    }
}

// Preview landscape
@Preview(
    showBackground = true,
    widthDp = 720,
    heightDp = 360
)
@Composable
private fun PaintScreenLandscapePreview() {

    Pr25Theme {
        PaintScreen()
    }
}