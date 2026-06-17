# Resources

## sounds/

| File | Purpose |
|------|---------|
| `move.wav` | Piece slides to new intersection |
| `eat.wav` | Tiger sandwich capture |
| `win.wav` | Victory dialog |

Regenerate placeholders:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-sounds.ps1
```

## images/ (optional)

The default UI draws pieces with **Unicode** symbols (虎 / 犬) and vector circles. To use bitmap icons instead:

| File | Suggested size | Description |
|------|----------------|-------------|
| `tiger.png` | 64×64 | Gold tiger face or stylized 虎 |
| `dog.png` | 48×48 | Silver/gray dog or 犬 |
| `board_bg.png` | 512×512 | Subtle parchment or lacquer texture (optional background) |

Wire images in `BoardPanel` by loading with `ImageIO.read(getClass().getResource("/images/tiger.png"))` and toggling off Unicode mode.

## saves/ (bonus)

Serialized `GameSnapshot` files from **Save** in the game menu. Sample: `saves/sample-game.ser` (mid-game snapshot).
