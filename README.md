# Cocoa Piston CE

A Better Than Wolves: Community Edition (BTW CE) addon that fixes a long-standing vanilla oversight, allowing cocoa beans to correctly move with jungle logs when pushed or pulled by pistons.

## Overview
In vanilla Minecraft 1.6.4 and BTW, cocoa beans attached to jungle logs break or drop as items when a piston attempts to move the log. This addon introduces sophisticated movement logic to ensure that cocoa beans stay attached during piston pushes and sticky piston retractions.

### Features
* **Piston Push Support**: Cocoa beans safely travel with jungle logs when pushed by standard or sticky pistons.
* **Piston Pull Support**: Sticky pistons successfully pull the log along with any attached cocoa beans.
* **Preserves Growth Stages**: Metadata is fully maintained during movement, meaning fully grown beans stay grown and babies stay babies.
* **Optimized Logic**: Zero background processing overhead. The mod only intervenes during the exact ticks a piston extends or retracts.

## Installation
1. Ensure you have [Better Than Wolves CE](https://github.com/BTW-Community/BTW-Public) installed.
2. Download the latest `cocoapiston-ce-1.0.0.jar` from the Releases page.
3. Drop the `.jar` file into your `.minecraft/mods` folder.

## Development
This mod is built using the Fabric/Loom toolchain adapted for BTW CE.

To build from source:
```bash
./gradlew build
```
The compiled jar will be available in `build/libs/`.

## License
MIT License
