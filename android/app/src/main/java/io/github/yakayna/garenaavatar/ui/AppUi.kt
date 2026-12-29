package io.github.yakayna.garenaavatar.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yakayna.garenaavatar.CaptchaPrompt
import io.github.yakayna.garenaavatar.MainViewModel
import io.github.yakayna.garenaavatar.R
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.Edit
import top.yukonga.miuix.kmp.icon.extended.Hide
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Photos
import top.yukonga.miuix.kmp.icon.extended.Show
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val SOURCE_URL = "https://github.com/Yakayna/Garena-Avatar-Changer"

@Composable
fun AvatarApp(vm: MainViewModel) {
    val colors = MiuixTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val passwordFocus = remember { FocusRequester() }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.onImagePicked(uri)
    }
    val launchPicker: () -> Unit = {
        if (!vm.busy && !vm.imageBusy) {
            try {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (_: ActivityNotFoundException) {
                vm.reportPickerError()
            }
        }
    }
    val controlsEnabled = !vm.busy && !vm.imageBusy

    Scaffold(
        containerColor = colors.surface,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxHeight()
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .imePadding(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            ) {
                item(key = "hero") {
                    HeroHeader()
                }
                item(key = "avatar_section") {
                    SmallTitle(text = stringResource(R.string.section_avatar))
                    AvatarPickerCard(
                        vm = vm,
                        enabled = controlsEnabled,
                        imageBusy = vm.imageBusy,
                        imageReady = vm.imageReady,
                        previewImage = vm.previewImage,
                        launchPicker = launchPicker,
                    )
                }
                item(key = "account_section") {
                    SmallTitle(text = stringResource(R.string.section_account))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        cornerRadius = 24.dp,
                        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        TextField(
                            value = vm.username,
                            onValueChange = vm::onUsernameChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(R.string.field_account_label),
                            enabled = controlsEnabled,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { passwordFocus.requestFocus() },
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = MiuixIcons.Contacts,
                                    contentDescription = null,
                                    tint = colors.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                        TextField(
                            value = vm.password,
                            onValueChange = vm::onPasswordChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(passwordFocus),
                            label = stringResource(R.string.field_password_label),
                            enabled = controlsEnabled,
                            singleLine = true,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    vm.submit()
                                },
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = MiuixIcons.Lock,
                                    contentDescription = null,
                                    tint = colors.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    enabled = controlsEnabled,
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) MiuixIcons.Hide else MiuixIcons.Show,
                                        contentDescription = stringResource(
                                            if (passwordVisible) R.string.password_hide else R.string.password_show,
                                        ),
                                        tint = colors.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            },
                        )
                    }
                }
                item(key = "error") {
                    AnimatedVisibility(
                        visible = vm.errorCode != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        ErrorBanner(code = vm.errorCode)
                    }
                }
                item(key = "submit") {
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            vm.submit()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        enabled = controlsEnabled,
                        cornerRadius = 20.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        if (vm.busy) {
                            InfiniteProgressIndicator(
                                color = colors.onPrimary,
                                size = 20.dp,
                                strokeWidth = 2.dp,
                                orbitingDotSize = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.action_submitting),
                                style = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.action_submit),
                                style = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
                item(key = "footer") {
                    Footer(onOpenSource = { uriHandler.openUri(SOURCE_URL) })
                }
            }
        }

        OverlayDialog(
            show = vm.captcha != null,
            title = stringResource(R.string.captcha_title),
            summary = stringResource(R.string.captcha_summary),
            onDismissRequest = { vm.cancelCaptcha() },
        ) {
            vm.captcha?.let { prompt ->
                CaptchaDialogContent(prompt = prompt, vm = vm)
            }
        }

        OverlayDialog(
            show = vm.successVisible,
            title = stringResource(R.string.success_title),
            summary = stringResource(R.string.success_summary),
            onDismissRequest = { vm.dismissSuccess() },
        ) {
            SuccessDialogContent(preview = vm.previewImage, onDone = vm::dismissSuccess)
        }
    }
}

