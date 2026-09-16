package com.example.dipanshkhandelwal.chess;

import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.dipanshkhandelwal.chess.Pieces.Bishop;
import com.example.dipanshkhandelwal.chess.Pieces.King;
import com.example.dipanshkhandelwal.chess.Pieces.Knight;
import com.example.dipanshkhandelwal.chess.Pieces.Pawn;
import com.example.dipanshkhandelwal.chess.Pieces.Piece;
import com.example.dipanshkhandelwal.chess.Pieces.Queen;
import com.example.dipanshkhandelwal.chess.Pieces.Rook;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    public Boolean FirstPlayerTurn;
    public ArrayList<Coordinates> listOfCoordinates = new ArrayList<>();
    public Position[][] Board = new Position[8][8];
    public Position[][] Board2 = new Position[8][8];
    public Boolean AnythingSelected = false;
    public Coordinates lastPos = null;
    public Coordinates clickedPosition = new Coordinates(0, 0);
    public TextView game_over;
    public ImageView[][] DisplayBoard = new ImageView[8][8];
    public TextView[][] DisplayBoardBackground = new TextView[8][8];
    public ArrayList<Position[][]> LastMoves = new ArrayList<>();
    public LinearLayout pawn_choices;
    public int numberOfMoves;

    // AI mode
    private boolean isAiMode = false;
    private boolean aiThinking = false;
    private ChessAI chessAI;
    private TextView aiModeLabel;

    // Online mode
    private boolean isOnlineMode = false;
    private boolean isWhitePlayer = true;   // true = White (host), false = Black (joiner)
    private String roomCode = "";
    private String myPlayerId = "";
    private FirebaseManager firebaseManager;
    private long appliedMoveId = 0;         // duplicate move apply rokne ke liye
    private int pendingMoveFromX = -1, pendingMoveFromY = -1, pendingMoveToX = -1, pendingMoveToY = -1;
    private boolean isPendingPromotion = false;

    // 🔊 Sound
    private SoundPool soundPool;
    private int sndMove, sndCapture, sndSelect, sndIllegal, sndCheck, sndGameOver, sndBell;
    private boolean soundsLoaded = false;

    Piece bKing;
    Piece wKing;
    Piece bQueen;
    Piece wQueen;
    Piece bKnight1;
    Piece bKnight2;
    Piece wKnight1;
    Piece wKnight2;
    Piece bRook1;
    Piece bRook2;
    Piece wRook1;
    Piece wRook2;
    Piece bBishop1;
    Piece bBishop2;
    Piece wBishop1;
    Piece wBishop2;
    Piece bPawn1, bPawn2, bPawn3, bPawn4, bPawn5, bPawn6, bPawn7, bPawn8;
    Piece wPawn1, wPawn2, wPawn3, wPawn4, wPawn5, wPawn6, wPawn7, wPawn8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(android.graphics.Color.BLACK);
            getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        }
        setContentView(R.layout.activity_main);

        // 🔊 SoundPool initialize karo
        AudioAttributes attrs = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();
        soundPool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build();
        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> soundsLoaded = true);
        sndMove     = soundPool.load(this, R.raw.move,    1);
        sndCapture  = soundPool.load(this, R.raw.capture, 1);
        sndSelect   = soundPool.load(this, R.raw.select,  1);
        sndIllegal  = soundPool.load(this, R.raw.illegal, 1);
        sndCheck    = soundPool.load(this, R.raw.correct, 1);
        sndGameOver = soundPool.load(this, R.raw.lost,    1);
        sndBell     = soundPool.load(this, R.raw.bell,    1);

        // Read game mode from intent
        isAiMode     = getIntent().getBooleanExtra("isAiMode", false);
        isOnlineMode = getIntent().getBooleanExtra("isOnlineMode", false);
        chessAI = new ChessAI();

        aiModeLabel = (TextView) findViewById(R.id.ai_mode_label);

        TextView tvModeLevel = (TextView) findViewById(R.id.tv_mode_level);
        TextView tvModeSubtitle = (TextView) findViewById(R.id.tv_mode_subtitle);
        if (isAiMode) {
            if (aiModeLabel != null) aiModeLabel.setVisibility(View.VISIBLE);
            if (tvModeLevel != null) tvModeLevel.setText("VS AI");
            if (tvModeSubtitle != null) tvModeSubtitle.setText("EASY");
        } else if (isOnlineMode) {
            isWhitePlayer = getIntent().getBooleanExtra("isWhitePlayer", true);
            roomCode      = getIntent().getStringExtra("roomCode");
            myPlayerId    = getIntent().getStringExtra("playerId");
            firebaseManager = new FirebaseManager(roomCode);

            // Online label dikhao
            if (aiModeLabel != null) {
                aiModeLabel.setVisibility(View.VISIBLE);
                if (isWhitePlayer) {
                    aiModeLabel.setText("🟢 Your Turn (White)");
                } else {
                    aiModeLabel.setText("⏳ Waiting for White's move...");
                }
            }
            if (tvModeLevel != null) tvModeLevel.setText("ONLINE");
            if (tvModeSubtitle != null) tvModeSubtitle.setText("ROOM " + roomCode);

            // Opponent moves sun-te raho
            startListeningForOpponentMoves();
        } else {
            if (aiModeLabel != null) aiModeLabel.setVisibility(View.GONE);
            if (tvModeLevel != null) tvModeLevel.setText("2 PLAYER");
            if (tvModeSubtitle != null) tvModeSubtitle.setText("LOCAL");
        }

        View piecesBtn = findViewById(R.id.pieces_button);
        if (piecesBtn != null) {
            piecesBtn.setOnClickListener(v ->
                android.widget.Toast.makeText(this, "Pieces: Classic Wood 3D Theme", android.widget.Toast.LENGTH_SHORT).show()
            );
        }

        View profileImg = findViewById(R.id.profile_img);
        if (profileImg != null) {
            profileImg.setOnClickListener(v ->
                android.widget.Toast.makeText(this, "Player Profile: Guest", android.widget.Toast.LENGTH_SHORT).show()
            );
        }

        View settingsImg = findViewById(R.id.settings_img);
        if (settingsImg != null) {
            settingsImg.setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("⚙️ Game Settings")
                    .setMessage("Chess Master v2.0\n\n• Sound Effects: ON\n• Theme: Classic 3D Wood\n• Board Mode: " + (isAiMode ? "VS AI" : (isOnlineMode ? "Online" : "2 Player Local")))
                    .setPositiveButton("OK", null)
                    .show()
            );
        }

        initializeBoard();

        game_over = (TextView) findViewById(R.id.game_over);
        pawn_choices = (LinearLayout) findViewById(R.id.pawn_chioces);

        game_over.setVisibility(View.INVISIBLE);
        pawn_choices.setVisibility(View.INVISIBLE);
    }

    /** Back button */
    public void goBack(View v) {
        if (isOnlineMode && firebaseManager != null) firebaseManager.cleanup();
        finish();
    }

    /** Restart — board reset karo */
    public void restart(View v) {
        if (isOnlineMode) {
            android.widget.Toast.makeText(this, "Restart is not available in Online Mode", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if (aiThinking) return;
        game_over.setVisibility(View.INVISIBLE);
        pawn_choices.setVisibility(View.INVISIBLE);
        AnythingSelected = false;
        LastMoves.clear();
        numberOfMoves = 0;
        FirstPlayerTurn = true;
        // Reset board squares to transparent
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                DisplayBoardBackground[i][j].setBackgroundResource(0);
            }
        }
        initializeBoard();
    }

    /** Hint — AI ka suggested move highlight karo (1.5 sec) */
    public void hint(View v) {
        if (aiThinking) return;
        if (isAiMode && !FirstPlayerTurn) return; // AI ka turn hai, hint nahi
        aiThinking = true;
        new Thread(() -> {
            ChessAI ai = new ChessAI();
            int[] move = ai.getBestMove(Board);
            new Handler(getMainLooper()).post(() -> {
                aiThinking = false;
                if (move == null) return;
                // From square — selected highlight
                bgCell(move[0], move[1]).setBackgroundResource(R.drawable.selected_sq);
                // To square — move highlight
                bgCell(move[2], move[3]).setBackgroundResource(R.drawable.highlight_sq);
                // 1.5 second baad reset
                new Handler(getMainLooper()).postDelayed(() -> {
                    bgCell(move[0], move[1]).setBackgroundResource(0);
                    bgCell(move[2], move[3]).setBackgroundResource(0);
                    isKingInDanger();
                }, 1500);
            });
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isOnlineMode && firebaseManager != null) {
            firebaseManager.cleanup();
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    /** Sound play karo — ek line mein easily call ho sake */
    private void playSound(int soundId) {
        if (soundPool != null) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f);
        }
    }

    /** Firebase se opponent ka move sun-te raho */
    private void startListeningForOpponentMoves() {
        String myColor = isWhitePlayer ? "white" : "black";
        firebaseManager.listenForMoves(myColor, (fromX, fromY, toX, toY, promotion) -> {
            runOnUiThread(() -> applyOnlineOpponentMove(fromX, fromY, toX, toY, promotion));
        });
    }

    /** Opponent ka move board par apply karo */
    private void applyOnlineOpponentMove(int fromX, int fromY, int toX, int toY, String promotion) {
        if (game_over.getVisibility() == View.VISIBLE) return;

        saveBoard();

        // Check game over — king capture
        Piece target = Board[toX][toY].getPiece();
        if (target instanceof King) {
            game_over.setVisibility(View.VISIBLE);
        }

        Board[toX][toY].setPiece(Board[fromX][fromY].getPiece());
        Board[fromX][fromY].setPiece(null);

        // Pawn promotion handle karo
        Piece moved = Board[toX][toY].getPiece();
        if (moved instanceof Pawn) {
            boolean isWhitePiece = moved.isWhite();
            if ((isWhitePiece && toY == 0) || (!isWhitePiece && toY == 7)) {
                if ("rook".equals(promotion)) {
                    Board[toX][toY].setPiece(new Rook(isWhitePiece));
                } else if ("bishop".equals(promotion)) {
                    Board[toX][toY].setPiece(new Bishop(isWhitePiece));
                } else if ("knight".equals(promotion)) {
                    Board[toX][toY].setPiece(new Knight(isWhitePiece));
                } else {
                    Board[toX][toY].setPiece(new Queen(isWhitePiece)); // default queen
                }
            }
        }

        // Highlight opponent's move so player sees what moved
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                DisplayBoardBackground[i][j].setBackgroundResource(0);
            }
        }
        bgCell(fromX, fromY).setBackgroundResource(R.drawable.selected_sq);
        bgCell(toX, toY).setBackgroundResource(R.drawable.highlight_sq);

        // Ab mera turn hai
        FirstPlayerTurn = isWhitePlayer;
        setBoard();
        isKingInDanger();
        playSound(sndBell); // 🔊 opponent moved — bell notification

        // UI label update
        if (aiModeLabel != null) {
            aiModeLabel.setText(isWhitePlayer ? "🟢 Your Turn (White)" : "🟢 Your Turn (Black)");
        }
    }

    private void initializeBoard() {
        bKing = new King(false);
        wKing = new King(true);
        bQueen = new Queen(false);
        wQueen = new Queen(true);
        bRook1 = new Rook(false);
        bRook2 = new Rook(false);
        wRook1 = new Rook(true);
        wRook2 = new Rook(true);
        bKnight1 = new Knight(false);
        bKnight2 = new Knight(false);
        wKnight1 = new Knight(true);
        wKnight2 = new Knight(true);
        bBishop1 = new Bishop(false);
        bBishop2 = new Bishop(false);
        wBishop1 = new Bishop(true);
        wBishop2 = new Bishop(true);
        bPawn1 = new Pawn(false); bPawn2 = new Pawn(false); bPawn3 = new Pawn(false); bPawn4 = new Pawn(false);
        bPawn5 = new Pawn(false); bPawn6 = new Pawn(false); bPawn7 = new Pawn(false); bPawn8 = new Pawn(false);
        wPawn1 = new Pawn(true); wPawn2 = new Pawn(true); wPawn3 = new Pawn(true); wPawn4 = new Pawn(true);
        wPawn5 = new Pawn(true); wPawn6 = new Pawn(true); wPawn7 = new Pawn(true); wPawn8 = new Pawn(true);

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Board[i][j] = new Position(null);
                Board2[i][j] = new Position(null);
            }
        }

        Board[0][7].setPiece(wRook1);   Board[1][7].setPiece(wKnight1); Board[2][7].setPiece(wBishop1);
        Board[3][7].setPiece(wQueen);   Board[4][7].setPiece(wKing);    Board[5][7].setPiece(wBishop2);
        Board[6][7].setPiece(wKnight2); Board[7][7].setPiece(wRook2);

        Board[0][6].setPiece(wPawn1); Board[1][6].setPiece(wPawn2); Board[2][6].setPiece(wPawn3); Board[3][6].setPiece(wPawn4);
        Board[4][6].setPiece(wPawn5); Board[5][6].setPiece(wPawn6); Board[6][6].setPiece(wPawn7); Board[7][6].setPiece(wPawn8);

        Board[0][0].setPiece(bRook1);   Board[1][0].setPiece(bKnight1); Board[2][0].setPiece(bBishop1);
        Board[3][0].setPiece(bQueen);   Board[4][0].setPiece(bKing);    Board[5][0].setPiece(bBishop2);
        Board[6][0].setPiece(bKnight2); Board[7][0].setPiece(bRook2);

        Board[0][1].setPiece(bPawn1); Board[1][1].setPiece(bPawn2); Board[2][1].setPiece(bPawn3); Board[3][1].setPiece(bPawn4);
        Board[4][1].setPiece(bPawn5); Board[5][1].setPiece(bPawn6); Board[6][1].setPiece(bPawn7); Board[7][1].setPiece(bPawn8);

        // Map views
        DisplayBoard[0][0] = (ImageView) findViewById(R.id.R00); DisplayBoardBackground[0][0] = (TextView) findViewById(R.id.R000);
        DisplayBoard[1][0] = (ImageView) findViewById(R.id.R10); DisplayBoardBackground[1][0] = (TextView) findViewById(R.id.R010);
        DisplayBoard[2][0] = (ImageView) findViewById(R.id.R20); DisplayBoardBackground[2][0] = (TextView) findViewById(R.id.R020);
        DisplayBoard[3][0] = (ImageView) findViewById(R.id.R30); DisplayBoardBackground[3][0] = (TextView) findViewById(R.id.R030);
        DisplayBoard[4][0] = (ImageView) findViewById(R.id.R40); DisplayBoardBackground[4][0] = (TextView) findViewById(R.id.R040);
        DisplayBoard[5][0] = (ImageView) findViewById(R.id.R50); DisplayBoardBackground[5][0] = (TextView) findViewById(R.id.R050);
        DisplayBoard[6][0] = (ImageView) findViewById(R.id.R60); DisplayBoardBackground[6][0] = (TextView) findViewById(R.id.R060);
        DisplayBoard[7][0] = (ImageView) findViewById(R.id.R70); DisplayBoardBackground[7][0] = (TextView) findViewById(R.id.R070);

        DisplayBoard[0][1] = (ImageView) findViewById(R.id.R01); DisplayBoardBackground[0][1] = (TextView) findViewById(R.id.R001);
        DisplayBoard[1][1] = (ImageView) findViewById(R.id.R11); DisplayBoardBackground[1][1] = (TextView) findViewById(R.id.R011);
        DisplayBoard[2][1] = (ImageView) findViewById(R.id.R21); DisplayBoardBackground[2][1] = (TextView) findViewById(R.id.R021);
        DisplayBoard[3][1] = (ImageView) findViewById(R.id.R31); DisplayBoardBackground[3][1] = (TextView) findViewById(R.id.R031);
        DisplayBoard[4][1] = (ImageView) findViewById(R.id.R41); DisplayBoardBackground[4][1] = (TextView) findViewById(R.id.R041);
        DisplayBoard[5][1] = (ImageView) findViewById(R.id.R51); DisplayBoardBackground[5][1] = (TextView) findViewById(R.id.R051);
        DisplayBoard[6][1] = (ImageView) findViewById(R.id.R61); DisplayBoardBackground[6][1] = (TextView) findViewById(R.id.R061);
        DisplayBoard[7][1] = (ImageView) findViewById(R.id.R71); DisplayBoardBackground[7][1] = (TextView) findViewById(R.id.R071);

        DisplayBoard[0][2] = (ImageView) findViewById(R.id.R02); DisplayBoardBackground[0][2] = (TextView) findViewById(R.id.R002);
        DisplayBoard[1][2] = (ImageView) findViewById(R.id.R12); DisplayBoardBackground[1][2] = (TextView) findViewById(R.id.R012);
        DisplayBoard[2][2] = (ImageView) findViewById(R.id.R22); DisplayBoardBackground[2][2] = (TextView) findViewById(R.id.R022);
        DisplayBoard[3][2] = (ImageView) findViewById(R.id.R32); DisplayBoardBackground[3][2] = (TextView) findViewById(R.id.R032);
        DisplayBoard[4][2] = (ImageView) findViewById(R.id.R42); DisplayBoardBackground[4][2] = (TextView) findViewById(R.id.R042);
        DisplayBoard[5][2] = (ImageView) findViewById(R.id.R52); DisplayBoardBackground[5][2] = (TextView) findViewById(R.id.R052);
        DisplayBoard[6][2] = (ImageView) findViewById(R.id.R62); DisplayBoardBackground[6][2] = (TextView) findViewById(R.id.R062);
        DisplayBoard[7][2] = (ImageView) findViewById(R.id.R72); DisplayBoardBackground[7][2] = (TextView) findViewById(R.id.R072);

        DisplayBoard[0][3] = (ImageView) findViewById(R.id.R03); DisplayBoardBackground[0][3] = (TextView) findViewById(R.id.R003);
        DisplayBoard[1][3] = (ImageView) findViewById(R.id.R13); DisplayBoardBackground[1][3] = (TextView) findViewById(R.id.R013);
        DisplayBoard[2][3] = (ImageView) findViewById(R.id.R23); DisplayBoardBackground[2][3] = (TextView) findViewById(R.id.R023);
        DisplayBoard[3][3] = (ImageView) findViewById(R.id.R33); DisplayBoardBackground[3][3] = (TextView) findViewById(R.id.R033);
        DisplayBoard[4][3] = (ImageView) findViewById(R.id.R43); DisplayBoardBackground[4][3] = (TextView) findViewById(R.id.R043);
        DisplayBoard[5][3] = (ImageView) findViewById(R.id.R53); DisplayBoardBackground[5][3] = (TextView) findViewById(R.id.R053);
        DisplayBoard[6][3] = (ImageView) findViewById(R.id.R63); DisplayBoardBackground[6][3] = (TextView) findViewById(R.id.R063);
        DisplayBoard[7][3] = (ImageView) findViewById(R.id.R73); DisplayBoardBackground[7][3] = (TextView) findViewById(R.id.R073);

        DisplayBoard[0][4] = (ImageView) findViewById(R.id.R04); DisplayBoardBackground[0][4] = (TextView) findViewById(R.id.R004);
        DisplayBoard[1][4] = (ImageView) findViewById(R.id.R14); DisplayBoardBackground[1][4] = (TextView) findViewById(R.id.R014);
        DisplayBoard[2][4] = (ImageView) findViewById(R.id.R24); DisplayBoardBackground[2][4] = (TextView) findViewById(R.id.R024);
        DisplayBoard[3][4] = (ImageView) findViewById(R.id.R34); DisplayBoardBackground[3][4] = (TextView) findViewById(R.id.R034);
        DisplayBoard[4][4] = (ImageView) findViewById(R.id.R44); DisplayBoardBackground[4][4] = (TextView) findViewById(R.id.R044);
        DisplayBoard[5][4] = (ImageView) findViewById(R.id.R54); DisplayBoardBackground[5][4] = (TextView) findViewById(R.id.R054);
        DisplayBoard[6][4] = (ImageView) findViewById(R.id.R64); DisplayBoardBackground[6][4] = (TextView) findViewById(R.id.R064);
        DisplayBoard[7][4] = (ImageView) findViewById(R.id.R74); DisplayBoardBackground[7][4] = (TextView) findViewById(R.id.R074);

        DisplayBoard[0][5] = (ImageView) findViewById(R.id.R05); DisplayBoardBackground[0][5] = (TextView) findViewById(R.id.R005);
        DisplayBoard[1][5] = (ImageView) findViewById(R.id.R15); DisplayBoardBackground[1][5] = (TextView) findViewById(R.id.R015);
        DisplayBoard[2][5] = (ImageView) findViewById(R.id.R25); DisplayBoardBackground[2][5] = (TextView) findViewById(R.id.R025);
        DisplayBoard[3][5] = (ImageView) findViewById(R.id.R35); DisplayBoardBackground[3][5] = (TextView) findViewById(R.id.R035);
        DisplayBoard[4][5] = (ImageView) findViewById(R.id.R45); DisplayBoardBackground[4][5] = (TextView) findViewById(R.id.R045);
        DisplayBoard[5][5] = (ImageView) findViewById(R.id.R55); DisplayBoardBackground[5][5] = (TextView) findViewById(R.id.R055);
        DisplayBoard[6][5] = (ImageView) findViewById(R.id.R65); DisplayBoardBackground[6][5] = (TextView) findViewById(R.id.R065);
        DisplayBoard[7][5] = (ImageView) findViewById(R.id.R75); DisplayBoardBackground[7][5] = (TextView) findViewById(R.id.R075);

        DisplayBoard[0][6] = (ImageView) findViewById(R.id.R06); DisplayBoardBackground[0][6] = (TextView) findViewById(R.id.R006);
        DisplayBoard[1][6] = (ImageView) findViewById(R.id.R16); DisplayBoardBackground[1][6] = (TextView) findViewById(R.id.R016);
        DisplayBoard[2][6] = (ImageView) findViewById(R.id.R26); DisplayBoardBackground[2][6] = (TextView) findViewById(R.id.R026);
        DisplayBoard[3][6] = (ImageView) findViewById(R.id.R36); DisplayBoardBackground[3][6] = (TextView) findViewById(R.id.R036);
        DisplayBoard[4][6] = (ImageView) findViewById(R.id.R46); DisplayBoardBackground[4][6] = (TextView) findViewById(R.id.R046);
        DisplayBoard[5][6] = (ImageView) findViewById(R.id.R56); DisplayBoardBackground[5][6] = (TextView) findViewById(R.id.R056);
        DisplayBoard[6][6] = (ImageView) findViewById(R.id.R66); DisplayBoardBackground[6][6] = (TextView) findViewById(R.id.R066);
        DisplayBoard[7][6] = (ImageView) findViewById(R.id.R76); DisplayBoardBackground[7][6] = (TextView) findViewById(R.id.R076);

        DisplayBoard[0][7] = (ImageView) findViewById(R.id.R07); DisplayBoardBackground[0][7] = (TextView) findViewById(R.id.R007);
        DisplayBoard[1][7] = (ImageView) findViewById(R.id.R17); DisplayBoardBackground[1][7] = (TextView) findViewById(R.id.R017);
        DisplayBoard[2][7] = (ImageView) findViewById(R.id.R27); DisplayBoardBackground[2][7] = (TextView) findViewById(R.id.R027);
        DisplayBoard[3][7] = (ImageView) findViewById(R.id.R37); DisplayBoardBackground[3][7] = (TextView) findViewById(R.id.R037);
        DisplayBoard[4][7] = (ImageView) findViewById(R.id.R47); DisplayBoardBackground[4][7] = (TextView) findViewById(R.id.R047);
        DisplayBoard[5][7] = (ImageView) findViewById(R.id.R57); DisplayBoardBackground[5][7] = (TextView) findViewById(R.id.R057);
        DisplayBoard[6][7] = (ImageView) findViewById(R.id.R67); DisplayBoardBackground[6][7] = (TextView) findViewById(R.id.R067);
        DisplayBoard[7][7] = (ImageView) findViewById(R.id.R77); DisplayBoardBackground[7][7] = (TextView) findViewById(R.id.R077);

        for (int g = 0; g < 8; g++) {
            for (int h = 0; h < 8; h++) {
                Board2[g][h].setPiece(Board[g][h].getPiece());
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                DisplayBoardBackground[i][j].setBackgroundResource(0);
            }
        }

        numberOfMoves = 0;
        AnythingSelected = false;
        FirstPlayerTurn = true;
        setBoard();
    }

    private void setBoard() {
        // Black online player ke liye board flip: piece Board[i][j] ko DisplayBoard[7-i][7-j] par dikhao
        boolean flipBoard = isOnlineMode && !isWhitePlayer;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int di = flipBoard ? (7 - i) : i;
                int dj = flipBoard ? (7 - j) : j;
                Piece p = Board[i][j].getPiece();
                if (p != null) {
                    if (p instanceof King)        DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wking   : R.drawable.bking);
                    else if (p instanceof Queen)  DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wqueen  : R.drawable.bqueen);
                    else if (p instanceof Rook)   DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wrook   : R.drawable.brook);
                    else if (p instanceof Bishop) DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wbishop : R.drawable.bbishop);
                    else if (p instanceof Knight) DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wknight : R.drawable.bknight);
                    else if (p instanceof Pawn)   DisplayBoard[di][dj].setImageResource(p.isWhite() ? R.drawable.wpawn   : R.drawable.bpawn);
                } else {
                    DisplayBoard[di][dj].setImageResource(0);
                }
            }
        }
        isKingInDanger();
    }

    @Override
    public void onClick(View v) {
        // Block input while AI is thinking
        if (aiThinking) return;
        // Block input on AI's turn
        if (isAiMode && !FirstPlayerTurn) return;
        // Block input on opponent's turn in online mode
        if (isOnlineMode) {
            boolean myTurn = isWhitePlayer == FirstPlayerTurn;
            if (!myTurn) return;
        }

        int id = v.getId();
        if (id == R.id.R00) { clickedPosition = new Coordinates(0, 0); }
        else if (id == R.id.R10) { clickedPosition.setX(1); clickedPosition.setY(0); }
        else if (id == R.id.R20) { clickedPosition.setX(2); clickedPosition.setY(0); }
        else if (id == R.id.R30) { clickedPosition.setX(3); clickedPosition.setY(0); }
        else if (id == R.id.R40) { clickedPosition.setX(4); clickedPosition.setY(0); }
        else if (id == R.id.R50) { clickedPosition.setX(5); clickedPosition.setY(0); }
        else if (id == R.id.R60) { clickedPosition.setX(6); clickedPosition.setY(0); }
        else if (id == R.id.R70) { clickedPosition.setX(7); clickedPosition.setY(0); }
        else if (id == R.id.R01) { clickedPosition.setX(0); clickedPosition.setY(1); }
        else if (id == R.id.R11) { clickedPosition.setX(1); clickedPosition.setY(1); }
        else if (id == R.id.R21) { clickedPosition.setX(2); clickedPosition.setY(1); }
        else if (id == R.id.R31) { clickedPosition.setX(3); clickedPosition.setY(1); }
        else if (id == R.id.R41) { clickedPosition.setX(4); clickedPosition.setY(1); }
        else if (id == R.id.R51) { clickedPosition.setX(5); clickedPosition.setY(1); }
        else if (id == R.id.R61) { clickedPosition.setX(6); clickedPosition.setY(1); }
        else if (id == R.id.R71) { clickedPosition.setX(7); clickedPosition.setY(1); }
        else if (id == R.id.R02) { clickedPosition.setX(0); clickedPosition.setY(2); }
        else if (id == R.id.R12) { clickedPosition.setX(1); clickedPosition.setY(2); }
        else if (id == R.id.R22) { clickedPosition.setX(2); clickedPosition.setY(2); }
        else if (id == R.id.R32) { clickedPosition.setX(3); clickedPosition.setY(2); }
        else if (id == R.id.R42) { clickedPosition.setX(4); clickedPosition.setY(2); }
        else if (id == R.id.R52) { clickedPosition.setX(5); clickedPosition.setY(2); }
        else if (id == R.id.R62) { clickedPosition.setX(6); clickedPosition.setY(2); }
        else if (id == R.id.R72) { clickedPosition.setX(7); clickedPosition.setY(2); }
        else if (id == R.id.R03) { clickedPosition.setX(0); clickedPosition.setY(3); }
        else if (id == R.id.R13) { clickedPosition.setX(1); clickedPosition.setY(3); }
        else if (id == R.id.R23) { clickedPosition.setX(2); clickedPosition.setY(3); }
        else if (id == R.id.R33) { clickedPosition.setX(3); clickedPosition.setY(3); }
        else if (id == R.id.R43) { clickedPosition.setX(4); clickedPosition.setY(3); }
        else if (id == R.id.R53) { clickedPosition.setX(5); clickedPosition.setY(3); }
        else if (id == R.id.R63) { clickedPosition.setX(6); clickedPosition.setY(3); }
        else if (id == R.id.R73) { clickedPosition.setX(7); clickedPosition.setY(3); }
        else if (id == R.id.R04) { clickedPosition.setX(0); clickedPosition.setY(4); }
        else if (id == R.id.R14) { clickedPosition.setX(1); clickedPosition.setY(4); }
        else if (id == R.id.R24) { clickedPosition.setX(2); clickedPosition.setY(4); }
        else if (id == R.id.R34) { clickedPosition.setX(3); clickedPosition.setY(4); }
        else if (id == R.id.R44) { clickedPosition.setX(4); clickedPosition.setY(4); }
        else if (id == R.id.R54) { clickedPosition.setX(5); clickedPosition.setY(4); }
        else if (id == R.id.R64) { clickedPosition.setX(6); clickedPosition.setY(4); }
        else if (id == R.id.R74) { clickedPosition.setX(7); clickedPosition.setY(4); }
        else if (id == R.id.R05) { clickedPosition.setX(0); clickedPosition.setY(5); }
        else if (id == R.id.R15) { clickedPosition.setX(1); clickedPosition.setY(5); }
        else if (id == R.id.R25) { clickedPosition.setX(2); clickedPosition.setY(5); }
        else if (id == R.id.R35) { clickedPosition.setX(3); clickedPosition.setY(5); }
        else if (id == R.id.R45) { clickedPosition.setX(4); clickedPosition.setY(5); }
        else if (id == R.id.R55) { clickedPosition.setX(5); clickedPosition.setY(5); }
        else if (id == R.id.R65) { clickedPosition.setX(6); clickedPosition.setY(5); }
        else if (id == R.id.R75) { clickedPosition.setX(7); clickedPosition.setY(5); }
        else if (id == R.id.R06) { clickedPosition.setX(0); clickedPosition.setY(6); }
        else if (id == R.id.R16) { clickedPosition.setX(1); clickedPosition.setY(6); }
        else if (id == R.id.R26) { clickedPosition.setX(2); clickedPosition.setY(6); }
        else if (id == R.id.R36) { clickedPosition.setX(3); clickedPosition.setY(6); }
        else if (id == R.id.R46) { clickedPosition.setX(4); clickedPosition.setY(6); }
        else if (id == R.id.R56) { clickedPosition.setX(5); clickedPosition.setY(6); }
        else if (id == R.id.R66) { clickedPosition.setX(6); clickedPosition.setY(6); }
        else if (id == R.id.R76) { clickedPosition.setX(7); clickedPosition.setY(6); }
        else if (id == R.id.R07) { clickedPosition.setX(0); clickedPosition.setY(7); }
        else if (id == R.id.R17) { clickedPosition.setX(1); clickedPosition.setY(7); }
        else if (id == R.id.R27) { clickedPosition.setX(2); clickedPosition.setY(7); }
        else if (id == R.id.R37) { clickedPosition.setX(3); clickedPosition.setY(7); }
        else if (id == R.id.R47) { clickedPosition.setX(4); clickedPosition.setY(7); }
        else if (id == R.id.R57) { clickedPosition.setX(5); clickedPosition.setY(7); }
        else if (id == R.id.R67) { clickedPosition.setX(6); clickedPosition.setY(7); }
        else if (id == R.id.R77) { clickedPosition.setX(7); clickedPosition.setY(7); }

        // Black online player ke liye: board 180° flipped hai toh clicks bhi flip karo
        if (isOnlineMode && !isWhitePlayer) {
            clickedPosition.setX(7 - clickedPosition.getX());
            clickedPosition.setY(7 - clickedPosition.getY());
        }

        // Online mode: verify it's player's turn
        if (isOnlineMode) {
            boolean isMyTurn = (isWhitePlayer == FirstPlayerTurn);
            if (!isMyTurn) {
                android.widget.Toast.makeText(this, "Wait! Opponent ka turn hai.", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
        }


        boolean moveMade = false;
        int moveFromX = -1, moveFromY = -1, moveToX = -1, moveToY = -1;

        if (!AnythingSelected) {
            Piece currentPiece = Board[clickedPosition.getX()][clickedPosition.getY()].getPiece();
            if (currentPiece == null) {
                isKingInDanger();
                return;
            } else {
                // Online mode: can only pick own pieces
                if (isOnlineMode && currentPiece.isWhite() != isWhitePlayer) {
                    android.widget.Toast.makeText(this, "Aap sirf apni pieces chala sakte hain!", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                if (currentPiece.isWhite() != FirstPlayerTurn) {
                    isKingInDanger();
                    return;
                } else {
                    listOfCoordinates.clear();
                    listOfCoordinates = currentPiece.AllowedMoves(clickedPosition, Board);
                    bgCell(clickedPosition.getX(), clickedPosition.getY()).setBackgroundResource(R.drawable.selected_sq);
                    setColorAtAllowedPosition(listOfCoordinates);
                    AnythingSelected = true;
                    playSound(sndSelect); // 🔊 piece select sound
                }
            }
        } else {
            if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece() == null) {
                if (moveIsAllowed(listOfCoordinates, clickedPosition)) {
                    saveBoard();
                    moveFromX = lastPos.getX();
                    moveFromY = lastPos.getY();
                    moveToX = clickedPosition.getX();
                    moveToY = clickedPosition.getY();
                    if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece() instanceof King) {
                        if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece().isWhite() != FirstPlayerTurn) {
                            game_over.setVisibility(View.VISIBLE);
                            playSound(sndGameOver); // 🔊 game over
                        }
                    }
                    Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(Board[lastPos.getX()][lastPos.getY()].getPiece());
                    Board[lastPos.getX()][lastPos.getY()].setPiece(null);
                    isKingInDanger();
                    resetColorAtAllowedPosition(listOfCoordinates);
                    DisplayBoard[lastPos.getX()][lastPos.getY()].setImageResource(0);
                    resetColorAtLastPosition(lastPos);
                    AnythingSelected = false;
                    FirstPlayerTurn = !FirstPlayerTurn;
                    moveMade = true;
                    playSound(sndMove); // 🔊 move sound
                    checkForPawn();
                } else {
                    resetColorAtLastPosition(lastPos);
                    resetColorAtAllowedPosition(listOfCoordinates);
                    AnythingSelected = false;
                    playSound(sndIllegal); // 🔊 invalid move
                }
            } else {
                if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece().isWhite() != FirstPlayerTurn) {
                    if (moveIsAllowed(listOfCoordinates, clickedPosition)) {
                        saveBoard();
                        moveFromX = lastPos.getX();
                        moveFromY = lastPos.getY();
                        moveToX = clickedPosition.getX();
                        moveToY = clickedPosition.getY();
                        if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece() instanceof King) {
                            if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece().isWhite() != FirstPlayerTurn) {
                                game_over.setVisibility(View.VISIBLE);
                                playSound(sndGameOver); // 🔊 game over
                            }
                        }
                        Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(Board[lastPos.getX()][lastPos.getY()].getPiece());
                        Board[lastPos.getX()][lastPos.getY()].setPiece(null);
                        resetColorAtAllowedPosition(listOfCoordinates);
                        DisplayBoard[lastPos.getX()][lastPos.getY()].setImageResource(0);
                        resetColorAtLastPosition(lastPos);
                        AnythingSelected = false;
                        FirstPlayerTurn = !FirstPlayerTurn;
                        moveMade = true;
                        playSound(sndCapture); // 🔊 capture sound
                        checkForPawn();
                    } else {
                        resetColorAtLastPosition(lastPos);
                        resetColorAtAllowedPosition(listOfCoordinates);
                        AnythingSelected = false;
                        playSound(sndIllegal); // 🔊 invalid
                    }
                } else {
                    // Re-selecting another piece of own color
                    Piece reselected = Board[clickedPosition.getX()][clickedPosition.getY()].getPiece();
                    if (isOnlineMode && reselected != null && reselected.isWhite() != isWhitePlayer) {
                        return;
                    }
                    resetColorAtLastPosition(lastPos);
                    resetColorAtAllowedPosition(listOfCoordinates);
                    listOfCoordinates.clear();
                    listOfCoordinates = Board[clickedPosition.getX()][clickedPosition.getY()].getPiece().AllowedMoves(clickedPosition, Board);
                    bgCell(clickedPosition.getX(), clickedPosition.getY()).setBackgroundResource(R.drawable.selected_sq);
                    setColorAtAllowedPosition(listOfCoordinates);
                    AnythingSelected = true;
                    playSound(sndSelect); // 🔊 re-select sound
                }
            }
        }

        isKingInDanger();
        lastPos = new Coordinates(clickedPosition.getX(), clickedPosition.getY());
        setBoard();

        // After human move, trigger AI if in AI mode and game not over
        if (isAiMode && moveMade && !FirstPlayerTurn && game_over.getVisibility() != View.VISIBLE) {
            scheduleAiMove();
        }

        // Online mode: apna move Firebase par bhejo
        if (isOnlineMode && moveMade && firebaseManager != null && moveFromX != -1) {
            Piece movedPiece = Board[moveToX][moveToY].getPiece();
            boolean isPromotion = (movedPiece instanceof Pawn) &&
                ((movedPiece.isWhite() && moveToY == 0) || (!movedPiece.isWhite() && moveToY == 7));

            if (isPromotion) {
                isPendingPromotion = true;
                pendingMoveFromX = moveFromX;
                pendingMoveFromY = moveFromY;
                pendingMoveToX = moveToX;
                pendingMoveToY = moveToY;
            } else {
                String nextTurn = FirstPlayerTurn ? "white" : "black";
                if (aiModeLabel != null) {
                    aiModeLabel.setText(isWhitePlayer
                        ? "⏳ Waiting for Black's move..."
                        : "⏳ Waiting for White's move...");
                }
                firebaseManager.sendMove(moveFromX, moveFromY, moveToX, moveToY, null, nextTurn);
            }
        }
    }

    /** Run the AI on a background thread, then apply the result on the UI thread. */
    private void scheduleAiMove() {
        aiThinking = true;
        aiModeLabel.setText("🤖 Thinking…");

        final Handler handler = new Handler();
        new Thread(new Runnable() {
            @Override
            public void run() {
                final int[] move = chessAI.getBestMove(Board);
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        applyAiMove(move);
                    }
                });
            }
        }).start();
    }

    private void applyAiMove(int[] move) {
        aiThinking = false;
        aiModeLabel.setText("🤖 vs AI");

        if (move == null || game_over.getVisibility() == View.VISIBLE) return;

        saveBoard();

        Piece target = Board[move[2]][move[3]].getPiece();
        boolean aiCapture = (target != null);
        if (target instanceof King && target.isWhite()) {
            game_over.setVisibility(View.VISIBLE);
            playSound(sndGameOver); // 🔊 AI wins
        }

        Board[move[2]][move[3]].setPiece(Board[move[0]][move[1]].getPiece());
        Board[move[0]][move[1]].setPiece(null);

        // Auto-promote black pawns to queen
        Piece moved = Board[move[2]][move[3]].getPiece();
        if (moved instanceof Pawn && !moved.isWhite() && move[3] == 7) {
            Board[move[2]][move[3]].setPiece(new Queen(false));
        }

        FirstPlayerTurn = true;
        setBoard();
        isKingInDanger();
        playSound(aiCapture ? sndCapture : sndMove); // 🔊 AI move sound
    }

    public void saveBoard() {
        numberOfMoves++;
        LastMoves.add(numberOfMoves - 1, Board2);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                LastMoves.get(numberOfMoves - 1)[i][j] = new Position(null);
            }
        }
        for (int g = 0; g < 8; g++) {
            for (int h = 0; h < 8; h++) {
                LastMoves.get(numberOfMoves - 1)[g][h].setPiece(Board[g][h].getPiece());
            }
        }
    }

    public void undo(View v) {
        if (isOnlineMode) {
            android.widget.Toast.makeText(this, "Undo is not available in Online Mode", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if (aiThinking) return;
        if (numberOfMoves > 0) {
            // In AI mode, undo two half-moves (AI + human) so it's still the player's turn
            int undoCount = (isAiMode && numberOfMoves >= 2) ? 2 : 1;
            for (int u = 0; u < undoCount && numberOfMoves > 0; u++) {
                for (int g = 0; g < 8; g++) {
                    for (int h = 0; h < 8; h++) {
                        Board[g][h].setPiece(LastMoves.get(numberOfMoves - 1)[g][h].getPiece());
                    }
                }
                numberOfMoves--;
            }
            setBoard();
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    DisplayBoardBackground[i][j].setBackgroundResource(0);
                }
            }
            isKingInDanger();
            FirstPlayerTurn = true; // always player's turn after undo
            game_over.setVisibility(View.INVISIBLE);
        }
    }

    public void pawnChoice(View v) {
        int x = v.getId();
        if (x == R.id.pawn_queen) {
            if (clickedPosition.getY() == 0) {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Queen(true));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.wqueen);
            } else {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Queen(false));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.bqueen);
            }
        } else if (x == R.id.pawn_rook) {
            if (clickedPosition.getY() == 0) {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Rook(true));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.wrook);
            } else {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Rook(false));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.brook);
            }
        } else if (x == R.id.pawn_bishop) {
            if (clickedPosition.getY() == 0) {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Bishop(true));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.wbishop);
            } else {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Bishop(false));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.bbishop);
            }
        } else if (x == R.id.pawn_knight) {
            if (clickedPosition.getY() == 0) {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Knight(true));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.wknight);
            } else {
                Board[clickedPosition.getX()][clickedPosition.getY()].setPiece(new Knight(false));
                DisplayBoard[clickedPosition.getX()][clickedPosition.getY()].setImageResource(R.drawable.bknight);
            }
        }
        pawn_choices.setVisibility(View.INVISIBLE);

        // Online mode promotion move bhejo
        if (isOnlineMode && isPendingPromotion && firebaseManager != null) {
            isPendingPromotion = false;
            String promoType = "queen";
            if (x == R.id.pawn_rook) promoType = "rook";
            else if (x == R.id.pawn_bishop) promoType = "bishop";
            else if (x == R.id.pawn_knight) promoType = "knight";

            String nextTurn = FirstPlayerTurn ? "white" : "black";
            if (aiModeLabel != null) {
                aiModeLabel.setText(isWhitePlayer
                    ? "⏳ Waiting for Black's move..."
                    : "⏳ Waiting for White's move...");
            }
            firebaseManager.sendMove(pendingMoveFromX, pendingMoveFromY, pendingMoveToX, pendingMoveToY, promoType, nextTurn);
        }

        // After pawn promotion, trigger AI if applicable
        if (isAiMode && !FirstPlayerTurn && game_over.getVisibility() != View.VISIBLE) {
            scheduleAiMove();
        }
    }

    /** Board coordinate (x,y) ke liye correct DisplayBoardBackground cell return karo.
     *  Black online player ke liye board flipped hai, toh (7-x, 7-y) use karo. */
    private TextView bgCell(int x, int y) {
        if (isOnlineMode && !isWhitePlayer) {
            return DisplayBoardBackground[7 - x][7 - y];
        }
        return DisplayBoardBackground[x][y];
    }

    private void resetColorAtAllowedPosition(ArrayList<Coordinates> listOfCoordinates) {
        for (int i = 0; i < listOfCoordinates.size(); i++) {
            bgCell(listOfCoordinates.get(i).getX(), listOfCoordinates.get(i).getY()).setBackgroundResource(0);
        }
    }

    void setColorAtAllowedPosition(ArrayList<Coordinates> list) {
        for (int i = 0; i < list.size(); i++) {
            int x = list.get(i).getX();
            int y = list.get(i).getY();
            if (Board[x][y].getPiece() != null) {
                bgCell(x, y).setBackgroundResource(R.drawable.highlight_capture);
            } else {
                bgCell(x, y).setBackgroundResource(R.drawable.highlight_sq);
            }
        }
    }

    private boolean moveIsAllowed(ArrayList<Coordinates> piece, Coordinates coordinate) {
        for (int i = 0; i < piece.size(); i++) {
            if (piece.get(i).getX() == coordinate.getX() && piece.get(i).getY() == coordinate.getY()) {
                return true;
            }
        }
        return false;
    }

    private void resetColorAtLastPosition(Coordinates lastPos) {
        bgCell(lastPos.getX(), lastPos.getY()).setBackgroundResource(0);
    }

    private void isKingInDanger() {
        ArrayList<Coordinates> list = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (Board[i][j].getPiece() != null) {
                    list.clear();
                    Coordinates c = new Coordinates(i, j);
                    list = Board[i][j].getPiece().AllowedMoves(c, Board);
                    for (int x = 0; x < list.size(); x++) {
                        if (Board[list.get(x).getX()][list.get(x).getY()].getPiece() instanceof King) {
                            bgCell(list.get(x).getX(), list.get(x).getY()).setBackgroundResource(0);
                            if (Board[i][j].getPiece().isWhite() != Board[list.get(x).getX()][list.get(x).getY()].getPiece().isWhite()) {
                                bgCell(list.get(x).getX(), list.get(x).getY()).setBackgroundResource(R.color.colorKingInDanger);
                            }
                        }
                    }
                }
            }
        }
    }

    private void checkForPawn() {
        if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece() instanceof Pawn) {
            if (Board[clickedPosition.getX()][clickedPosition.getY()].getPiece().isWhite()) {
                if (clickedPosition.getY() == 0) {
                    pawn_choices.setVisibility(View.VISIBLE);
                }
            } else {
                if (clickedPosition.getY() == 7) {
                    pawn_choices.setVisibility(View.VISIBLE);
                    pawn_choices.setRotation(180);
                }
            }
        }
        isKingInDanger();
    }
}