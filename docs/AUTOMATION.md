# Automation

Automation apps such as Tasker, MacroDroid and Automate can turn rules on and off by sending a broadcast intent, for example to enable a set of rules when a meeting starts and disable them when it ends.

## Setup

1. Turn on **Settings → External automation**. It is off by default, because while it is on any installed app can send these intents.
2. Open a rule, tap **Advanced Configuration**, then tap **Copy rule ID**. Repeat for each rule you want to control.
3. In your automation app, add an action that sends an intent with these values:

| Field | Value |
|---|---|
| Action | `com.donotnotify.donotnotify.action.ENABLE_RULES` or `com.donotnotify.donotnotify.action.DISABLE_RULES` |
| Package | `com.donotnotify.donotnotify` (required) |
| Target | Broadcast receiver |
| Extra | `rule_ids`: one or more rule IDs in one string, separated by commas |

IDs that don't match a rule are skipped. Deleting a rule and creating or importing it again gives it a new ID.

## Example: Tasker

Add the **Send Intent** action and fill in:

- **Action:** `com.donotnotify.donotnotify.action.ENABLE_RULES`
- **Extra:** `rule_ids:FIRST_ID,SECOND_ID`
- **Package:** `com.donotnotify.donotnotify`
- **Target:** Broadcast Receiver

Use the same values with `DISABLE_RULES` in the profile's exit task to turn the rules off again.

## Testing from a computer

```bash
adb shell am broadcast -p com.donotnotify.donotnotify \
  -a com.donotnotify.donotnotify.action.DISABLE_RULES --es rule_ids FIRST_ID,SECOND_ID
```

If nothing changes, `adb logcat -s RuleAutomation` shows why an intent was ignored.
