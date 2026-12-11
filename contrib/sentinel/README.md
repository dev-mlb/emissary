# Sentinel

Sentinel watches Emissary mobile agents and alerts when work stops making progress.

## Why it matters

A stuck agent can hold a worker thread and slow or stop processing. Sentinel turns that silent failure into a visible alert or a controlled recovery.

## How it works

1. Every polling interval Sentinel inspects the active mobile agents.
2. It records how long each agent stays in the same place.
3. It compares stuck agents with the current agent pool size.
4. It runs the configured rules.
5. When every rule matches, it triggers the configured action.

Only active agents are evaluated. Idle threads count as available capacity.

## Safety

- Sentinel is disabled by default.
- Destructive actions require explicit approval.
- The terminating actions are Exit, Kill, and Stop.
- Without `ALLOW_TERMINATING_ACTIONS = true` Sentinel uses Notify instead.
- An agent that disappears gets one grace poll before its tracker is dropped. This avoids resetting timers during a short namespace gap.

## Threshold guidance

- `PLACE_THRESHOLD` is greater than 0 and at most 1.
- The denominator is the current agent pool size, not the configured maximum.
- The current pool includes active and idle threads.
- If threads are lost the pool shrinks, so a 100% threshold remains reachable.
- A threshold of `0.75` means three stuck agents out of four current threads is enough to fire.

## Migrating from older Sentinel

Most users need no changes. Existing protocol files and built-in actions keep the same configuration keys.

If you built custom extensions, review these changes.

- Custom actions now receive a `SentinelEvent` with the affected agents, matched rule names, and detection time.
- The old `Tracker` type is gone. Use `AgentTracker`.
