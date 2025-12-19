# 🐍 Snake & Ladder Game 🪜

A Java Swing implementation of the classic Snake & Ladder board game for a college final project.

## ✨ Features

### Core Gameplay
- **8x8 Board** (64 cells) with linked list data structure
- **Multi-player** support (2-6 players)
- **Probability Dice** - 80% green (forward) / 20% red (backward)
- **Snakes** 🐍 - Land on snake head, slide down to tail
- **Ladders** 🪜 - Land on ladder bottom, climb to top
- **Star Bonus** ⭐ - Every 5th cell grants extra turn
- **Score Gems** 💎 - Random bonus points to collect

### Polish Features
- **Space to Roll** - Press SPACE key for quick dice roll
- **Animated Arrows** - Shows snake/ladder destination before moving
- **Floating Scores** - "+50" popup when collecting gems
- **Win Confetti** 🎊 - Celebration animation when winning
- **Player Tokens** - 3D-style with shadow and shine
- **Help Button** ❓ - Shows game rules and controls
- **Sound Effects** - Background ambient and game sounds

### Statistics
- **Top 3 Scores** - PriorityQueue-based ranking
- **Top 3 Wins** - Persistent win counter
- **JSON Storage** - Stats saved between sessions

## 📋 Requirements
- Java 17+
- Docker (optional)

## 🚀 How to Run

### Without Docker
```bash
cd src
javac -d ../out Main.java model/*.java ui/*.java audio/*.java util/*.java
cd ../out
java Main
```

### With Docker
```bash
docker-compose up --build
```

## 🎮 Controls
| Key/Action | Function |
|------------|----------|
| SPACE | Roll dice |
| Click "🎲 LEMPAR DADU" | Roll dice |
| Click "❓" | Show help |
| Click "🔊/🔇" | Toggle sound |
| Click "🔄 Ulang" | Restart game |

## 📁 Project Structure
```
snakenladder/
├── src/
│   ├── Main.java              # Entry point
│   ├── model/
│   │   ├── BoardNode.java     # Linked list node
│   │   ├── Player.java        # Player entity
│   │   ├── PlayerQueue.java   # Turn management
│   │   ├── ScoreBoard.java    # Top scores (PriorityQueue)
│   │   └── GameBoard.java     # 8x8 board logic
│   ├── ui/
│   │   ├── GameFrame.java     # Main window
│   │   ├── BoardPanel.java    # Board rendering
│   │   ├── SidePanel.java     # Stats & controls
│   │   └── SetupDialog.java   # Player setup
│   ├── audio/
│   │   └── SoundManager.java  # Sound effects
│   └── util/
│       └── JsonStorage.java   # Stats persistence
├── data/
│   └── stats.json             # Saved statistics
├── Dockerfile
└── docker-compose.yml
```

## 🏗️ Data Structures Used
| Structure | Usage |
|-----------|-------|
| **Doubly LinkedList** | Board cells (64 nodes) |
| **LinkedList** | Player turn queue with addFirst/addLast |
| **PriorityQueue** | Top 3 scores and wins ranking |
| **HashMap** | Snake and ladder positions |

## 👥 Credits
College Final Project - Algorithms & Data Structures
