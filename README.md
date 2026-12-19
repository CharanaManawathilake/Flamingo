# Flamingo

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_foreground.png" alt="Flamingo icon" width="120" />

**Flamingo** is an Android app that organizes your files automatically. Set up rules for which files to
move, copy, or delete, and where they go, then run them on demand or on a schedule.

> Flamingo is a modified version of [FilePipe](https://github.com/bikram-agarwal/FilePipe) by Bikram Agarwal,
> distributed under the GNU General Public License v3.0. It is an independent fork and is not affiliated with
> or endorsed by the original author.

## Download

Get the latest APK from [Releases](https://github.com/CharanaManawathilake/Flamingo/releases/latest).
Requires Android 12 (API 31) or newer.

## What's different from upstream

- **Monthly schedules**: run a rule every 1–12 months on a chosen day, counted from the start or the end of
  the month, at a chosen time. Days that don't exist in a short month fall back to its last (or first) day.
- New name, icon, and pink-purple default theme.
- Update checks point at this repository's releases.

See [CHANGELOG](docs/CHANGELOG.md) for details.

## Features

- **Rule-based automation**: templates, include/exclude patterns, wildcards, regular expressions, size, age,
  and orientation filters, recursive scanning, and sidecar files (`.xmp`, `.aae`, `.srt`, ...).
- **Actions**: move, copy, or delete, with skip, overwrite, or rename on conflict.
- **Schedules**: hourly, daily, weekly, or monthly.
- **Safety**: preview before running, cancel mid-run, undo from history, and a 30-day rule trash.
- **History, groups, batch actions, home screen shortcuts, and backup/restore.**
- **Material 3** with light, dark, and OLED themes and customizable colors.

## Building

```sh
./gradlew :app:assembleGithubDebug
```

## License

Licensed under the [GNU General Public License v3.0](LICENSE). The original FilePipe source code is copyright
its author. Modifications in this fork are released under the same license.
