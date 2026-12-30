# Chorus Links (UNOFFICIAL) for Fabric 1.21.1

Eat a chorus fruit to travel to a nearby Chorus Link. Surround a chorus fruit with eight gold ingots to craft a golden fruit. Surround that fruit with eight purpur blocks to craft a link. Use an enchanted golden chorus fruit on a link to bind it.

## Install

Install on both sides with Java 21, Fabric Loader 0.16.14+, Fabric API, Cloth Config 15.0.140+ and Cardinal Components API 6.1.3 for Minecraft 1.21.1. Mod Menu is optional.

## Build

Run python prepare.py with Python 3.10+ to verify and extract the two Cardinal Components compile dependencies. Then run gradle build with Gradle 8.14.3 and JDK 21. The full Cardinal Components API is needed at runtime.

## Changes and attribution

Adapted by JustHari01 on 2026-12-30 from [Chorus Links 1.9.1 by Pepperoni\_\_Jabroni\_\_](https://github.com/Pepperoni-Jabroni/ChorusLinks/tree/0420fe177b0a4f35db1bb589f651fe832515f025). Distributed under the upstream [GNU GPL v3](LICENSE).

Updated item components, loot hooks, recipes, block events and world data. Link locations now belong to each world independently. Replacing a link removes it from the index. Ship generation inserts the link in an empty space without redistributing a full ship template.

Five dedicated server checks passed with the three fruit types, nearest link selection and link replacement. The test bot logged a packet decoding warning and the server logged movement warnings, although server positions matched the expected destinations. Pre-bound enchanted fruit reached the correct Overworld and Nether positions in both directions. Two naturally generated End ships contained links at the expected positions after rotation (90 and 180 degrees). Client UI and manual binding remain unverified.

AI tools assisted with porting, testing, icon preparation and documentation.

