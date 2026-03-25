# 🎮 GamesLeague Backend System

## 📚 Overview
This project implements the **backend system** for a Games League application as part of the **ECM1410 Pair Programming Coursework (2025 T2)**.

The system allows groups of players to:
- Create accounts
- Join leagues
- Record game scores (e.g. Wordle-style games)
- View dynamically calculated league tables

The backend is designed to integrate with a pre-built frontend via a defined interface.

---

## 🧩 Project Structure

The full system consists of two parts:

### 1. Frontend (Provided)
- Handles user interaction
- Allows users to create accounts, manage leagues, and view results
- Communicates with backend via `GamesLeagueInterface.java`

⚠️ *This component is provided and must not be modified.*

---

### 2. Backend (Implemented in this project)
This repository contains the backend implementation, including:

- `GamesLeague` class (implements the interface)
- Supporting object-oriented classes for:
  - Players
  - Leagues
  - Matches / Scores
  - Data storage and processing

---

## 🛠️ Technologies Used
- Java
- Object-Oriented Programming (OOP)
- Interfaces & Abstraction
- Collections Framework (e.g. ArrayList, HashMap)

---

## 📌 Features

### 👤 Player Management
- Create and store player accounts
- Unique player identification

### 🏆 League Management
- Create leagues
- Add/remove players
- Track league membership

### 🎯 Score Tracking
- Record game results for players
- Support for games like Wordle (score-based input)

### 📊 League Tables
- Automatically calculate rankings
- Sort players based on performance
- Retrieve up-to-date standings

---

## 🧱 System Design

The backend follows key OOP principles:

- **Encapsulation**: Data stored within classes with controlled access
- **Abstraction**: Interface-driven design (`GamesLeagueInterface`)
- **Modularity**: Separate classes for players, leagues, and scores
- **Scalability**: Easy to extend with new game types or scoring systems

---

## 📂 Key Files

| File | Description |
|------|------------|
| `GamesLeague.java` | Main implementation of the system |
| `GamesLeagueInterface.java` | Provided interface (must not be modified) |
| `UserInterface.md` | Explains frontend-backend interaction |
| `ChangeLog.md` | Tracks updates to specification |

---

## ⚠️ Important Constraints

- ❌ Do NOT modify any provided files
- ✅ Your implementation must strictly follow the interface
- 🔄 Regularly check `ChangeLog.md` for updates

---

## 🚀 How It Works

1. The frontend calls methods defined in `GamesLeagueInterface`
2. Your `GamesLeague` class processes the request
3. Data is stored and updated using backend classes
4. Results are returned to the frontend for display

---

## 🧪 Example Workflow

1. Create players
2. Create a league
3. Add players to the league
4. Record game scores
5. Retrieve and display league table

---

## 👥 Contributors
- *Your Name*
- *Partner Name*

---

## 📖 Notes

This project focuses on:
- Backend system design
- Clean OOP implementation
- Working with predefined interfaces
- Collaborative development

---

## ✅ Completion Status
✔ Backend implementation complete  
✔ Interface fully implemented  
✔ Ready for frontend integration  

---
