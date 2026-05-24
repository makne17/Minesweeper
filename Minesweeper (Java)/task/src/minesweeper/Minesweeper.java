package minesweeper;

import java.util.Random;
import java.util.Scanner;

public class Minesweeper {
    private static final char SYMBOL_MINE = 'X';
    private static final char SYMBOL_CELL = '.';
    private static final char SYMBOL_MARK = '*';
    private static final char SYMBOL_FREE = '/';
    private final int boardHeight;
    private final int boardWidth;
    private final int mineCount;
    private char[][] playField;
    private char[][] userField;
    private int markedMines;
    private int markedNonMines;

    public Minesweeper(int boardHeight, int boardWidth, int mineCount) {
        if (mineCount > boardHeight * boardWidth) {
            throw new IllegalArgumentException("Too many mines");
        }
        this.boardHeight = boardHeight;
        this.boardWidth = boardWidth;
        this.mineCount = mineCount;
        this.createPlayField();
    }

    private void createPlayField() {
        playField = new char[boardHeight][boardWidth];
        Random random = new Random();

        // Fill field with empty cells
        for (int y = 0; y < boardHeight; y++) {
            for (int x = 0; x < boardWidth; x++) {
                playField[y][x] = SYMBOL_CELL;
            }
        }

        // Place mines randomly
        int placedMines = 0;
        while (placedMines < mineCount) {
            int y = random.nextInt(boardHeight);
            int x = random.nextInt(boardWidth);

            if (playField[y][x] != SYMBOL_MINE) {
                playField[y][x] = SYMBOL_MINE;
                placedMines++;
            }
        }

        // insert hints
        for (int y = 0; y < boardHeight; y++) {
            for (int x = 0; x < boardWidth; x++) {
                if(playField[y][x] == SYMBOL_CELL) {
                    int counter = countNeighborMines(y, x);
                    if(counter != 0) {
                        playField[y][x] = Character.forDigit(counter, 10);
                    }
                }
            }
        }

        // create playfield for user
        userField = new char[boardHeight][boardWidth];
        for (int y = 0; y < boardHeight; y++) {
            for (int x = 0; x < boardWidth; x++) {
                userField[y][x] = SYMBOL_CELL;
            }
        }
    }

    private int countNeighborMines(int y, int x) {
        int mines = 0;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {

                if (dy == 0 && dx == 0) continue; // skip current cell

                int ny = y + dy;
                int nx = x + dx;

                if (ny >= 0 && ny < boardHeight &&
                        nx >= 0 && nx < boardWidth &&
                        playField[ny][nx] == SYMBOL_MINE) {

                    mines++;
                }
            }
        }

        return mines;
    }

    private void printUserField() {
        // top numbers
        System.out.print(" |");
        for (int x = 1; x <= boardWidth; x++) {
            System.out.print(x);
        }
        System.out.println("|");

        // top border
        System.out.print("-|");
        for (int x = 0; x < boardWidth; x++) {
            System.out.print("-");
        }
        System.out.println("|");

        // rows
        for (int y = 0; y < boardHeight; y++) {
            System.out.print((y + 1) + "|");
            for (int x = 0; x < boardWidth; x++) {
                System.out.print(userField[y][x]);
            }
            System.out.println("|");
        }

        // bottom border
        System.out.print("-|");
        for (int x = 0; x < boardWidth; x++) {
            System.out.print("-");
        }
        System.out.println("|");
    }

    private void markCell(int x, int y) {
        if (userField[y][x] == SYMBOL_FREE ||
                Character.isDigit(userField[y][x])) {
            return;
        }

        if(userField[y][x] == SYMBOL_MARK) {
            userField[y][x] = SYMBOL_CELL;

            if(playField[y][x] == SYMBOL_MINE)
                markedMines--;
            else
                markedNonMines--;
        }
        else {
            userField[y][x] = SYMBOL_MARK;

            if(playField[y][x] == SYMBOL_MINE)
                markedMines++;
            else
                markedNonMines++;
        }
    }
    private void freeNeighbourCells(int x, int y) {

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {

                if (dx == 0 && dy == 0)
                    continue;

                int ny = y + dy;
                int nx = x + dx;

                if (ny < 0 || ny >= boardHeight ||
                        nx < 0 || nx >= boardWidth) {
                    continue;
                }

                // already revealed
                if (userField[ny][nx] == SYMBOL_FREE ||
                        Character.isDigit(userField[ny][nx])) {
                    continue;
                }

                // remove wrong mark
                if (userField[ny][nx] == SYMBOL_MARK) {

                    if (playField[ny][nx] == SYMBOL_MINE)
                        markedMines--;
                    else
                        markedNonMines--;
                }

                if (playField[ny][nx] == SYMBOL_CELL) {
                    userField[ny][nx] = SYMBOL_FREE;
                    freeNeighbourCells(nx, ny);
                }
                else if (Character.isDigit(playField[ny][nx])) {
                    userField[ny][nx] = playField[ny][nx];
                }
            }
        }
    }

    private boolean freeCells(int x, int y) {
        // mine hit
        if(playField[y][x] == SYMBOL_MINE) {
            // reveal all mines
            for (int row = 0; row < boardHeight; row++) {
                for (int col = 0; col < boardWidth; col++) {
                    if (playField[row][col] == SYMBOL_MINE) {
                        userField[row][col] = SYMBOL_MINE;
                    }
                }
            }
            return false;
        }

        // clicked number
        if (Character.isDigit(playField[y][x])) {
            userField[y][x] = playField[y][x];
            return true;
        }

        // clicked empty cell
        userField[y][x] = SYMBOL_FREE;
        freeNeighbourCells(x, y);

        return true;
    }

    private boolean hasWon() {
        // win by correct marks
        if (markedMines == mineCount && markedNonMines == 0) {
            return true;
        }

        // win by revealing all safe cells
        int hiddenCells = 0;
        for (int y = 0; y < boardHeight; y++) {
            for (int x = 0; x < boardWidth; x++) {

                if (userField[y][x] == SYMBOL_CELL ||
                        userField[y][x] == SYMBOL_MARK) {

                    hiddenCells++;
                }
            }
        }

        return hiddenCells == mineCount;
    }

    public void play() {
        Scanner scanner = new Scanner(System.in);
        boolean won = false;
        while (!won){
            printUserField();
            System.out.print("Set/unset mine marks or claim a cell as free: > ");
            int x = scanner.nextInt() - 1;
            int y = scanner.nextInt() - 1;
            String action = scanner.next();
            if("mine".equalsIgnoreCase(action)){
                markCell(x, y);
            }
            if("free".equalsIgnoreCase(action)) {
                 if(!freeCells(x, y))
                     break;
            }
            won = hasWon();
        }
        printUserField();
        if (won)
            System.out.println("Congratulations! You found all the mines!");
        else
            System.out.println("You stepped on a mine and failed!");
    }
}
