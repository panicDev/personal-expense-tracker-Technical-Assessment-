# Screenshots

Place screenshots here. Recommended captures:

| File | State |
|---|---|
| `empty.png` | Empty list (no expenses yet) |
| `list.png` | Populated list with summary card |
| `search.png` | Search active with results |
| `filter.png` | Category filter chip selected |
| `swipe.png` | Swipe-to-delete revealed (red background) |
| `confirm.png` | Delete confirmation dialog |
| `add.png` | Add expense form filled |
| `validation.png` | Validation error (red text on field) |

## How to capture

### Android emulator
```bash
# Take screenshot via adb
adb exec-out screencap -p > screenshots/empty.png

# Or use Android Studio's Logcat > Screenshot button
```

### iOS simulator
```bash
# Cmd+S in simulator, or:
xcrun simctl io booted screenshot screenshots/empty.png
```

### GIF demo (optional)
```bash
scrcpy --record demo.mp4    # record
ffmpeg -i demo.mp4 -vf "fps=10,scale=320:-1" demo.gif   # convert
```
