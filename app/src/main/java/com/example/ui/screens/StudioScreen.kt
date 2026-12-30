package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.DarkTextField
import com.example.ui.components.LtrText
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberText
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.CrimsonText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SapphireAction
import com.example.ui.theme.SapphireSoft
import com.example.ui.theme.SapphireText
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.StudioEditState
import kotlin.math.min

@Composable
fun StudioScreen(
    selectedImageUri: Uri?,
    pointX: Float,
    pointY: Float,
    radiusFraction: Float,
    instruction: String,
    isListening: Boolean,
    voiceStatusMessage: String?,
    editState: StudioEditState,
    onImageSelected: (Uri?) -> Unit,
    onPointChanged: (Float, Float) -> Unit,
    onRadiusChanged: (Float) -> Unit,
    onInstructionChanged: (String, Boolean) -> Unit,
    onListeningChanged: (Boolean) -> Unit,
    onVoiceStatus: (String?) -> Unit,
    onSubmitEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sample_car_1798663927282)
    } else null

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageSelected(uri)
        }
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChanged(true)
                onVoiceStatus("تحدّث الآن بوصف التعديل...")
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onListeningChanged(false)
            }
            override fun onError(error: Int) {
                onListeningChanged(false)
                onVoiceStatus("لم يتم التقاط الصوت بوضوح. حاول مجدداً أو اكتب التعديل.")
            }
            override fun onResults(results: Bundle?) {
                onListeningChanged(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    onInstructionChanged(spoken, true)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    onInstructionChanged(partial, true)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    val startVoiceCapture: () -> Unit = {
        if (speechRecognizer == null) {
            onVoiceStatus(context.getString(R.string.studio_mic_unavailable))
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer.startListening(intent)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceCapture()
        else onVoiceStatus(context.getString(R.string.studio_mic_denied))
    }

    val pulseTransition = rememberInfiniteTransition(label = "reticle_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "studio_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Honest Firebase requirement banner
        item(key = "firebase_notice") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AmberSoft,
                border = BorderStroke(1.dp, AmberText.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = AmberText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.studio_firebase_notice),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AmberText
                    )
                }
            }
        }

        // Image Canvas + Interactive Target Pin
        item(key = "canvas_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceInset,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_photo_button")
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.studio_pick_photo))
                        }

                        OutlinedButton(
                            onClick = { onImageSelected(null) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selectedImageUri == null) CrimsonPrimary else BorderHairline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedImageUri == null) CrimsonSoft else SurfaceInset,
                                contentColor = if (selectedImageUri == null) CrimsonText else TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("use_sample_photo_button")
                        ) {
                            Icon(Icons.Outlined.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.studio_use_sample))
                        }
                    }

                    val canvasDesc = stringResource(R.string.cd_studio_canvas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBg)
                            .semantics { contentDescription = canvasDesc }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    if (size.width > 0 && size.height > 0) {
                                        onPointChanged(
                                            offset.x / size.width.toFloat(),
                                            offset.y / size.height.toFloat()
                                        )
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    if (size.width > 0 && size.height > 0) {
                                        onPointChanged(
                                            change.position.x / size.width.toFloat(),
                                            change.position.y / size.height.toFloat()
                                        )
                                    }
                                }
                            }
                            .testTag("studio_image_canvas")
                    ) {
                        AsyncImage(
                            model = selectedImageUri ?: R.drawable.img_sample_car_1798663927282,
                            contentDescription = canvasDesc,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Pulsing target reticle over the exact pointed coordinates
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = pointX * size.width
                            val cy = pointY * size.height
                            val baseRadius = radiusFraction * min(size.width, size.height)

                            drawCircle(
                                color = CrimsonPrimary.copy(alpha = 0.20f),
                                radius = baseRadius * pulseScale,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = CrimsonPrimary,
                                radius = baseRadius,
                                center = Offset(cx, cy),
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            val cross = 14.dp.toPx()
                            drawLine(Color.White, Offset(cx - cross, cy), Offset(cx + cross, cy), 1.5.dp.toPx())
                            drawLine(Color.White, Offset(cx, cy - cross), Offset(cx, cy + cross), 1.5.dp.toPx())
                        }

                        // Coordinate badge in corner
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianBg.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            LtrText(
                                text = "X: ${(pointX * 100).toInt()}% • Y: ${(pointY * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "حجم النقطة",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Slider(
                            value = radiusFraction,
                            onValueChange = onRadiusChanged,
                            valueRange = 0.06f..0.28f,
                            colors = SliderDefaults.colors(
                                thumbColor = CrimsonPrimary,
                                activeTrackColor = CrimsonPrimary,
                                inactiveTrackColor = BorderHairline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("radius_slider")
                        )
                        Text(
                            text = "${(radiusFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = stringResource(R.string.studio_tap_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Prompt + Voice Controls
        item(key = "prompt_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DarkTextField(
                        value = instruction,
                        onValueChange = { onInstructionChanged(it, false) },
                        label = stringResource(R.string.studio_prompt_label),
                        placeholder = stringResource(R.string.studio_prompt_placeholder),
                        minLines = 2,
                        modifier = Modifier.testTag("studio_prompt_input")
                    )

                    if (voiceStatusMessage != null) {
                        Text(
                            text = voiceStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (isListening) {
                                    speechRecognizer?.stopListening()
                                    onListeningChanged(false)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startVoiceCapture()
                                    else audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isListening) CrimsonPrimary else SapphireAction),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isListening) CrimsonSoft else SapphireSoft,
                                contentColor = if (isListening) CrimsonText else SapphireText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("studio_voice_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(if (isListening) R.string.studio_voice_stop else R.string.studio_voice_start),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onSubmitEdit,
                            enabled = editState !is StudioEditState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(50.dp)
                                .testTag("studio_apply_button")
                        ) {
                            if (editState is StudioEditState.Loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.studio_apply_edit), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Result Card
        item(key = "result_card") {
            when (editState) {
                is StudioEditState.Idle -> Unit
                is StudioEditState.Loading -> Unit
                is StudioEditState.Error -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonSoft,
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = editState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonText,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is StudioEditState.Success -> {
                    val result = editState.result
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_result_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, SapphireAction.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = SapphireText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "نتيجة التعديل الصوتي",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                }
                                StatusPill(
                                    text = stringResource(R.string.studio_sample_badge),
                                    containerColor = AmberSoft,
                                    contentColor = AmberText
                                )
                            }

                            Text(
                                text = result.targetDescription,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SapphireText
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceInset,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = result.liveTranscript,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SapphireSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = result.nanoBananaSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            result.suggestedNextSteps.forEach { step ->
                                Text(
                                    text = "• $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
