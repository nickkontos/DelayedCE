# DelayedCE

Delays ConditionalEvents call actions by a configurable number of ticks so vanilla announcements appear first.

## What it does
- Hooks advancement, death, join, and quit events.
- Calls ConditionalEvents “call” events after a delay.
- Skips death calls in specific worlds (e.g., purgatory).

## Config (`plugins/DelayedCE/config.yml`)
- `delay_ticks`: tick delay before calling CE events.
- `advancement_events`: list of CE call event names to fire on advancements.
- `death_events`: list of CE call event names to fire on deaths.
- `death_skip_worlds`: list of world names to skip death events in.
- `join_events`: list of CE call event names to fire on join.
- `quit_events`: list of CE call event names to fire on quit.

### Variables passed to ConditionalEvents
- Advancements: `advancement_key` (e.g., `minecraft:adventure/kill_a_mob`).
- Deaths: `cause` (Bukkit `DamageCause`).

## Commands
- `/cedelay reload` (permission `delayedce.reload`)

## Build
- Java 21 (class file version 65)
- Paper 1.21.x

## Related
- ConditionalEvents: https://www.spigotmc.org/resources/conditional-events.82274/
