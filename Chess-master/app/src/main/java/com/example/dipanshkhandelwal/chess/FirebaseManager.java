package com.example.dipanshkhandelwal.chess;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

/**
 * Firebase Realtime Database ke saath communicate karne ke liye helper class.
 * Online chess game ke moves aur state sync karta hai.
 */
public class FirebaseManager {

    private static final String DB_URL = "https://chessonline-8da38-default-rtdb.firebaseio.com";
    private static final String GAMES_NODE = "games";
    private DatabaseReference gamesRef;
    private ValueEventListener moveListener;
    private ValueEventListener statusListener;
    private String roomCode;

    public interface OnGameJoinedListener {
        void onOpponentJoined();
    }

    public interface OnMoveReceivedListener {
        void onMoveReceived(int fromX, int fromY, int toX, int toY, String promotion);
    }

    public interface OnGameOverListener {
        void onGameOver(String winner);
    }

    public interface OnDisconnectListener {
        void onOpponentDisconnected();
    }

    public interface OnMatchFoundListener {
        void onMatched(String roomCode, boolean isWhite);
        void onError();
    }

    public FirebaseManager() {
        gamesRef = FirebaseDatabase.getInstance(DB_URL).getReference(GAMES_NODE);
    }

    public FirebaseManager(String roomCode) {
        this.roomCode = roomCode;
        gamesRef = FirebaseDatabase.getInstance(DB_URL).getReference(GAMES_NODE);
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getRoomCode() {
        return roomCode;
    }

    /**
     * Naya game room create karo (White player)
     */
    public void createGame(String roomCode, String playerId, final Runnable onCreated, final Runnable onError) {
        this.roomCode = roomCode;
        DatabaseReference roomRef = gamesRef.child(roomCode);

        Map<String, Object> roomData = new HashMap<>();
        roomData.put("whitePlayerId", playerId);
        roomData.put("status", "waiting");
        roomData.put("currentTurn", "white");
        roomData.put("gameOver", false);

        roomRef.setValue(roomData)
            .addOnSuccessListener(aVoid -> {
                if (onCreated != null) onCreated.run();
            })
            .addOnFailureListener(e -> {
                if (onError != null) onError.run();
            });
    }

    /**
     * Existing game room join karo (Black player)
     */
    public void joinGame(String roomCode, String playerId,
                         final Runnable onSuccess, final Runnable onNotFound, final Runnable onError) {
        this.roomCode = roomCode;
        gamesRef.child(roomCode).child("status").get()
            .addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    String status = snapshot.getValue(String.class);
                    if ("waiting".equals(status)) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("blackPlayerId", playerId);
                        updates.put("status", "playing");
                        gamesRef.child(roomCode).updateChildren(updates)
                            .addOnSuccessListener(aVoid -> {
                                if (onSuccess != null) onSuccess.run();
                            })
                            .addOnFailureListener(e -> {
                                if (onError != null) onError.run();
                            });
                    } else {
                        // Room already full or playing
                        if (onNotFound != null) onNotFound.run();
                    }
                } else {
                    // Room not found
                    if (onNotFound != null) onNotFound.run();
                }
            })
            .addOnFailureListener(e -> {
                if (onError != null) onError.run();
            });
    }

    /**
     * White player ke liye: opponent join hone ka wait karo
     */
    public void waitForOpponent(final OnGameJoinedListener listener) {
        if (roomCode == null) return;
        statusListener = gamesRef.child(roomCode).child("status").addValueEventListener(
            new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if ("playing".equals(snapshot.getValue(String.class))) {
                        listener.onOpponentJoined();
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) {}
            });
    }

    /**
     * Apna move Firebase par bhejo (atomic update)
     */
    public void sendMove(int fromX, int fromY, int toX, int toY,
                         String promotion, String nextTurn) {
        if (roomCode == null) return;
        DatabaseReference roomRef = gamesRef.child(roomCode);

        Map<String, Object> moveData = new HashMap<>();
        moveData.put("fromX", fromX);
        moveData.put("fromY", fromY);
        moveData.put("toX", toX);
        moveData.put("toY", toY);
        moveData.put("promotion", promotion != null ? promotion : "");
        moveData.put("moveId", System.currentTimeMillis());
        moveData.put("turnAfterMove", nextTurn);

        Map<String, Object> updates = new HashMap<>();
        updates.put("lastMove", moveData);
        updates.put("currentTurn", nextTurn);

        roomRef.updateChildren(updates);
    }

    /**
     * Opponent ke moves sun-te raho (real-time listener)
     */
    public void listenForMoves(final String myColor, final OnMoveReceivedListener listener) {
        if (roomCode == null) return;
        moveListener = gamesRef.child(roomCode).child("lastMove")
            .addValueEventListener(new ValueEventListener() {
                private long lastProcessedMoveId = 0;

                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (!snapshot.exists()) return;

                    Long moveId = snapshot.child("moveId").getValue(Long.class);
                    if (moveId == null || moveId <= lastProcessedMoveId) return;

                    String turnAfterMove = snapshot.child("turnAfterMove").getValue(String.class);
                    // Turn check: sirf tab apply karo jab move ke baad turn meri ho (opponent ka move)
                    if (myColor != null && myColor.equalsIgnoreCase(turnAfterMove)) {
                        lastProcessedMoveId = moveId;
                        Integer fx = snapshot.child("fromX").getValue(Integer.class);
                        Integer fy = snapshot.child("fromY").getValue(Integer.class);
                        Integer tx = snapshot.child("toX").getValue(Integer.class);
                        Integer ty = snapshot.child("toY").getValue(Integer.class);
                        String prom = snapshot.child("promotion").getValue(String.class);
                        if (fx != null && fy != null && tx != null && ty != null) {
                            listener.onMoveReceived(fx, fy, tx, ty, prom);
                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {}
            });
    }

    // ─────────────────────────────────────────────────────────────────
    //  PRESENCE SYSTEM — Disconnect detection
    // ─────────────────────────────────────────────────────────────────

    private ValueEventListener presenceListener;

    /**
     * Apni presence register karo — disconnect hone par automatically "offline" set hoga
     */
    public void registerPresence(String myColor) {
        if (roomCode == null) return;
        DatabaseReference presRef = gamesRef.child(roomCode).child("presence").child(myColor);
        presRef.setValue("online");
        presRef.onDisconnect().setValue("offline");
    }

    /**
     * Opponent ki presence sun-te raho — offline hone par callback
     */
    public void listenForOpponentPresence(String opponentColor, OnDisconnectListener listener) {
        if (roomCode == null) return;
        presenceListener = gamesRef.child(roomCode).child("presence").child(opponentColor)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (!snapshot.exists()) return;
                    String status = snapshot.getValue(String.class);
                    if ("offline".equals(status)) {
                        if (listener != null) listener.onOpponentDisconnected();
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) {}
            });
    }

    // ─────────────────────────────────────────────────────────────────
    //  QUICK MATCH — Random matchmaking
    // ─────────────────────────────────────────────────────────────────

    private static final String MATCHMAKING_NODE = "matchmaking";
    private String myPlayerId;
    private ValueEventListener matchListener;

    /**
     * Quick Match: koi wait kar raha hai toh usse join karo, warna khud wait karo
     */
    public void findOrCreateMatch(String playerId, String roomCodeForWaiting, OnMatchFoundListener listener) {
        this.myPlayerId = playerId;
        DatabaseReference waitingRef = FirebaseDatabase.getInstance(DB_URL)
            .getReference(MATCHMAKING_NODE).child("waiting");

        waitingRef.limitToFirst(1).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                DataSnapshot first = snapshot.getChildren().iterator().next();
                String waitingPlayerId = first.getKey();

                if (playerId.equals(waitingPlayerId)) {
                    waitForMatch(playerId, roomCodeForWaiting, listener);
                    return;
                }

                String foundRoomCode = first.child("roomCode").getValue(String.class);
                if (foundRoomCode == null) {
                    waitForMatch(playerId, roomCodeForWaiting, listener);
                    return;
                }

                waitingRef.child(waitingPlayerId).removeValue();
                this.roomCode = foundRoomCode;

                Map<String, Object> updates = new HashMap<>();
                updates.put("blackPlayerId", playerId);
                updates.put("status", "playing");
                gamesRef.child(foundRoomCode).updateChildren(updates)
                    .addOnSuccessListener(v -> listener.onMatched(foundRoomCode, false))
                    .addOnFailureListener(e -> listener.onError());

            } else {
                waitForMatch(playerId, roomCodeForWaiting, listener);
            }
        }).addOnFailureListener(e -> listener.onError());
    }

    private void waitForMatch(String playerId, String myRoomCode, OnMatchFoundListener listener) {
        this.roomCode = myRoomCode;
        DatabaseReference waitingRef = FirebaseDatabase.getInstance(DB_URL)
            .getReference(MATCHMAKING_NODE).child("waiting");

        Map<String, Object> roomData = new HashMap<>();
        roomData.put("whitePlayerId", playerId);
        roomData.put("status", "waiting");
        roomData.put("currentTurn", "white");
        roomData.put("gameOver", false);
        gamesRef.child(myRoomCode).setValue(roomData);

        Map<String, Object> waitEntry = new HashMap<>();
        waitEntry.put("roomCode", myRoomCode);
        waitEntry.put("timestamp", System.currentTimeMillis());
        waitingRef.child(playerId).setValue(waitEntry);

        matchListener = gamesRef.child(myRoomCode).child("status")
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if ("playing".equals(snapshot.getValue(String.class))) {
                        waitingRef.child(playerId).removeValue();
                        if (matchListener != null) {
                            gamesRef.child(myRoomCode).child("status")
                                .removeEventListener(matchListener);
                            matchListener = null;
                        }
                        listener.onMatched(myRoomCode, true);
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) { listener.onError(); }
            });
    }

    /**
     * Quick match cancel karo
     */
    public void cancelMatchmaking(String playerId) {
        FirebaseDatabase.getInstance(DB_URL)
            .getReference(MATCHMAKING_NODE).child("waiting").child(playerId).removeValue();
        if (matchListener != null && roomCode != null) {
            gamesRef.child(roomCode).child("status").removeEventListener(matchListener);
            matchListener = null;
        }
        deleteRoom();
    }

    /**
     * Game over Firebase par update karo
     */
    public void sendGameOver(String winner) {
        if (roomCode == null) return;
        Map<String, Object> updates = new HashMap<>();
        updates.put("gameOver", true);
        updates.put("winner", winner);
        gamesRef.child(roomCode).updateChildren(updates);
    }

    /**
     * Listeners hatao (activity destroy hone par)
     */
    public void cleanup() {
        if (roomCode != null) {
            if (moveListener != null) {
                gamesRef.child(roomCode).child("lastMove").removeEventListener(moveListener);
                moveListener = null;
            }
            if (statusListener != null) {
                gamesRef.child(roomCode).child("status").removeEventListener(statusListener);
                statusListener = null;
            }
            if (presenceListener != null) {
                gamesRef.child(roomCode).child("presence")
                    .removeEventListener(presenceListener);
                presenceListener = null;
            }
            if (matchListener != null) {
                gamesRef.child(roomCode).child("status").removeEventListener(matchListener);
                matchListener = null;
            }
        }
    }

    /**
     * Game room delete karo (game khatam hone par optional cleanup)
     */
    public void deleteRoom() {
        if (roomCode != null) {
            gamesRef.child(roomCode).removeValue();
        }
    }
}