@Composable
private fun HeroHeader() {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 14.dp, bottom = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.hero_eyebrow),
                    color = colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MiuixTheme.textStyles.headline1.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
            }
            Spacer(Modifier.width(16.dp))
            val avatarShape = RoundedCornerShape(24.dp)
            Image(
                painter = painterResource(R.drawable.app_avatar),
                contentDescription = stringResource(R.string.hero_avatar_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(78.dp)
                    .clip(avatarShape)
                    .border(1.dp, colors.outline, avatarShape),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.hero_subtitle),
            style = MiuixTheme.textStyles.body2,
            color = colors.onBackgroundVariant,
        )
    }
}

@Composable
private fun AvatarPickerCard(
    vm: MainViewModel,
    enabled: Boolean,
    imageBusy: Boolean,
    imageReady: Boolean,
    previewImage: ImageBitmap?,
    launchPicker: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val previewShape = RoundedCornerShape(26.dp)
    val titleRes = when {
        imageBusy -> R.string.avatar_loading_title
        imageReady -> R.string.avatar_ready_title
        else -> R.string.avatar_empty_title
    }
    val hintRes = when {
        imageBusy -> R.string.avatar_loading_hint
        imageReady -> R.string.avatar_ready_hint
        else -> R.string.avatar_empty_hint
    }
    val previewDescription = stringResource(
        if (imageReady) R.string.avatar_preview_description_ready else R.string.avatar_preview_description_empty,
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        cornerRadius = 24.dp,
        insideMargin = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(previewShape)
                    .background(colors.secondaryContainer)
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = launchPicker,
                    )
                    .semantics { contentDescription = previewDescription },
                contentAlignment = Alignment.Center,
            ) {
                val currentPreview = previewImage
                if (currentPreview != null) {
                    Image(
                        bitmap = currentPreview,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (imageBusy) {
                            InfiniteProgressIndicator(
                                color = colors.onPrimary,
                                size = 14.dp,
                                strokeWidth = 1.5.dp,
                                orbitingDotSize = 1.5.dp,
                            )
                        } else {
                            Icon(
                                imageVector = MiuixIcons.Edit,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                } else if (imageBusy) {
                    InfiniteProgressIndicator(
                        color = colors.primary,
                        size = 26.dp,
                        strokeWidth = 2.dp,
                        orbitingDotSize = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = MiuixIcons.Photos,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    style = MiuixTheme.textStyles.title4.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(hintRes),
                    style = MiuixTheme.textStyles.body2,
                    color = colors.onSurfaceContainerVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = launchPicker,
                    enabled = enabled,
                    cornerRadius = 14.dp,
                    minHeight = 38.dp,
                    colors = ButtonDefaults.buttonColors(),
                    insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    if (imageBusy) {
                        InfiniteProgressIndicator(
                            color = colors.onSecondaryVariant,
                            size = 16.dp,
                            strokeWidth = 1.6.dp,
                            orbitingDotSize = 1.6.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_submitting),
                            style = MiuixTheme.textStyles.button,
                        )
                    } else {
                        Icon(
                            imageVector = if (imageReady) MiuixIcons.Edit else MiuixIcons.Photos,
                            contentDescription = null,
                            tint = colors.onSecondaryVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (imageReady) R.string.action_change_photo else R.string.action_choose_photo,
                            ),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(code: String?) {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.errorContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MiuixIcons.Info,
            contentDescription = null,
            tint = colors.onErrorContainer,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(errorMessageRes(code)),
            style = MiuixTheme.textStyles.body2,
            color = colors.onErrorContainer,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Footer(onOpenSource: () -> Unit) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = MiuixIcons.Lock,
                contentDescription = null,
                tint = colors.onBackgroundVariant,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.privacy_note),
                style = MiuixTheme.textStyles.footnote2,
                color = colors.onBackgroundVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onOpenSource)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MiuixIcons.Link,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.source_link),
                style = MiuixTheme.textStyles.footnote1.copy(fontWeight = FontWeight.Medium),
                color = colors.primary,
            )
        }
        Text(
            text = stringResource(R.string.footer_version),
            style = MiuixTheme.textStyles.footnote2,
            color = colors.onBackgroundVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CaptchaDialogContent(prompt: CaptchaPrompt, vm: MainViewModel) {
    val colors = MiuixTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    var answer by remember(prompt.handle, prompt.image) { mutableStateOf("") }

    LaunchedEffect(prompt.handle, prompt.image) {
        focusRequester.requestFocus()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = prompt.image,
                contentDescription = stringResource(R.string.captcha_image_description),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 14.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        TextField(
            value = answer,
            onValueChange = {
                answer = it
                vm.clearCaptchaInputError()
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            label = stringResource(R.string.captcha_input_label),
            enabled = !vm.captchaBusy,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (!vm.captchaBusy) vm.submitCaptcha(answer)
                },
            ),
        )
        val errorCode = prompt.errorCode
        if (errorCode != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(errorMessageRes(errorCode)),
                color = colors.error,
                style = MiuixTheme.textStyles.body2,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TextButton(
                text = stringResource(R.string.action_cancel),
                onClick = vm::cancelCaptcha,
                modifier = Modifier.weight(1f),
                enabled = !vm.captchaBusy,
                cornerRadius = 16.dp,
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                textStyle = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
            )
            Button(
                onClick = { vm.submitCaptcha(answer) },
                modifier = Modifier.weight(1f),
                enabled = !vm.captchaBusy,
                cornerRadius = 16.dp,
                colors = ButtonDefaults.buttonColorsPrimary(),
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            ) {
                if (vm.captchaBusy) {
                    InfiniteProgressIndicator(
                        color = colors.onPrimary,
                        size = 18.dp,
                        strokeWidth = 1.8.dp,
                        orbitingDotSize = 1.8.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.captcha_retrying),
                        style = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.action_verify),
                        style = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}

@Composable
private fun SuccessDialogContent(preview: ImageBitmap?, onDone: () -> Unit) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (preview != null) {
            val shape = RoundedCornerShape(32.dp)
            Image(
                bitmap = preview,
                contentDescription = stringResource(R.string.success_preview_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(112.dp)
                    .clip(shape)
                    .border(2.dp, colors.outline, shape),
            )
            Spacer(Modifier.height(14.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = MiuixIcons.Lock,
                contentDescription = null,
                tint = colors.onSurfaceContainerVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.success_password_cleared),
                style = MiuixTheme.textStyles.footnote1,
                color = colors.onSurfaceContainerVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            colors = ButtonDefaults.buttonColorsPrimary(),
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
        ) {
            Text(
                text = stringResource(R.string.action_done),
                style = MiuixTheme.textStyles.button.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@StringRes
private fun errorMessageRes(code: String?): Int = when (code) {
    "missing_username" -> R.string.err_missing_username
    "missing_password" -> R.string.err_missing_password
    "missing_image" -> R.string.err_missing_image
    "image_loading" -> R.string.err_image_loading
    "image_unreadable" -> R.string.err_image_unreadable
    "image_picker_unavailable" -> R.string.err_image_picker_unavailable
    "image_busy" -> R.string.err_image_busy
    "image_too_large" -> R.string.err_image_too_large
    "unsupported_format" -> R.string.err_unsupported_format
    "captcha_empty" -> R.string.err_captcha_empty
    "captcha_wrong" -> R.string.err_captcha_wrong
    "captcha_fetch_failed" -> R.string.err_captcha_fetch
    "captcha_required" -> R.string.err_captcha_required
    "login_rejected" -> R.string.err_login_rejected
    "network_error" -> R.string.err_network
    "server_error" -> R.string.err_server
    "http_error" -> R.string.err_http
    "invalid_image" -> R.string.err_invalid_image
    "invalid_state" -> R.string.err_invalid_state
    "integrity_error" -> R.string.err_integrity
    "invalid_argument" -> R.string.err_invalid_argument
    "not_logged_in" -> R.string.err_not_logged_in
    "internal_error" -> R.string.err_internal
    else -> R.string.err_generic
}
