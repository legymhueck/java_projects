package de.micleh.backtracking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class Board {
    private final int boardWidth;
    private final int boardHeight;
    private final State[][] board;
    private boolean bStop;

    public Board(int pWidth, int pHeight) {
        boardWidth = pWidth;
        boardHeight = pHeight;
        board = new State[boardWidth][boardHeight];
        for (int i = 0; i < boardWidth; i++) {
            for (int j = 0; j < boardHeight; j++) {
                board[i][j] = State.FREE;
            }
        }
        bStop = false;
    }

    public int getBoardWidth() {
        return boardWidth;
    }

    public int getBoardHeight() {
        return boardHeight;
    }

    public void stop() {
        bStop = true;
    }

    public boolean isStopped() {
        return bStop;
    }

    public void reset() {
        bStop = false;

        for (int i = 0; i < boardWidth; i++) {
            for (int j = 0; j < boardHeight; j++) {
                if ((board[i][j] == State.POSSIBLE) || (board[i][j] == State.IMPOSSIBLE)) {
                    board[i][j] = State.FREE;
                }
            }
        }
    }

    // Status 0: (weiß) noch nicht besucht
    // Status 1: (grün) besucht, möglicherweise richtig
    // Status 2: (rot) besucht und ausgeschlossen
    // Status 3: (schwarz): blockiert
    public void setState(int pX, int pY, State pStatus) {
        if (insideBoard(pX, pY)) {
            board[pX][pY] = pStatus;
        }
    }

    public boolean insideBoard(int pX, int pY) {
        return (pX >= 0 && pX < boardWidth) && (pY >= 0 && pY < boardHeight);
    }

    public boolean isTargetFound(int pX, int pY) {
        return (pX == boardWidth - 1) && (pY == boardHeight - 1);
    }

    public State getState(int pX, int pY) {
        if (insideBoard(pX, pY)) {
            return board[pX][pY];
        } else {
            return State.BLOCKED;
        }
    }

    public boolean stepPossible(int pX, int pY) {
        boolean stepPossible = insideBoard(pX, pY) && (getState(pX, pY) == State.FREE);

        if (DebugConfig.isFlowEnabled()) {
            if (stepPossible) {
                System.out.println("Step possible: (" + pX + ", " + pY + ")");
            } else {
                System.out.println("Step impossible: (" + pX + ", " + pY + ")");
            }
        }
        return stepPossible;
    }



    public void saveBoardToFile(String pStrFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(boardHeight).append("\n");
        sb.append(boardWidth).append("\n");
        for (int i = 0; i < boardWidth; i++) {
            for (int j = 0; j < boardHeight; j++) {
                // Null-Werte sicher per ternärem Operator behandeln (FREE = 0)
                int val = (board[i][j] != null) ? board[i][j].ordinal() : State.FREE.ordinal();
                // Zustände der Wegsuche nicht speichern
                if (val == State.POSSIBLE.ordinal() || val == State.IMPOSSIBLE.ordinal()) {
                    val = State.FREE.ordinal();
                }
                sb.append(val);
            }
            sb.append("\n");
        }
        Files.writeString(Path.of(pStrFile), sb.toString());
    }

    public void loadBoardFromFile(String pStrFile) throws IOException {
        String[] lines = Files.readString(Path.of(pStrFile)).replace("\r", "").split("\n");
        if (lines.length > 2) {
            int h = Integer.parseInt(lines[0].trim());
            int w = Integer.parseInt(lines[1].trim());
            if (h != boardHeight || w != boardWidth) {
                System.out.println("Error! Wrong dimensions. Expected: " + boardWidth + "x" + boardHeight);
                return;
            }

            // Das Board zuerst leeren, sodass wir keinen Restzustand von vorherigen Läufen haben
            for (int i = 0; i < boardWidth; i++) {
                for (int j = 0; j < boardHeight; j++) {
                    board[i][j] = State.FREE;
                }
            }

            for (int i = 0; i < w && (i + 2) < lines.length; i++) {
                String line = lines[i + 2].trim();
                for (int j = 0; j < h && j < line.length(); j++) {
                    int val = Character.getNumericValue(line.charAt(j));
                    if (val >= 0 && val < State.values().length) {
                        // Aktive Wegsuchzustände aus alten Dateien ignorieren
                        // (POSSIBLE = 1, IMPOSSIBLE = 2) und als FREE (0) behandeln
                        if (val == State.POSSIBLE.ordinal() || val == State.IMPOSSIBLE.ordinal()) {
                            board[i][j] = State.FREE;
                        } else {
                            board[i][j] = State.values()[val];
                        }
                    }
                }
            }
        }
    }
}
