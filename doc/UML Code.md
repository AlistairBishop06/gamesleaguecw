@startuml GamesLeague UML - Complete System

' Core Classes
class GamesLeagueInterface {
    <<interface>>
    ' Player Management
    +getPlayerIds(): int[]
    +createPlayer(email: String, displayName: String, name: String, phone: String): int
    +deactivatePlayer(playerId: int): void
    +isDeactivatedPlayer(playerId: int): boolean
    +updatePlayerDisplayName(playerId: int, displayName: String): void
    +getPlayerId(email: String): int
    +getPlayerDisplayName(playerId: int): String
    +getPlayerEmail(playerId: int): String
    +getPlayerLeagues(playerId: int): int[]
    +getPlayerOwnedLeagues(playerId: int): int[]
    +getPlayerInvites(playerId: int): int[]
    +getPlayerRoundsPlayed(playerId: int): int
    +getPlayerRoundsPercentage(playerId: int): double
    +getPlayerJoinDate(playerId: int): LocalDate
    
    ' League Management
    +getLeagueIds(): int[]
    +createLeague(owner: int, name: String, gameType: GameType): int
    +removeLeague(leagueId: int): void
    +getLeagueName(leagueId: int): String
    +updateLeagueName(leagueId: int, newName: String): void
    +invitePlayerToLeague(leagueId: int, email: String): void
    +acceptInviteToLeague(leagueId: int, playerId: int): void
    +removeInviteFromLeague(leagueId: int, email: String): void
    +getLeagueEmailInvites(leagueId: int): String[]
    +getLeaguePlayerInvites(leagueId: int): int[]
    +getLeaguePlayers(leagueId: int): int[]
    +getLeagueOwners(leagueId: int): int[]
    +getLeagueStatus(leagueId: int): Status
    +setLeagueStartDate(leagueId: int, day: int): void
    +setLeagueEndDate(leagueId: int, day: int): void
    +getLeagueStartDate(leagueId: int): int
    +getLeagueCloseDate(leagueId: int): int
    +resetLeague(leagueId: int): void
    +cloneLeague(leagueId: int, newName: String): int
    +isLeaguePlayerActive(leagueId: int, playerId: int): boolean
    +setLeaguePlayerInactive(leagueId: int, playerId: int): void
    +setLeaguePlayerActive(leagueId: int, playerId: int): void
    +addOwner(leagueId: int, playerId: int): void
    +removeOwner(leagueId: int, playerId: int): void
    
    ' Game Reporting and Scoring
    +registerGameReport(day: int, leagueId: int, playerId: int, gameReport: String): void
    +getGameReport(day: int, leagueId: int, playerId: int): String
    +registerDayScores(day: int, leagueId: int, scores: int[]): void
    +voidDayPoints(day: int, leagueId: int): void
    +getDayStatus(leagueId: int, day: int): Status
    +getDayScores(leagueId: int, day: int): int[]
    +getDayPoints(leagueId: int, day: int): int[]
    +getDayRanking(leagueId: int, day: int): int[]
    +getWeekStatus(leagueId: int, day: int): Status
    +getWeekPoints(leagueId: int, day: int): int[]
    +getWeekRanking(leagueId: int, day: int): int[]
    +getMonthStatus(leagueId: int, day: int): Status
    +getMonthPoints(leagueId: int, day: int): int[]
    +getMonthRanking(leagueId: int, day: int): int[]
    +getYearStatus(leagueId: int, day: int): Status
    +getYearPoints(leagueId: int, day: int): int[]
    +getYearRanking(leagueId: int, day: int): int[]
    
    ' Data Management
    +eraseGamesLeagueData(): void
    +saveGamesLeagueData(filename: String): void
    +loadGamesLeagueData(filename: String): void
}

class GamesLeague {
    -players: Map<Integer, Player>
    -leagues: Map<Integer, League>
    -nextPlayerId: int
    -nextLeagueId: int
    
