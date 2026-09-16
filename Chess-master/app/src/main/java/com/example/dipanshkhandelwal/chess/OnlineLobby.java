package com.example.dipanshkhandelwal.chess;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;
import java.util.UUID;

public class OnlineLobby extends AppCompatActivity {

    private ImageView btnCreateGame, btnJoinGame, btnQuickMatch;
    private ImageView btnLobbyBack, btnLobbyProfile, btnLobbySettings, btnPasteCode;
    private EditText etRoomCode;
    private View waitingLayout;
    private TextView tvRoomCodeDisplay, tvWaitingStatus;
    private Button btnCopyCode, btnShareCode, btnCancel;

    private FirebaseManager firebaseManager;
    private String myPlayerId;
    private String generatedRoomCode;
    private boolean isQuickMatchMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_lobby);

        firebaseManager = new FirebaseManager();
        myPlayerId = UUID.randomUUID().toString();

        btnCreateGame      = findViewById(R.id.btn_create_game);
        btnJoinGame        = findViewById(R.id.btn_join_game);
        btnQuickMatch      = findViewById(R.id.btn_quick_match);
        btnLobbyBack       = findViewById(R.id.btn_lobby_back);
        btnLobbyProfile    = findViewById(R.id.btn_lobby_profile);
        btnLobbySettings   = findViewById(R.id.btn_lobby_settings);
        btnPasteCode       = findViewById(R.id.btn_paste_code);
        etRoomCode         = findViewById(R.id.et_room_code);
        waitingLayout      = findViewById(R.id.waiting_layout);
        tvRoomCodeDisplay  = findViewById(R.id.tv_room_code_display);
        tvWaitingStatus    = findViewById(R.id.tv_waiting_status);
        btnCopyCode        = findViewById(R.id.btn_copy_code);
        btnShareCode       = findViewById(R.id.btn_share_code);
        btnCancel          = findViewById(R.id.btn_cancel);

        if (btnLobbyBack != null) btnLobbyBack.setOnClickListener(v -> finish());

        if (btnLobbyProfile != null) {
            btnLobbyProfile.setOnClickListener(v ->
                Toast.makeText(OnlineLobby.this, "Player Profile: Guest", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnLobbySettings != null) {
            btnLobbySettings.setOnClickListener(v -> showSettingsDialog());
        }

        setupButtonAnimation(btnCreateGame, v -> createGame());
        setupButtonAnimation(btnJoinGame,   v -> joinGame());

        // Quick Match button
        if (btnQuickMatch != null) {
            setupButtonAnimation(btnQuickMatch, v -> quickMatch());
        }

        if (btnPasteCode != null) {
            btnPasteCode.setOnClickListener(v -> pasteFromClipboard());
        }

        if (btnCopyCode != null) {
            btnCopyCode.setOnClickListener(v -> copyRoomCode());
        }

        if (btnShareCode != null) {
            btnShareCode.setOnClickListener(v -> shareRoomCode());
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> cancelWaiting());
        }
    }

    private void setupButtonAnimation(View button, View.OnClickListener listener) {
        if (button == null) return;
        button.setOnClickListener(v -> {
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction(() -> {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).withEndAction(() -> {
                    listener.onClick(v);
                }).start();
            }).start();
        });
    }

    private void pasteFromClipboard() {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = clipboard.getPrimaryClip().getItemAt(0).getText();
                if (!TextUtils.isEmpty(text)) {
                    String code = text.toString().trim().toUpperCase();
                    // If clipboard text contains spaces or sentences, take first 6-char word
                    if (code.length() > 6) {
                        for (String part : code.split("\\s+")) {
                            if (part.length() == 6) {
                                code = part;
                                break;
                            }
                        }
                    }
                    if (code.length() > 6) code = code.substring(0, 6);
                    etRoomCode.setText(code);
                    etRoomCode.setSelection(code.length());
                    Toast.makeText(this, "Code pasted: " + code, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            Toast.makeText(this, "Clipboard is empty!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not read clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyRoomCode() {
        if (TextUtils.isEmpty(generatedRoomCode)) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Chess Room Code", generatedRoomCode);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Room code copied to clipboard!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareRoomCode() {
        if (TextUtils.isEmpty(generatedRoomCode)) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Chess Online Match");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
            "Hey! Let's play Chess online! Join my game with Room Code: " + generatedRoomCode);
        startActivity(Intent.createChooser(shareIntent, "Share Room Code via"));
    }

    /** 6-character random room code generate karo */
    private String generateRoomCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void createGame() {
        generatedRoomCode = generateRoomCode();

        // Waiting screen dikhao
        waitingLayout.setVisibility(View.VISIBLE);
        tvRoomCodeDisplay.setText(generatedRoomCode);

        // Firebase mein room banao
        firebaseManager.createGame(generatedRoomCode, myPlayerId,
            () -> {
                // Opponent ka wait karo
                firebaseManager.waitForOpponent(() -> {
                    runOnUiThread(() -> startOnlineGame(true)); // true = White (host)
                });
            },
            () -> {
                runOnUiThread(() -> {
                    Toast.makeText(OnlineLobby.this, "Server connection failed! Check internet.", Toast.LENGTH_LONG).show();
                    waitingLayout.setVisibility(View.GONE);
                });
            }
        );
    }

    private void joinGame() {
        String code = etRoomCode.getText().toString().trim().toUpperCase();
        if (TextUtils.isEmpty(code) || code.length() != 6) {
            Toast.makeText(this, "6 digit ka valid room code daalo!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnJoinGame.setEnabled(false);

        firebaseManager.joinGame(code, myPlayerId,
            () -> {
                // Join successful — Black player ke roop mein game start karo
                runOnUiThread(() -> startOnlineGame(false)); // false = Black (joiner)
            },
            () -> {
                // Room nahi mila
                runOnUiThread(() -> {
                    Toast.makeText(this,
                        "Room nahi mila ya full hai! Code check karo.", Toast.LENGTH_LONG).show();
                    btnJoinGame.setEnabled(true);
                });
            },
            () -> {
                runOnUiThread(() -> {
                    Toast.makeText(this,
                        "Server connection failed! Check internet.", Toast.LENGTH_LONG).show();
                    btnJoinGame.setEnabled(true);
                });
            }
        );
    }

    private void cancelWaiting() {
        if (isQuickMatchMode) {
            firebaseManager.cancelMatchmaking(myPlayerId);
            isQuickMatchMode = false;
        } else {
            firebaseManager.deleteRoom();
        }
        waitingLayout.setVisibility(View.GONE);
    }

    /** ⚡ Quick Match — kisi bhi random player se match karo */
    private void quickMatch() {
        isQuickMatchMode = true;
        generatedRoomCode = generateRoomCode();

        // Waiting screen dikhao
        waitingLayout.setVisibility(View.VISIBLE);
        if (tvRoomCodeDisplay != null) tvRoomCodeDisplay.setText("⚡ QUICK");
        if (tvWaitingStatus != null) tvWaitingStatus.setText("Searching for opponent...");
        // Code copy/share buttons chhupao quick match mein
        if (btnCopyCode  != null) btnCopyCode.setVisibility(View.GONE);
        if (btnShareCode != null) btnShareCode.setVisibility(View.GONE);

        firebaseManager.findOrCreateMatch(myPlayerId, generatedRoomCode,
            new FirebaseManager.OnMatchFoundListener() {
                @Override
                public void onMatched(String roomCode, boolean isWhite) {
                    runOnUiThread(() -> startOnlineGame(isWhite, roomCode));
                }
                @Override
                public void onError() {
                    runOnUiThread(() -> {
                        Toast.makeText(OnlineLobby.this,
                            "Server error! Check internet.", Toast.LENGTH_LONG).show();
                        waitingLayout.setVisibility(View.GONE);
                        isQuickMatchMode = false;
                        if (btnCopyCode  != null) btnCopyCode.setVisibility(View.VISIBLE);
                        if (btnShareCode != null) btnShareCode.setVisibility(View.VISIBLE);
                    });
                }
            });
    }

    private void startOnlineGame(boolean isWhite) {
        String roomCode = isWhite ? generatedRoomCode
                : etRoomCode.getText().toString().trim().toUpperCase();
        startOnlineGame(isWhite, roomCode);
    }

    private void startOnlineGame(boolean isWhite, String roomCode) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("isOnlineMode", true);
        intent.putExtra("isWhitePlayer", isWhite);
        intent.putExtra("roomCode", roomCode);
        intent.putExtra("playerId", myPlayerId);
        startActivity(intent);
        finish();
    }

    private void showSettingsDialog() {
        new AlertDialog.Builder(this)
            .setTitle("⚙️ Settings")
            .setMessage("Chess Master v2.0\n\n• Sound Effects: ON\n• Theme: Classic 3D Wood\n• Online Server: Connected")
            .setPositiveButton("OK", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        firebaseManager.cleanup();
    }
}
