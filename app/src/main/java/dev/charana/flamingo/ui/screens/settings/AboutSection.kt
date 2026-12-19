package dev.charana.flamingo.ui.screens.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import dev.charana.flamingo.BuildConfig
import dev.charana.flamingo.R
import dev.charana.flamingo.ui.components.AppIconImage
import dev.charana.flamingo.ui.components.FlamingoTextButton
import dev.charana.flamingo.ui.components.containers.GroupPosition
import dev.charana.flamingo.ui.components.containers.GroupedListColumn
import dev.charana.flamingo.ui.components.containers.GroupedListItem

// Attribution required for this GPL-3.0 fork; keep pointing at the upstream project.
private const val UPSTREAM_REPO_URL = "https://github.com/bikram-agarwal/FilePipe"

private fun forkRepoUrl(): String = "https://github.com/${BuildConfig.GITHUB_REPO.trim()}"

private fun openAboutUrl(
    context: Context,
    url: String,
) {
    val _ =
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
}

/** Opens the system share sheet with a link to this fork's latest release (or the Play listing). */
fun launchAppShareChooser(context: Context) {
    val shareUrl =
        if (BuildConfig.FLAVOR == "playstore") {
            BuildConfig.PLAY_STORE_URL
        } else {
            "${forkRepoUrl()}/releases/latest"
        }
    val message =
        context.getString(
            R.string.about_share_text,
            context.getString(R.string.app_name),
            shareUrl,
        )
    val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
        }
    val _ =
        runCatching {
            context.startActivity(
                Intent.createChooser(sendIntent, context.getString(R.string.settings_share_app)),
            )
        }
}

@Composable
internal fun AboutSection(
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
) {
    Column(modifier = modifier) {
        if (showHeader) {
            SettingsSectionHeader(
                iconName = SettingsSectionKey.About.iconName,
                title = stringResource(R.string.settings_about_section),
            )
            Spacer(Modifier.height(8.dp))
        }
        ForkNoticeBlock()
    }
}

@Composable
private fun ForkNoticeBlock() {
    val context = LocalContext.current
    GroupedListColumn {
        GroupedListItem(position = GroupPosition.ONLY) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(percent = 25)),
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text =
                            stringResource(
                                R.string.app_version_format,
                                stringResource(R.string.app_name),
                                BuildConfig.VERSION_NAME,
                            ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.fork_notice_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlamingoTextButton(
                    onClick = { openAboutUrl(context, UPSTREAM_REPO_URL) },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(R.string.fork_notice_original_repo))
                }
                FlamingoTextButton(
                    onClick = { openAboutUrl(context, forkRepoUrl()) },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(R.string.fork_notice_this_repo))
                }
            }
        }
    }
}