    +GamesLeague()
    +createPlayer(email: String, displayName: String, name: String, phone: String): int
    +createLeague(owner: int, name: String, gameType: GameType): int
    +deactivatePlayer(playerId: int): void
    +isDeactivatedPlayer(playerId: int): boolean
    +updatePlayerDisplayName(playerId: int, displayName: String): void
    +getPlayerId(email: String): int
    +getPlayerDisplayName(playerId: int): String
    +getPlayerEmail(playerId: int): String
    +getPlayerLeagues(playerId: int): int[]
    +getPlayerOwnedLeagues(playerId: int): int[]
    +getPlayerInvites(playerId: int): int[]
    +getPlayerRoundsPlayed(playerId: int): int
    +getPlayerRoundsPercentage(playerId: int): double
    +getPlayerJoinDate(playerId: int): LocalDate
    +removeLeague(leagueId: int): void
    +getLeagueName(leagueId: int): String
    +updateLeagueName(leagueId: int, newName: String): void
    +invitePlayerToLeague(leagueId: int, email: String): void
    +acceptInviteToLeague(leagueId: int, playerId: int): void
    +removeInviteFromLeague(leagueId: int, email: String): void
    +getLeagueEmailInvites(leagueId: int): String[]
    +getLeaguePlayerInvites(leagueId: int): int[]
    +getLeaguePlayers(leagueId: int): int[]
    +getLeagueOwners(leagueId: int): int[]
    +getLeagueStatus(leagueId: int): Status
    +setLeagueStartDate(leagueId: int, day: int): void
    +setLeagueEndDate(leagueId: int, day: int): void
    +getLeagueStartDate(leagueId: int): int
    +getLeagueCloseDate(leagueId: int): int
    +resetLeague(leagueId: int): void
    +cloneLeague(leagueId: int, newName: String): int
    +isLeaguePlayerActive(leagueId: int, playerId: int): boolean
    +setLeaguePlayerInactive(leagueId: int, playerId: int): void
    +setLeaguePlayerActive(leagueId: int, playerId: int): void
    +addOwner(leagueId: int, playerId: int): void
    +removeOwner(leagueId: int, playerId: int): void
    +registerGameReport(day: int, leagueId: int, playerId: int, gameReport: String): void
    +getGameReport(day: int, leagueId: int, playerId: int): String
    +registerDayScores(day: int, leagueId: int, scores: int[]): void
    +voidDayPoints(day: int, leagueId: int): void
    +getDayStatus(leagueId: int, day: int): Status
    +getDayScores(leagueId: int, day: int): int[]
    +getDayPoints(leagueId: int, day: int): int[]
    +getDayRanking(leagueId: int, day: int): int[]
    +getWeekStatus(leagueId: int, day: int): Status
    +getWeekPoints(leagueId: int, day: int): int[]
    +getWeekRanking(leagueId: int, day: int): int[]
    +getMonthStatus(leagueId: int, day: int): Status
    +getMonthPoints(leagueId: int, day: int): int[]
    +getMonthRanking(leagueId: int, day: int): int[]
    +getYearStatus(leagueId: int, day: int): Status
    +getYearPoints(leagueId: int, day: int): int[]
    +getYearRanking(leagueId: int, day: int): int[]
    +eraseGamesLeagueData(): void
    +saveGamesLeagueData(filename: String): void
    +loadGamesLeagueData(filename: String): void
}

class Player {
    -playerId: int
    -email: String
    -displayName: String
    -name: String
    -phone: String
    -joinDate: LocalDate
    -isDeactivated: boolean
    -status: Status
    
    +Player(playerId: int, email: String, displayName: String, name: String, phone: String)
    +getPlayerId(): int
    +getEmail(): String
    +getDisplayName(): String
    +setDisplayName(displayName: String): void
    +getName(): String
    +getPhone(): String
    +getJoinDate(): LocalDate
    +isDeactivated(): boolean
    +deactivate(): void
    +getStatus(): Status
    +setStatus(status: Status): void
}

