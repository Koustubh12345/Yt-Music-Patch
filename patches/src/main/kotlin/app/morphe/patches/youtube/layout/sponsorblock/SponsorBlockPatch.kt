/*
 * Extracted from Morphe patches v2.5.0 (MorpheApp/morphe-patches, GPL-3.0),
 * file layout/sponsorblock/SponsorBlockPatch.kt.
 *
 * Only the declarations that the YouTube Music patch set imports are kept.
 * The YouTube patch registrations that live in the original file are
 * intentionally not included, so this bundle contains no YouTube patches.
 */

package app.morphe.patches.youtube.layout.sponsorblock

import app.morphe.patches.shared.misc.settings.preference.BasePreference

private const val SEGMENT_CATEGORY_PREFERENCE_TAG =
    "app.morphe.extension.shared.sponsorblock.objects.SegmentCategoryPreference"

fun categoryPreference(settingKey: String): BasePreference =
    object : BasePreference(settingKey, null, null, null, null, null, SEGMENT_CATEGORY_PREFERENCE_TAG) {}
