# Shadow Dungeon

A top-down dungeon shooter I made in Java with the Bagel game library. You fight through two battle rooms of enemies to reach the end room, collecting coins along the way to upgrade your gun and restore your health.

## The game

You start in the prep room and pick a character. The **Robot** earns an extra 5 coins for every Bullet Kin it kills. The **Marine** is immune to river damage. Once you've picked, you go through the door into Room A, then Room B, and finally the end room.

Walking into a battle room locks the doors behind you and wakes up the enemies. The doors only unlock again once every enemy in the room is dead.

- **Bullet Kin** have 100 HP and shoot a fireball at you every 360 frames. Each one is worth 10 coins.
- **Ashen Bullet Kin** are tougher, with 150 HP. They shoot every 240 frames and are worth 20 coins.
- **Key Bullet Kin** have 30 HP and don't shoot. They patrol a fixed route of waypoints and drop a key when they die.

Fireballs do 10 damage, and touching any enemy drains your health for as long as you're in contact.

You aim with the mouse and hold left click to shoot, with a 30-frame cooldown between shots. Bullets and fireballs both travel in a straight line toward where they were aimed. Walls, tables, baskets and locked doors all stop projectiles. Tables and baskets break when you shoot them, and each basket gives you 20 coins. Rivers do 0.2 damage per frame while you stand in them, unless you're playing as the Marine.

Treasure boxes need a key to open. Stand on one and press K to spend a key and get its coins.

Pressing space opens the store and pauses the game. In the store, 50 coins buys either +50 health or a weapon upgrade. Your weapon goes from Standard (30 damage) to Advanced (50) to Elite (100).

You lose if your health drops to 0. You win if you reach the end room. Either way, you can stand in the restart area and press Enter to play again.

**Controls:** WASD to move, mouse to aim, left click to shoot, R or M in the prep room to pick the Robot or Marine, space for the store, L to buy a weapon upgrade, E to buy health, P to reset the game from the store, K to open a treasure box, Enter to restart, and Esc to quit.

## How it's built

`ShadowDungeon` is the main game loop. It builds the four rooms (`PrepRoom`, two `BattleRoom`s and `EndRoom`), tracks which room you're in, and handles moving the player between rooms through `Door`s. It also freezes the current room while the store is open.

Enemies extend an abstract `Enemy` class. `AshenBulletKin` extends `BulletKin` and changes its stats, fire rate and reward. `Bullet` and `Fireball` both extend `Projectile`, which works out a normalised direction vector when it's created and moves along it every frame. Anything that can be shot implements a `Damageable` interface: enemies, tables and baskets. Tables and baskets also extend an `Obstacle` base class.

All the level data and game values live in `res/app.properties`. That covers every entity position, the enemy patrol routes, health, damage, speeds, costs and rewards, so you can change the layout and balance without touching the code. All the on-screen text is in `res/message.properties`.

One thing I noticed is that the game runs faster on a high refresh rate monitor. It ran noticeably quicker on my 180 Hz monitor than at 60 Hz. That's because movement, projectiles and cooldowns are all measured per frame rather than in real time.

## Running it

You'll need Java 17 and Maven. Bagel and LWJGL are pulled in through `pom.xml`, and Maven picks the right native libraries for your OS.

```
mvn compile
mvn exec:java -Dexec.mainClass=ShadowDungeon
```

Run it from the project root so the game can find the `res/` folder. You can also open the project in IntelliJ and run `ShadowDungeon.main`.
