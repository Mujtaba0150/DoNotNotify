package com.donotnotify.donotnotify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Lets automation apps (Tasker, MacroDroid, Automate…) turn rules on and off with a
 * broadcast. Off until the user allows it in Settings, because any installed app can send one.
 *
 * The action and extra names are a public interface that users save in their automations: never
 * rename them.
 */
object RuleAutomation {
    const val ACTION_ENABLE_RULES = "com.donotnotify.donotnotify.action.ENABLE_RULES"
    const val ACTION_DISABLE_RULES = "com.donotnotify.donotnotify.action.DISABLE_RULES"

    /** One or more rule ids in a single string, separated by commas. */
    const val EXTRA_RULE_IDS = "rule_ids"

    /** Sent within the app after an automation changed the rules, so an open screen can refresh. */
    const val ACTION_RULES_UPDATED = "com.donotnotify.donotnotify.RULES_UPDATED"

    private const val PREFS = "settings"
    private const val KEY_ALLOWED = "external_automation_allowed"

    fun isAllowed(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ALLOWED, false)

    fun setAllowed(context: Context, allowed: Boolean) {
        prefs(context).edit().putBoolean(KEY_ALLOWED, allowed).apply()
    }

    /** What [action] sets the enabled flag of its rules to, or null if it isn't one of ours. */
    fun enabledStateFor(action: String?): Boolean? = when (action) {
        ACTION_ENABLE_RULES -> true
        ACTION_DISABLE_RULES -> false
        else -> null
    }

    /**
     * The rules named in [ruleIds], the value of [EXTRA_RULE_IDS]. Ids that no rule has are
     * skipped, so an automation keeps working for its other rules after one is deleted.
     */
    fun targetIds(rules: List<BlockerRule>, ruleIds: String?): Set<String> {
        val requested = ruleIds.orEmpty().split(',').mapTo(mutableSetOf()) { it.trim() }
        return rules.map { it.id }.filterTo(mutableSetOf()) { it in requested }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/** Receives the [RuleAutomation] broadcasts. Exported, so everything in the intent is untrusted. */
class RuleAutomationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val enabled = RuleAutomation.enabledStateFor(intent.action) ?: return
        if (!RuleAutomation.isAllowed(context)) {
            Log.w(TAG, "Ignored: external automation is turned off in Settings")
            return
        }
        // The listener shares this process, so a malformed intent or a failed write must not crash it.
        try {
            val storage = RuleStorage(context)
            val ids = RuleAutomation.targetIds(
                storage.getRules(),
                intent.getStringExtra(RuleAutomation.EXTRA_RULE_IDS)
            )
            if (ids.isEmpty()) {
                Log.w(TAG, "Ignored: no rule has any of the given ids")
                return
            }
            storage.setEnabledByIds(ids, enabled)
            context.sendBroadcast(
                Intent(RuleAutomation.ACTION_RULES_UPDATED).setPackage(context.packageName)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Could not change rules", e)
        }
    }

    private companion object {
        const val TAG = "RuleAutomation"
    }
}
