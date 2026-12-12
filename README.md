<p align="center"> 
	<img alt="carcassonne logo" src="src/main/resources/splash@200pct.png?raw=true" width="500">
</p>

[![CI status](https://github.com/tsaglam/Carcassonne/actions/workflows/build.yml/badge.svg)](https://github.com/tsaglam/Carcassonne/actions)
[![Latest Release](https://img.shields.io/github/release/tsaglam/Carcassonne.svg)](https://github.com/tsaglam/Carcassonne/releases/latest)
[![GitHub commit activity](https://img.shields.io/github/commit-activity/y/tsaglam/Carcassonne)](https://github.com/tsaglam/Carcassonne/pulse)
[![License](https://img.shields.io/github/license/tsaglam/Carcassonne?color=informational)](https://github.com/tsaglam/Carcassonne/blob/main/LICENSE)

This is a slightly adapted, digital version of the board game Carcassonne. <br>
Carcassonne is a tile-based board game in a medieval setting created by [Klaus-Jürgen Wrede](https://www.kjwrede.de/) and published by [Hans im Glück](https://www.hans-im-glueck.de/).
This project implements Carcassonne as an open-source, platform-independent computer game that supports up to five players simultaneously via a shared-screen multiplayer mode. It stays true to Carcassonne's original look and gameplay while making some changes, such as new tiles and minor tweaks to the emblems. It currently includes the complete main game, some features from extensions, and some entirely new functionality.
The official rules can be found here: [Part 1](https://images.zmangames.com/filer_public/d5/20/d5208d61-8583-478b-a06d-b49fc9cd7aaa/zm7810_carcassonne_rules.pdf), [Part 2](https://images.zmangames.com/filer_public/14/af/14af825c-9879-42b8-851d-35ce41df7767/carcassonne-supplement.pdf).
This is my personal project I work on (infrequently) whenever I have time available.
Development started in 2016, and since then, this computer game has been an ongoing project...

<p align="center">
	<img alt="a screenshot of the game" src="preview.jpg?raw=true" width="850">
</p>

### More Information
For more information about the board game, this computer game implementation, or the technical details behind this project, check out the [wiki page](https://github.com/tsaglam/Carcassonne/wiki).

### Latest Release
The latest release can be found [here](https://github.com/tsaglam/Carcassonne/releases/latest), and all releases can be found [here](https://github.com/tsaglam/Carcassonne/releases).

### Download & Run
Download the installer for your system from the [latest release](https://github.com/tsaglam/Carcassonne/releases/latest). The installers bring their own Java runtime, so no Java installation is needed:
 - **macOS** (Apple Silicon): open the `.dmg` file and drag Carcassonne onto Applications. The app is not signed, so macOS blocks the first launch: open *System Settings → Privacy & Security* and choose *Open Anyway*.
 - **Windows**: run the `.msi` file. It installs Carcassonne for your user and adds a Start menu entry and a desktop shortcut. If SmartScreen warns about the unsigned installer, choose *More info*, then *Run anyway*.
 - **Linux** (Debian, Ubuntu): install the `-amd64.deb` or `-arm64.deb` file matching your processor, for example with `sudo apt install ./Carcassonne-*-amd64.deb`.

On any other system, use the Jar file, which requires Java SE 25 or newer:
 1. Download and install [Java SE 25](https://www.oracle.com/de/java/technologies/javase-downloads.html) or a newer version.
 2. Download the `.jar` file from the [latest release](https://github.com/tsaglam/Carcassonne/releases/latest) and run it.

### Feedback & Suggestions
If you have any feedback on the game or if you have suggestions for new features, just let me know (or open up a new issue)!