class League {
    -leagueId: int
    -name: String
    -ownerId: int
    -gameType: GameType
    -players: List<Integer>
    -owners: Set<Integer>
    -invitedPlayers: Set<Integer>
    -invitedEmails: Set<String>
    -activePlayers: Set<Integer>
    -startDate: int
    -endDate: int
    -dailyScores: Map<Integer, List<Integer>>
    -leaguePoints: Map<Integer, Integer>
    -gameReports: Map<String, String>
    -dayScores: Map<String, int[]>
    -dayPoints: Map<String, int[]>
    
    +League(leagueId: int, name: String, ownerId: int, gameType: GameType)
    +getLeagueId(): int
    +getName(): String
    +setName(name: String): void
    +getOwnerId(): int
    +getGameType(): GameType
    +getPlayers(): List<Integer>
    +addPlayer(playerId: int): void
    +removePlayer(playerId: int): void
    +invitePlayer(playerId: int): void
    +acceptInvite(playerId: int): void
    +removeInvite(playerId: int): void
    +setPlayerActive(playerId: int): void
    +setPlayerInactive(playerId: int): void
    +isPlayerActive(playerId: int): boolean
    +setStartDate(day: int): void
    +getStartDate(): int
    +setEndDate(day: int): void
    +getEndDate(): int
    +recordScore(playerId: int, score: int): void
    +getLeaguePoints(): Map<Integer, Integer>
    +getWeeklyRanking(): List<Map.Entry<Integer, Integer>>
    +registerGameReport(day: int, playerId: int, gameReport: String): void
    +getGameReport(day: int, playerId: int): String
    +registerDayScores(day: int, scores: int[]): void
    +getDayScores(day: int): int[]
    +voidDayPoints(day: int): void
    +getDayStatus(day: int): Status
    +getDayPoints(day: int): int[]
    +getDayRanking(day: int): int[]
    +getWeekStatus(day: int): Status
    +getWeekPoints(day: int): int[]
    +getWeekRanking(day: int): int[]
    +getMonthStatus(day: int): Status
    +getMonthPoints(day: int): int[]
    +getMonthRanking(day: int): int[]
    +getYearStatus(day: int): Status
    +getYearPoints(day: int): int[]
    +getYearRanking(day: int): int[]
    +addOwner(playerId: int): void
    +removeOwner(playerId: int): void
    +isOwner(playerId: int): boolean
    +getOwners(): Set<Integer>
    +resetScores(): void
    +isValidDay(day: int): boolean
    +isValidWeek(day: int): boolean
    +isValidMonth(day: int): boolean
    +isValidYear(day: int): boolean
}

enum Status {
    PENDING
    IN_PROGRESS
    CLOSED
}

enum GameType {
    DICEROLL
    WORDMASTER
}

' Core Relationships
GamesLeagueInterface <|.. GamesLeague : implements
GamesLeague "1" *-- "*" Player : manages
GamesLeague "1" *-- "*" League : manages
League "1" *-- "*" Player : contains
Player "1" *-- "1" Status : has
League "1" *-- "1" GameType : has

' Detailed Relationships
GamesLeague "1" *-- "*" Player : "creates and manages"
GamesLeague "1" *-- "*" League : "creates and manages"
League "1" *-- "*" Player : "invites and tracks"
League "1" *-- "*" Player : "records scores for"
League "1" *-- "*" Player : "manages active status"
League "1" *-- "*" Player : "tracks points for"
League "1" *-- "*" Player : "stores game reports for"
League "1" *-- "*" Player : "manages ownership"
Player "1" *-- "1" Status : "indicates current state"
League "1" *-- "1" GameType : "specifies game type"

' Relationship Notes
note right of GamesLeague
  Maintains collections of
  players and leagues
end note

note right of League
  Manages player participation,
  scoring, and league status
end note

note right of Player
  Represents a user in the system
  with their personal information
end note

@enduml 