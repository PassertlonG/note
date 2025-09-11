@file:JvmName("SettingsPageKt")

package com.ldlywt.note.ui.page.settings

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LineStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastSumBy
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.ldlywt.note.R
import com.ldlywt.note.component.ItemPopup
import com.ldlywt.note.ui.page.LocalMemosState
import com.ldlywt.note.ui.page.LocalTags
import com.ldlywt.note.utils.SettingsPreferences
import com.ldlywt.note.utils.str
import com.ldlywt.note.utils.toYYMMDD
import com.moriafly.salt.ui.ItemTitle
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.UnstableSaltApi
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.popup.rememberPopupState
import kotlinx.coroutines.launch


@Composable
fun SettingsPage(
    navController: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background)
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Column {
            Text(
                text = R.string.settings.str,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp),
                style = SaltTheme.textStyles.main.copy(fontSize = 24.sp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsPreferenceScreen(navController)
    }
}

data class SettingsBean(val title: Int, val imageVector: ImageVector, val onClick: () -> Unit)

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(UnstableSaltApi::class)
@Composable
fun SettingsPreferenceScreen(navController: NavHostController) {

    val themeModePopupMenuState = rememberPopupState()
    val maxLinePopupMenuState = rememberPopupState()

    val themeMode by SettingsPreferences.themeMode.collectAsState(SettingsPreferences.ThemeMode.SYSTEM)
    val maxLine by SettingsPreferences.cardMaxLine.collectAsState(SettingsPreferences.CardMaxLineMode.MAX_LINE)
    val scope = rememberCoroutineScope()



    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // 固定两列
        content = {
            item(content = {
                HeatContent()
            })

            item(content = {
                SettingsHeadLayout()
            })

            item {
                RoundedColumn {
                    ItemTitle(text = stringResource(R.string.user_interface))
                    ItemPopup(
                        state = themeModePopupMenuState,
                        iconPainter = painterResource(id = R.drawable.app_theme),
                        iconPaddingValues = PaddingValues(all = 1.8.dp),
                        iconColor = SaltTheme.colors.text,
                        text = stringResource(R.string.theme_mode_switcher_text),
                        selectedItem = stringResource(id = themeMode.resId),
                        popupWidth = 140
                    ) {

                        val options =
                            SettingsPreferences.ThemeMode.entries.map { stringResource(id = it.resId) }
                        var selectedIndex by remember {
                            mutableIntStateOf(
                                SettingsPreferences.ThemeMode.entries.indexOf(themeMode)
                            )
                        }

                        options.forEachIndexed { index, label ->
                            PopupMenuItem(
                                onClick = {
                                    selectedIndex = index
                                    scope.launch {
                                        SettingsPreferences.changeThemeMode(SettingsPreferences.ThemeMode.entries[index])
                                    }
                                    themeModePopupMenuState.dismiss()
                                },
                                selected = selectedIndex == 0,
                                text = label,
                                iconColor = SaltTheme.colors.text
                            )
                        }
                    }

                    ItemPopup(
                        state = maxLinePopupMenuState,
                        iconPainter = rememberVectorPainter(Icons.Outlined.LineStyle),
                        iconPaddingValues = PaddingValues(all = 1.8.dp),
                        iconColor = SaltTheme.colors.text,
                        text = stringResource(R.string.card_note_maxline),
                        selectedItem = maxLine.line.toString(),
                        popupWidth = 140
                    ) {
                        val options = SettingsPreferences.CardMaxLineMode.entries.map { it.line.toString() }
                        var selectedIndex by remember {
                            mutableIntStateOf(
                                SettingsPreferences.CardMaxLineMode.entries.indexOf(maxLine)
                            )
                        }

                        options.forEachIndexed { index, label ->
                            PopupMenuItem(
                                onClick = {
                                    selectedIndex = index
                                    scope.launch {
                                        SettingsPreferences.changeMaxLine(SettingsPreferences.CardMaxLineMode.entries[index])
                                    }
                                    maxLinePopupMenuState.dismiss()
                                },
                                selected = selectedIndex == 0,
                                text = label,
                                iconColor = SaltTheme.colors.text
                            )
                        }
                    }
                }
            }


        })


}

@Composable
fun SettingsHeadLayout() {
    val noteState = LocalMemosState.current
    val memos by lazy(noteState::notes)
    val tagList = LocalTags.current

    Row {
        val modifier = Modifier.weight(1f)

        BoxText(
            modifier, memos.size.toString(), R.string.all_note.str
        )
        BoxText(
            modifier, memos.fastSumBy { it.note.noteTitle?.length ?: (0 + it.note.content.length) }.toString(), R.string.characters.str
        )
        BoxText(
            modifier, memos.map { it.note.createTime.toYYMMDD() }.toSet().size.toString(), R.string.dyas.str
        )

        BoxText(
            modifier, tagList.size.toString(), R.string.tag.str
        )
    }
}

@Composable
private fun BoxText(modifier: Modifier, title: String, desc: String) {

    Column(
        modifier = modifier.wrapContentWidth(Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = SaltTheme.textStyles.main,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = desc,
            style = SaltTheme.textStyles.sub,
        )
    }
}
