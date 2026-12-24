package com.onlyvybe.musicquiz

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onlyvybe.musicquiz.model.AppScreen
import com.onlyvybe.musicquiz.ui.QuizViewModel
import com.onlyvybe.musicquiz.ui.components.QuizBackground
import com.onlyvybe.musicquiz.ui.components.RestartConfirmDialog
import com.onlyvybe.musicquiz.ui.components.RulesPopupDialog
import com.onlyvybe.musicquiz.ui.screens.HomeScreen
import com.onlyvybe.musicquiz.ui.screens.PlayersScreen
import com.onlyvybe.musicquiz.ui.screens.ResultsScreen
import com.onlyvybe.musicquiz.ui.screens.RoundScreen
import com.onlyvybe.musicquiz.ui.screens.RoundsGridScreen
import com.onlyvybe.musicquiz.ui.screens.SettingsScreen
import com.onlyvybe.musicquiz.ui.screens.TracksEditorScreen
import com.onlyvybe.musicquiz.ui.theme.MusicQuizTheme

class MainActivity : ComponentActivity() {

    private val viewModel: QuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(state.persisted.settings.keepScreenOn) {
                if (state.persisted.settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(state.snackbarMessage) {
                val msg = state.snackbarMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg)
                viewModel.clearSnackbar()
            }

            BackHandler(enabled = state.screen != AppScreen.HOME) {
                when (state.screen) {
                    AppScreen.ROUND -> viewModel.closeRoundToHome()
                    else -> viewModel.navigateTo(AppScreen.HOME)
                }
            }

            MusicQuizTheme(darkTheme = state.persisted.settings.darkTheme) {
                QuizBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Crossfade(targetState = state.screen, label = "screenCrossfade") { screen ->
                            when (screen) {
                                AppScreen.HOME -> HomeScreen(
                                    state = state,
                                    onPlayClick = viewModel::onPlayCardClicked,
                                    onRestartClick = viewModel::requestRestartFromRoundOne,
                                    onNavigate = viewModel::navigateTo
                                )

                                AppScreen.ROUND -> RoundScreen(
                                    state = state,
                                    audioState = audioState,
                                    onClose = viewModel::closeRoundToHome,
                                    onOpenEditor = { viewModel.navigateTo(AppScreen.TRACKS_EDITOR) },
                                    onToggleVolumePopover = viewModel::toggleVolumePopover,
                                    onVolumeChange = viewModel::setVolume,
                                    onToggleHint = viewModel::toggleHint,
                                    onToggleGuessPlay = viewModel::toggleGuessAudio,
                                    onReplayGuess = viewModel::replayGuessAudio,
                                    onRevealAnswer = viewModel::revealAnswer,
                                    onToggleAnswerPlay = viewModel::toggleAnswerAudio,
                                    onReplayAnswer = viewModel::replayAnswerAudio,
                                    onToggleVote = viewModel::toggleVote,
                                    onSelectAllVotes = viewModel::selectAllVotesForActiveRound,
                                    onClearAllVotes = viewModel::clearAllVotesForActiveRound,
                                    onAddPlayer = viewModel::addPlayer,
                                    onRenamePlayer = viewModel::renamePlayer,
                                    onDeletePlayer = viewModel::deletePlayer,
                                    onNextOrFinish = viewModel::nextRoundOrFinish
                                )

                                AppScreen.ROUNDS_GRID -> RoundsGridScreen(
                                    state = state,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                    onOpenEditor = { viewModel.navigateTo(AppScreen.TRACKS_EDITOR) },
                                    onToggleShowTitles = viewModel::toggleShowTrackTitlesInGrid,
                                    onSelectRound = viewModel::openRound
                                )

                                AppScreen.TRACKS_EDITOR -> TracksEditorScreen(
                                    state = state,
                                    audioState = audioState,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                    onSaveTrack = viewModel::saveTrack,
                                    onDeleteTrack = viewModel::deleteTrack,
                                    onMoveTrack = viewModel::moveTrack,
                                    onResolveUriName = viewModel::resolveUriName,
                                    onPreviewUri = viewModel::previewUri,
                                    onStopAudio = viewModel::stopAudio
                                )

                                AppScreen.PLAYERS -> PlayersScreen(
                                    state = state,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                    onAddPlayer = viewModel::addPlayer,
                                    onAddTenPlayers = viewModel::addTenDefaultPlayers,
                                    onRenamePlayer = viewModel::renamePlayer,
                                    onDeletePlayer = viewModel::deletePlayer
                                )

                                AppScreen.RESULTS -> ResultsScreen(
                                    state = state,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                    onGoToRounds = { viewModel.navigateTo(AppScreen.ROUNDS_GRID) },
                                    onGoToPlayers = { viewModel.navigateTo(AppScreen.PLAYERS) },
                                    onToggleExpandedStats = viewModel::toggleExpandedResultsStats,
                                    onToggleExpandedPlayer = viewModel::toggleExpandedPlayerInResults,
                                    onResetKeepPlayers = { viewModel.resetProgressKeepPlayers(openHome = true) },
                                    onResetAll = { viewModel.resetEverything(openHome = true) }
                                )

                                AppScreen.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                    onVolumeChange = viewModel::setVolume,
                                    onSaveMeta = viewModel::updateMeta,
                                    onExportJson = viewModel::exportQuizToUri,
                                    onImportJson = viewModel::importQuizFromUri,
                                    onOpenRules = viewModel::openRulesInfo,
                                    onToggleShowRulesBeforeStart = viewModel::setShowRulesBeforeStart,
                                    onToggleShowCategoryBadge = viewModel::setShowCategoryBadge,
                                    onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                                    onToggleDarkTheme = viewModel::setDarkTheme,
                                    onResetProgressKeepPlayers = { viewModel.resetProgressKeepPlayers(openHome = false) }
                                )
                            }
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp)
                        )
                    }

                    if (state.rulesPopup.visible) {
                        RulesPopupDialog(
                            rulesText = state.persisted.meta.rulesText,
                            mode = state.rulesPopup.mode,
                            hasProgress = state.hasProgress,
                            currentRound = state.persisted.currentRoundNumber,
                            onDismiss = viewModel::dismissRulesPopup,
                            onStart = viewModel::confirmStartFromRulesPopup,
                            onRestartFromRoundOne = viewModel::requestRestartFromRoundOne
                        )
                    }

                    if (state.restartConfirmDialogVisible) {
                        RestartConfirmDialog(
                            summaryText = state.buildShareSummary(),
                            onDismiss = viewModel::dismissRestartConfirmDialog,
                            onConfirm = viewModel::confirmRestartFromRoundOne
                        )
                    }
                }
            }
        }
    }

    override fun onStop() {
        viewModel.pauseAudio()
        super.onStop()
    }

    override fun onDestroy() {
        if (isFinishing) {
            viewModel.releaseAudio()
        }
        super.onDestroy()
    }
}
