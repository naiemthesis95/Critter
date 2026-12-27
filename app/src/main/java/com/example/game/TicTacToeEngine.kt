package com.example.game

import com.example.model.Difficulty
import com.example.model.GameResult
import com.example.model.Player
import kotlin.random.Random

object TicTacToeEngine {

    val WIN_LINES: List<List<Int>> = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    fun evaluate(board: List<Player?>): GameResult {
        for (line in WIN_LINES) {
            val first = board[line[0]]
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                return GameResult.Win(winner = first, winningLine = line)
            }
        }
        return if (board.none { it == null }) GameResult.Draw else GameResult.InProgress
    }

    fun availableMoves(board: List<Player?>): List<Int> =
        board.indices.filter { board[it] == null }

    fun pickBotMove(
        board: List<Player?>,
        botPlayer: Player,
        difficulty: Difficulty,
        random: Random = Random.Default
    ): Int? {
        val empties = availableMoves(board)
        if (empties.isEmpty()) return null

        return when (difficulty) {
            Difficulty.EASY -> {
                // Playful & forgiving: 25% chance to spot an immediate win, otherwise random
                if (random.nextFloat() < 0.25f) {
                    findImmediateWin(board, botPlayer) ?: empties.random(random)
                } else {
                    empties.random(random)
                }
            }

            Difficulty.MEDIUM -> {
                // Takes wins, blocks obvious threats, likes center, occasionally makes cute slip-ups
                findImmediateWin(board, botPlayer)?.let { return it }
                if (random.nextFloat() < 0.8f) {
                    findImmediateWin(board, botPlayer.opponent())?.let { return it }
                }
                if (4 in empties && random.nextFloat() < 0.65f) {
                    return 4
                }
                val corners = empties.filter { it in listOf(0, 2, 6, 8) }
                if (corners.isNotEmpty() && random.nextFloat() < 0.55f) {
                    return corners.random(random)
                }
                empties.random(random)
            }

            Difficulty.HARD -> {
                // Smart minimax with small tie-break variety among equally optimal moves
                pickBestMoveMinimax(board, botPlayer, random)
            }
        }
    }

    fun suggestHint(
        board: List<Player?>,
        player: Player,
        random: Random = Random.Default
    ): Int? {
        val empties = availableMoves(board)
        if (empties.isEmpty()) return null
        findImmediateWin(board, player)?.let { return it }
        findImmediateWin(board, player.opponent())?.let { return it }
        return pickBestMoveMinimax(board, player, random)
    }

    private fun findImmediateWin(board: List<Player?>, player: Player): Int? {
        for (line in WIN_LINES) {
            val marks = line.map { board[it] }
            if (marks.count { it == player } == 2 && marks.count { it == null } == 1) {
                return line[marks.indexOf(null)]
            }
        }
        return null
    }

    private fun pickBestMoveMinimax(
        board: List<Player?>,
        player: Player,
        random: Random
    ): Int? {
        val empties = availableMoves(board)
        if (empties.isEmpty()) return null
        val mutableBoard = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (move in empties) {
            mutableBoard[move] = player
            val score = minimax(
                board = mutableBoard,
                depth = 0,
                isMaximizing = false,
                maxPlayer = player
            )
            mutableBoard[move] = null
            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(move)
            } else if (score == bestScore) {
                bestMoves.add(move)
            }
        }
        return bestMoves.random(random)
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        maxPlayer: Player
    ): Int {
        when (val result = evaluate(board)) {
            is GameResult.Win -> {
                return if (result.winner == maxPlayer) 10 - depth else depth - 10
            }

            is GameResult.Draw -> return 0
            is GameResult.InProgress -> Unit
        }

        val currentPlayer = if (isMaximizing) maxPlayer else maxPlayer.opponent()
        var best = if (isMaximizing) Int.MIN_VALUE else Int.MAX_VALUE

        for (i in 0..8) {
            if (board[i] != null) continue
            board[i] = currentPlayer
            val score = minimax(board, depth + 1, !isMaximizing, maxPlayer)
            board[i] = null
            best = if (isMaximizing) maxOf(best, score) else minOf(best, score)
        }
        return best
    }
}
