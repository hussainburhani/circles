# Elsie "OK-to-Wake" Light Routine (Google Home)

A Google Home automation for the **Elsie light** so Elsie only leaves her room
once the light turns **green**. The rest of the time the light is **off**, and
its stored default color is the standard warm **candlelight**.

## What it does

| Time | What happens |
|------|--------------|
| **6:00 AM** | Light turns **on** and **green** at full brightness — Elsie may leave her room. |
| **6:30 AM** | Color is reset to the **candlelight** warm color (~2000K), then the light is switched **off**. |
| All other times | Stays **off**. Candlelight is just the color it will show the next time it's turned on. |

## How to install

1. Open the **Google Home** app.
2. Go to **Automations** → **+** (Add) → **Create your own** (use the
   **script editor**, sometimes shown as "Write your own").
3. Paste the contents of [`elsie-light-routine.yaml`](./elsie-light-routine.yaml).
4. Tap **Save**.

## Customizing

- **Device/room name** — the script targets `Elsie light - Elsie`
  (`device name - room name`). If you rename either, update **both** references
  in the YAML to match exactly, or Google Home will not validate it.
- **Times** — edit the `at:` values (`6:00 AM` / `6:30 AM`).
- **Green** — set via `spectrumRGB: 65280` (0x00FF00). Change the value for a
  different shade.
- **Candlelight** — set via `temperature: 2000` (Kelvin). Lower is warmer/more
  orange; raise toward `2200` if your bulb's minimum is higher.

> Note: Google Home automations require the bulb to support the color
> (`ColorSetting`) and brightness (`Brightness`) traits. Most color smart bulbs
> do. The `temperature` value must be within your bulb's supported Kelvin range.
